package model;

import solid.Solid;
import transforms.Camera;
import transforms.Mat4;

import java.util.ArrayList;
import java.util.List;

//all solids of the scene (the renderer draws them in this order) + camera
public class SceneModel {
    private final List<Solid> solids;
    private Camera camera;

    public SceneModel() {
        this.solids = new ArrayList<>();
        this.camera = new Camera();
    }

    public Camera getCamera() {
        return camera;
    }

    //Camera is immutable (withPosition, forward ... return a new instance), so every change has to be set back here
    public void setCamera(Camera camera) {
        if (camera != null)
            this.camera = camera;
    }

    public List<Solid> getSolids() {
        return solids;
    }

    public int getSolidsCount() {
        return solids.size();
    }

    public Solid getSolid(int index) {
        return solids.get(index);
    }

    public boolean contains(Solid solid) {
        return solids.contains(solid);
    }

    public void addSolid(Solid solid) {
        solids.add(solid);
    }

    //adds the solid and places it into the scene with the given model matrix
    public void addSolid(Solid solid, Mat4 modelMatrix) {
        solid.setModelMatrix(modelMatrix);
        solids.add(solid);
    }

    public void removeAllSolids() {
        solids.clear();
    }

    public void removeSolid(Solid solid) {
        solids.remove(solid);
    }
}
