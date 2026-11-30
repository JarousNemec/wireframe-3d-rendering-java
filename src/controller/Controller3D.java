package controller;

import model.SceneModel;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerTrivial;
import renderer.WireRenderer;
import solid.*;
import transforms.*;
import view.CanvasPanel;
import view.Window;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

public class Controller3D {
    private final Window window;
    private final CanvasPanel canvasPanel;

    //Keeps everything about scene like solids or camera
    private final SceneModel sceneModel;

    //Renderer
    private final WireRenderer renderer;

    public Controller3D(Window window) {
        this.window = window;
        this.canvasPanel = this.window.getPanel();
        this.sceneModel = new SceneModel();

        initCamera();
        initSolids();
        initListeners();

        Mat4 projMat = new Mat4PerspRH(Math.toRadians(90),
                (double) canvasPanel.getRaster().getHeight() / canvasPanel.getRaster().getWidth(),
                0.1,
                100);

        // Rasterizers
        LineRasterizer lineRasterizer = new LineRasterizerTrivial(canvasPanel.getRaster());
        renderer = new WireRenderer(lineRasterizer);
        renderer.setProjMatrix(projMat);
        renderer.setWidth(canvasPanel.getRaster().getWidth());
        renderer.setHeight(canvasPanel.getRaster().getHeight());

        drawScene();

    }

    private void initCamera() {
        sceneModel.setCamera(new Camera()
                .withPosition(new Vec3D(0.2, -1.5,1))
                .withAzimuth(Math.toRadians(90)) //horizontal rotation
                .withZenith(Math.toRadians(-25)) //vertical rotation
                .withFirstPerson(true));
    }

    private void initSolids(){
        //axes
        sceneModel.addSolid(new AxisX());
        sceneModel.addSolid(new AxisY());
        sceneModel.addSolid(new AxisZ());

        //arrow
        sceneModel.addSolid(new Arrow());

        //two rows behind the world center, every solid is about 1 unit big, so they have 1.2 unit of space between them
        //the back row is a big higher, otherwise the front row would cover it
        sceneModel.addSolid(new Tetrahedron(), new Mat4Transl(-2.4, 2, 0.5));
        sceneModel.addSolid(new Cube(), new Mat4Transl(-1.2, 2, 0.5));
        sceneModel.addSolid(new Pyramid(), new Mat4Transl(0, 2, 0.5));
        sceneModel.addSolid(new Cone(), new Mat4Transl(1.2, 2, 0.5));
        sceneModel.addSolid(new Cylinder(), new Mat4Transl(2.4, 2, 0.5));
        sceneModel.addSolid(new Icosahedron(), new Mat4Transl(-2.4, 3.5, 2));
        sceneModel.addSolid(new StarPrism(), new Mat4Transl(-1.2, 3.5, 2));
        sceneModel.addSolid(new Torus(), new Mat4Transl(0, 3.5, 2));
        sceneModel.addSolid(new Sphere(), new Mat4Transl(1.2, 3.5, 2));
        sceneModel.addSolid(new TorusKnot(), new Mat4Transl(2.4, 3.5, 2));
    }

    private void initListeners() {
        window.getPanel().addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                //todo add control
            }
            @Override
            public void mouseDragged(MouseEvent e){
                //todo add control
            }
        });

        window.getPanel().addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                //todo add control
            }

            @Override
            public void keyReleased(KeyEvent e){
                //todo add control
            }
        });
    }

    private void drawScene() {
        canvasPanel.getRaster().clear();
        //view matrix every frame, so camera movement shows up
        renderer.setViewMatrix(sceneModel.getCamera().getViewMatrix());
        renderer.render(sceneModel.getSolids());

        canvasPanel.repaint();
    }
}
