package view;

import transforms.TransformationMode;
import view.component.ColorIcon;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.function.Consumer;

public class Window extends JFrame {

    private CanvasPanel canvasPanel;
    //called with the absolute path of the chosen .obj file, set by the controller
    private Consumer<String> onImport;
    //called when the Load Demo button is pressed, set by the controller
    private Runnable onLoadDemo;
    //called when the Clear button is pressed, set by the controller
    private Runnable onClear;
    //called with the mode chosen in the combobox, set by the controller
    private Consumer<TransformationMode> onTransformationModeChanged;
    //called with the color picked in the dialog, set by the controller
    private Consumer<Integer> onColorChanged;
    private final ColorIcon pickColorIcon = new ColorIcon(15);
    private final JButton pickColorButton = new JButton(" Color ", pickColorIcon);
    //steps of the transformations done by the numpad, called with the new value, set by the controller
    private Consumer<Double> onTranslateStepChanged;
    private Consumer<Double> onRotateStepChanged;      //degrees
    private Consumer<Double> onScaleStepChanged;       //factor > 1
    private final JSpinner translateStepSpinner = new JSpinner(new SpinnerNumberModel(0.1, 0.01, 100.0, 0.05));
    private final JSpinner rotateStepSpinner = new JSpinner(new SpinnerNumberModel(5.0, 0.1, 180.0, 0.5));
    //min must be greater than 1, at 1 nothing happens and under 1 the scaling direction would reverse
    private final JSpinner scaleStepSpinner = new JSpinner(new SpinnerNumberModel(1.1, 1.01, 5.0, 0.05));
    private static final int PANEL_WIDTH = 800;
    private static final int PANEL_HEIGHT = 600;
    private static final String TITLE = "Wireframe 3D Rendering";

    public Window() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle(TITLE);
        setVisible(true);
        initializeComponents();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());

        //init main drawing panel
        canvasPanel = new CanvasPanel(PANEL_WIDTH, PANEL_HEIGHT);

        //add components to the window container
        add(createToolBar(), BorderLayout.NORTH);
        add(canvasPanel, BorderLayout.CENTER);

        //set ideal window size
        pack();

        //set focus on the drawing panel
        canvasPanel.setFocusable(true);
        canvasPanel.grabFocus();
    }

    private JToolBar createToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setFocusable(false);

        JButton importButton = new JButton("Import");
        //the button must not take the focus, otherwise the keys stop reaching the canvas
        importButton.setFocusable(false);
        importButton.addActionListener(e -> showImportDialog());
        toolBar.add(importButton);

        JButton loadDemoButton = new JButton("Load Demo");
        loadDemoButton.setFocusable(false);
        loadDemoButton.addActionListener(e -> {
            if (onLoadDemo != null)
                onLoadDemo.run();
        });
        toolBar.add(loadDemoButton);

        JButton clearButton = new JButton("Clear");
        clearButton.setFocusable(false);
        clearButton.addActionListener(e -> {
            if (onClear != null)
                onClear.run();
        });
        toolBar.add(clearButton);

        toolBar.addSeparator();

        JComboBox<TransformationMode> transformationModeBox = new JComboBox<>(TransformationMode.values());
        transformationModeBox.setFocusable(false);
        //toolbar would stretch the combobox over the whole remaining width
        transformationModeBox.setMaximumSize(transformationModeBox.getPreferredSize());
        transformationModeBox.addActionListener(e -> {
            if (onTransformationModeChanged != null)
                onTransformationModeChanged.accept((TransformationMode) transformationModeBox.getSelectedItem());
        });
        toolBar.add(transformationModeBox);

        toolBar.addSeparator();

        initStepSpinner(translateStepSpinner, "0.00", value -> {
            if (onTranslateStepChanged != null)
                onTranslateStepChanged.accept(value);
        });
        initStepSpinner(rotateStepSpinner, "0.00", value -> {
            if (onRotateStepChanged != null)
                onRotateStepChanged.accept(value);
        });
        initStepSpinner(scaleStepSpinner, "0.00", value -> {
            if (onScaleStepChanged != null)
                onScaleStepChanged.accept(value);
        });
        toolBar.add(new JLabel(" Move"));
        toolBar.add(translateStepSpinner);
        toolBar.add(new JLabel(" Rotate (°)"));
        toolBar.add(rotateStepSpinner);
        toolBar.add(new JLabel(" Scale"));
        toolBar.add(scaleStepSpinner);

        toolBar.addSeparator();

        initColorChooser();
        toolBar.add(pickColorButton);

        return toolBar;
    }

    //same behavior for all step spinners - format, size and notifying the listener
    private void initStepSpinner(JSpinner spinner, String format, Consumer<Double> onStepChanged) {
        spinner.setEditor(new JSpinner.NumberEditor(spinner, format));
        //toolbar would stretch the spinner over the whole remaining width
        spinner.setMaximumSize(spinner.getPreferredSize());
        spinner.addChangeListener(e -> {
            onStepChanged.accept(((Number) spinner.getValue()).doubleValue());
            //clicking the arrows moves the focus into the spinner, give the keys back to the canvas right away
            canvasPanel.requestFocusInWindow();
        });

        //the value can be typed in, Enter confirms it and gives the keys back to the canvas
        JFormattedTextField textField = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
        textField.addActionListener(e -> canvasPanel.requestFocusInWindow());
    }

    //open the dialog, update the icon and notify the listener
    private void initColorChooser() {
        pickColorButton.setFocusable(false);
        pickColorButton.addActionListener(e -> {
            Color color = JColorChooser.showDialog(Window.this, "Pick color", pickColorIcon.getColor(), false);
            //give the keys back to the canvas after the dialog closes
            canvasPanel.requestFocusInWindow();
            if (color == null)
                return;
            int currentColor = color.getRGB();
            setColor(currentColor);
            if (onColorChanged != null)
                onColorChanged.accept(currentColor);
        });
    }

    //shows the color in the icon of the color button, without notifying the listener
    public void setColor(int color) {
        pickColorIcon.setColor(color);
        pickColorButton.repaint();
    }

    private void showImportDialog() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Import");
        chooser.setFileFilter(new FileNameExtensionFilter("Wavefront OBJ (*.obj)", "obj"));
        chooser.setAcceptAllFileFilterUsed(false);

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            //the filter only hides other files, a name typed by hand can still have a different extension
            if (!file.getName().toLowerCase().endsWith(".obj")) {
                JOptionPane.showMessageDialog(this, "Only .obj files can be imported.", "Import", JOptionPane.WARNING_MESSAGE);
            } else if (onImport != null) {
                onImport.accept(file.getAbsolutePath());
            }
        }

        //give the keys back to the canvas after the dialog closes
        canvasPanel.requestFocusInWindow();
    }

    public void setOnImport(Consumer<String> onImport) {
        this.onImport = onImport;
    }

    public void setOnLoadDemo(Runnable onLoadDemo) {
        this.onLoadDemo = onLoadDemo;
    }

    public void setOnClear(Runnable onClear) {
        this.onClear = onClear;
    }

    public void setOnTransformationModeChanged(Consumer<TransformationMode> onTransformationModeChanged) {
        this.onTransformationModeChanged = onTransformationModeChanged;
    }

    public void setOnColorChanged(Consumer<Integer> onColorChanged) {
        this.onColorChanged = onColorChanged;
    }

    public void setOnTranslateStepChanged(Consumer<Double> onTranslateStepChanged) {
        this.onTranslateStepChanged = onTranslateStepChanged;
    }

    public void setOnRotateStepChanged(Consumer<Double> onRotateStepChanged) {
        this.onRotateStepChanged = onRotateStepChanged;
    }

    public void setOnScaleStepChanged(Consumer<Double> onScaleStepChanged) {
        this.onScaleStepChanged = onScaleStepChanged;
    }

    //initial values shown in the spinners, set by the controller
    public void setTransformationSteps(double translateStep, double rotateStepDegrees, double scaleStep) {
        translateStepSpinner.setValue(translateStep);
        rotateStepSpinner.setValue(rotateStepDegrees);
        scaleStepSpinner.setValue(scaleStep);
    }

    public CanvasPanel getPanel() {
        return canvasPanel;
    }
}
