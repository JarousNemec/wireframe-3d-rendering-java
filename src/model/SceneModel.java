package model;

import solid.AxisX;
import solid.AxisY;
import solid.AxisZ;
import solid.Solid;
import solid.TransformableSolid;
import transforms.Camera;
import transforms.Mat4;

import java.util.ArrayList;
import java.util.List;

//all solids of the scene (the renderer draws them in this order) + axes + camera
public class SceneModel {
    //only transformable solids, so axes can't even be added here
    private final List<TransformableSolid> solids;
    //axes are kept apart from the solids, so they are never selected or transformed by a model matrix
    private final List<Solid> axes;
    private Camera camera;

    public SceneModel() {
        this.solids = new ArrayList<>();
        this.axes = List.of(new AxisX(), new AxisY(), new AxisZ());   //fixed, can't be added or removed
        this.camera = new Camera();
    }

    public List<Solid> getAxes() {
        return axes;
    }

    public Camera getCamera() {
        return camera;
    }

    //Camera is immutable (withPosition, forward ... return a new instance), so every change has to be set back here
    public void setCamera(Camera camera) {
        if (camera != null)
            this.camera = camera;
    }

    public List<TransformableSolid> getSolids() {
        return solids;
    }

    public int getSolidsCount() {
        return solids.size();
    }

    public TransformableSolid getSolid(int index) {
        return solids.get(index);
    }

    public boolean contains(TransformableSolid solid) {
        return solids.contains(solid);
    }

    public void addSolid(TransformableSolid solid) {
        solids.add(solid);
    }

    //adds the solid and places it into the scene with the given model matrix
    public void addSolid(TransformableSolid solid, Mat4 modelMatrix) {
        solid.setModelMatrix(modelMatrix);
        solids.add(solid);
    }

    public void removeAllSolids() {
        solids.clear();
    }

    public void removeSolid(TransformableSolid solid) {
        solids.remove(solid);
    }

    public void clearSelection() {
        for (TransformableSolid solid : solids)
            solid.setSelected(false);
    }

    public void setAllSelected(){
        for (TransformableSolid solid : solids)
            solid.setSelected(true);
    }
}
