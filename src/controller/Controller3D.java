package controller;

import model.DemoScene;
import model.SceneModel;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerTrivial;
import rasterize.LineRasterizerXiaolinWu;
import renderer.WireRenderer;
import solid.*;
import transforms.*;
import utils.ColorUtil;
import utils.Logger;
import utils.SelectionUtil;
import utils.WavefrontUtil;
import view.CanvasPanel;
import view.Window;

import javax.swing.Timer;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.Set;

public class Controller3D {
    private static final double MOVE_SPEED = 2.0;                           //units per second
    private static final double TURN_SPEED = Math.toRadians(90);            //radians per second (QE)
    private static final double MOUSE_SENSITIVITY = Math.toRadians(0.3);    //radians per pixel
    private static final int SELECTION_TOLERANCE = 5;                       //pixels from an edge that still count as a hit

    private static final double FIELD_OF_VIEW = Math.toRadians(90);         //perspective, vertical angle
    private static final double ORTHO_HEIGHT = 6;                           //ortho, height of the visible box in units
    private static final double NEAR_PLANE = 0.1;                           //closest visible distance
    private static final double FAR_PLANE = 10000;                          //farthest visible distance (render distance)

    //camera at the start
    private static final Vec3D CAMERA_START_POSITION = new Vec3D(0.2, -1.5, 1);
    private static final double CAMERA_START_AZIMUTH = Math.toRadians(90);  //horizontal rotation
    private static final double CAMERA_START_ZENITH = Math.toRadians(-25);  //vertical rotation

    private final Window window;
    private final CanvasPanel canvasPanel;

    //Keeps everything about scene like solids or camera
    private final SceneModel sceneModel;

    //Renderer
    private final WireRenderer renderer;

    //Projections, switched by P
    private Mat4 perspectiveMat;
    private Mat4 orthoMat;
    private boolean perspective = true;

    //chosen in the toolbar combobox, starts with the first item of the combobox
    private TransformationMode transformationMode = TransformationMode.TRANSLATE;

    //steps of the numpad transformations, set in the toolbar spinners
    private double translateStep = TransformableSolid.DEFAULT_TRANSLATE_STEP;   //units
    private double rotateStep = TransformableSolid.DEFAULT_ROTATE_STEP;         //radians, the spinner shows degrees
    private double scaleStep = TransformableSolid.DEFAULT_SCALE_STEP;           //factor > 1

    private long lastTime;

    //Input
    private final Set<Integer> pressedKeys = new HashSet<>();
    private int lastMouseX, lastMouseY;

    public Controller3D(Window window) {
        this.window = window;
        this.canvasPanel = window.getPanel();
        this.sceneModel = new SceneModel();

        initCamera();
        window.setOnImport(this::importObj);
        window.setOnLoadDemo(this::loadDemo);
        window.setOnClear(this::clearScene);
        window.setOnTransformationModeChanged(mode -> {
            transformationMode = mode;
            Logger.info("Transformation mode: " + mode);
        });
        window.setOnColorChanged(this::setColorOfSelected);
        window.setTransformationSteps(translateStep, Math.toDegrees(rotateStep), scaleStep);
        window.setOnTranslateStepChanged(step -> translateStep = step);
        window.setOnRotateStepChanged(degrees -> rotateStep = Math.toRadians(degrees));
        window.setOnScaleStepChanged(step -> scaleStep = step);

        //Xiaolin Wu at the start, R switches to the trivial one and back
        LineRasterizer lineRasterizer = new LineRasterizerXiaolinWu(canvasPanel.getRaster());
        renderer = new WireRenderer(lineRasterizer);
        updateViewport(canvasPanel.getRaster().getWidth(), canvasPanel.getRaster().getHeight());
        //listeners only after the renderer exists, they use it
        initListeners();

        //start the loop at the end, when the renderer and the scene are ready
        lastTime = System.nanoTime();
        //Loop - Timer runs in the Swing thread, so no synchronization with painting is needed
        //~60 fps
        Timer loop = new Timer(16, e -> tick());
        loop.start();

    }

    private void initCamera() {
        sceneModel.setCamera(new Camera()
                .withPosition(CAMERA_START_POSITION)
                .withAzimuth(CAMERA_START_AZIMUTH)
                .withZenith(CAMERA_START_ZENITH)
                .withFirstPerson(true));
    }

    //callback from the Clear button in the window toolbar, removes only the solids, the camera and the axes stay
    private void clearScene() {
        sceneModel.removeAllSolids();
        Logger.info("Scene cleared");
    }

    //callback from the Load Demo button in the window toolbar, the scene starts empty
    private void loadDemo() {
        DemoScene.load(sceneModel);
        Logger.info("Demo scene loaded (" + sceneModel.getSolidsCount() + " solids)");
    }

    //everything that depends on the raster size: projections (aspect ratio) and the renderer viewport
    private void updateViewport(int width, int height) {
        //perspective: aspect = height / width
        perspectiveMat = new Mat4PerspRH(FIELD_OF_VIEW, (double) height / width, NEAR_PLANE, FAR_PLANE);
        //ortho: visible box ORTHO_HEIGHT units high, width by the window ratio, no shrinking with distance
        orthoMat = new Mat4OrthoRH(ORTHO_HEIGHT * width / height, ORTHO_HEIGHT, NEAR_PLANE, FAR_PLANE);

        renderer.setProjMatrix(perspective ? perspectiveMat : orthoMat);
        renderer.setWidth(width);
        renderer.setHeight(height);
    }

    private void initListeners() {
        //window resized -> raster gets the new size of the panel and the projection is recomputed
        canvasPanel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int width = canvasPanel.getWidth();
                int height = canvasPanel.getHeight();
                //minimized window has size 0, BufferedImage can't be created with it
                if (width <= 0 || height <= 0)
                    return;
                canvasPanel.getRaster().resize(width, height);
                updateViewport(width, height);
            }
        });

        //mouse: look around while dragging, select a solid by clicking on its edge
        MouseAdapter mouse = new MouseAdapter() {
            //Swing sends a click only when the mouse didn't move between press and release, so dragging doesn't select
            @Override
            public void mouseClicked(MouseEvent e) {
                //click selects the solid under the mouse, click into empty space deselects everything
                TransformableSolid hit = SelectionUtil.findSolidAt(sceneModel.getSolids(), renderer, e.getX(), e.getY(), SELECTION_TOLERANCE);

                //allow multiselect by holding CTRL
                boolean multiselect = pressedKeys.contains(KeyEvent.VK_CONTROL);
                if (!multiselect)
                    sceneModel.clearSelection();
                if (hit != null) {
                    hit.toggleSelected();
                    String name = hit.getClass().getSimpleName();
                    if (hit.isSelected()) {
                        //the color button shows the color of the solid that was just selected
                        window.setColor(hit.getColor());
                        Logger.info("Selected: " + name);
                    } else {
                        Logger.info("Deselected: " + name);
                    }
                } else if (!multiselect) {
                    Logger.info("Selection cleared");
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                lastMouseX = e.getX();
                lastMouseY = e.getY();
                canvasPanel.requestFocusInWindow();     //keys go to the panel after a click
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                //movement in pixels -> angle, not multiplied by dt (pixels are already "how much right now")
                int dx = e.getX() - lastMouseX;
                int dy = e.getY() - lastMouseY;
                lastMouseX = e.getX();
                lastMouseY = e.getY();

                sceneModel.setCamera(sceneModel.getCamera()
                        .addAzimuth(-dx * MOUSE_SENSITIVITY)
                        .addZenith(-dy * MOUSE_SENSITIVITY));
            }
        };
        canvasPanel.addMouseListener(mouse);            //mousePressed, mouseClicked
        canvasPanel.addMouseMotionListener(mouse);      //mouseDragged

        //keys: only remember what is held, the camera moves in updateCamera()
        canvasPanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                pressedKeys.add(e.getKeyCode());

                //once per press, holding the key repeats it by the system key repeat
                transformSelected(e.getKeyCode(), e.isControlDown());
            }

            @Override
            public void keyReleased(KeyEvent e) {
                pressedKeys.remove(e.getKeyCode());

                //one-time actions run on release, the system key repeat sends keyPressed again and again while the key is held
                if (e.getKeyCode() == KeyEvent.VK_P)
                    toggleProjection();
                if (e.getKeyCode() == KeyEvent.VK_R)
                    toggleLineRasterizer();
                if (e.getKeyCode() == KeyEvent.VK_A && pressedKeys.contains(KeyEvent.VK_CONTROL))
                    selectAll();
            }
        });

        //window lost focus -> keyReleased won't come, so forget the keys, otherwise the camera keeps moving
        canvasPanel.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                pressedKeys.clear();
            }
        });
    }

    //numpad (NumLock on): 4/6 = X, 2/8 = Y, 1/9 = Z (diagonal), minus/plus direction
    //SCALE is uniform, so 8/9/6 grow and 2/4/1 shrink
    //ROTATE with CTRL turns around the solid's own axes, without CTRL around the world axes
    private void transformSelected(int keyCode, boolean ctrlPressed) {
        for (TransformableSolid solid : sceneModel.getSolids()) {
            if (!solid.isSelected())
                continue;

            switch (transformationMode) {
                case TRANSLATE -> {
                    switch (keyCode) {
                        case KeyEvent.VK_NUMPAD6 -> solid.translateX(translateStep);
                        case KeyEvent.VK_NUMPAD4 -> solid.translateX(-translateStep);
                        case KeyEvent.VK_NUMPAD8 -> solid.translateY(translateStep);
                        case KeyEvent.VK_NUMPAD2 -> solid.translateY(-translateStep);
                        case KeyEvent.VK_NUMPAD9 -> solid.translateZ(translateStep);
                        case KeyEvent.VK_NUMPAD1 -> solid.translateZ(-translateStep);
                    }
                }
                case ROTATE -> {
                    switch (keyCode) {
                        case KeyEvent.VK_NUMPAD6 -> solid.rotateX(rotateStep, ctrlPressed);
                        case KeyEvent.VK_NUMPAD4 -> solid.rotateX(-rotateStep, ctrlPressed);
                        case KeyEvent.VK_NUMPAD8 -> solid.rotateY(rotateStep, ctrlPressed);
                        case KeyEvent.VK_NUMPAD2 -> solid.rotateY(-rotateStep, ctrlPressed);
                        case KeyEvent.VK_NUMPAD9 -> solid.rotateZ(rotateStep, ctrlPressed);
                        case KeyEvent.VK_NUMPAD1 -> solid.rotateZ(-rotateStep, ctrlPressed);
                    }
                }
                case SCALE -> {
                    switch (keyCode) {
                        case KeyEvent.VK_NUMPAD8, KeyEvent.VK_NUMPAD9, KeyEvent.VK_NUMPAD6 -> solid.scale(scaleStep);
                        case KeyEvent.VK_NUMPAD2, KeyEvent.VK_NUMPAD4, KeyEvent.VK_NUMPAD1 -> solid.scale(1 / scaleStep);
                    }
                }
            }
        }
    }

    private void selectAll() {
        sceneModel.setAllSelected();
        Logger.info("All " + sceneModel.getSolidsCount() + " solids selected");
    }

    private void toggleProjection() {
        perspective = !perspective;
        renderer.setProjMatrix(perspective ? perspectiveMat : orthoMat);
        Logger.info("Projection: " + (perspective ? "perspective" : "orthographic"));
    }

    private void toggleLineRasterizer() {
        LineRasterizer currentRasterizer = renderer.getLineRasterizer();
        if (currentRasterizer instanceof LineRasterizerXiaolinWu) {
            renderer.setLineRasterizer(new LineRasterizerTrivial(canvasPanel.getRaster(), currentRasterizer.getDefaultColor()));
            Logger.info("Line rasterizer: Trivial");
        } else if (currentRasterizer instanceof LineRasterizerTrivial) {
            renderer.setLineRasterizer(new LineRasterizerXiaolinWu(canvasPanel.getRaster(), currentRasterizer.getDefaultColor()));
            Logger.info("Line rasterizer: Xiaolin Wu");
        }
    }

    //callback from the color button in the window toolbar, all selected solids get the picked color
    private void setColorOfSelected(int color) {
        int count = 0;
        for (TransformableSolid solid : sceneModel.getSolids()) {
            if (solid.isSelected()) {
                solid.setColor(color);
                count++;
            }
        }
        Logger.info("Color " + ColorUtil.integerToHex(color) + " set to " + count + " solids");
    }

    //callback from the Import button in the window toolbar
    private void importObj(String path) {
        Logger.info("Importing " + path);
        try {
            GenericSolid loadedObj = WavefrontUtil.loadSolid(path);
            sceneModel.addSolid(loadedObj);
            Logger.info("Successfully imported " + path + " (" + loadedObj.getVb().size() + " vertices, " + loadedObj.getIb().size() / 2 + " edges)");
        } catch (Exception e) {
            Logger.error("Exception occurred while importing Wavefront model: " + e);
        }
    }

    //one frame of the loop
    private void tick() {
        long now = System.nanoTime();
        double dt = (now - lastTime) / 1_000_000_000.0;    //seconds since the last frame
        lastTime = now;
        dt = Math.min(dt, 0.1);                             //after a freeze don't jump

        update(dt);
        drawScene();
    }

    //everything that changes in time: speed * dt, so the movement is the same on a slow and a fast computer
    private void update(double dt) {
        //CTRL is a modifier for shortcuts (CTRL + A, CTRL + click, CTRL + numpad), so the camera keys are ignored while it is held
        if (!pressedKeys.contains(KeyEvent.VK_CONTROL))
            updateCamera(dt);
    }

    //camera movement by the held keys
    private void updateCamera(double dt) {
        Camera camera = sceneModel.getCamera();
        double move = MOVE_SPEED * dt;
        double turn = TURN_SPEED * dt;

        //if, not switch -> more keys at once work (W + A = diagonally)
        if (pressedKeys.contains(KeyEvent.VK_W)) camera = camera.forward(move);
        if (pressedKeys.contains(KeyEvent.VK_S)) camera = camera.backward(move);
        if (pressedKeys.contains(KeyEvent.VK_A)) camera = camera.left(move);
        if (pressedKeys.contains(KeyEvent.VK_D)) camera = camera.right(move);
        if (pressedKeys.contains(KeyEvent.VK_SPACE)) camera = camera.up(move);
        if (pressedKeys.contains(KeyEvent.VK_SHIFT)) camera = camera.down(move);
        if (pressedKeys.contains(KeyEvent.VK_Q)) camera = camera.addAzimuth(turn);   //turn left
        if (pressedKeys.contains(KeyEvent.VK_E)) camera = camera.addAzimuth(-turn);  //turn right

        sceneModel.setCamera(camera);
    }

    private void drawScene() {
        canvasPanel.getRaster().clear();
        //view matrix every frame, so camera movement shows up
        renderer.setViewMatrix(sceneModel.getCamera().getViewMatrix());
        renderer.render(sceneModel.getAxes());
        renderer.render(sceneModel.getSolids());

        canvasPanel.repaint();
    }
}
