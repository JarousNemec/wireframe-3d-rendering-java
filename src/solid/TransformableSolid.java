package solid;

import transforms.Mat4;

//common parent of all solids that can be transformed, so setModelMatrix is written only once
//solids that must not be transformed (axes) extend Solid directly and don't have the setter at all
public abstract class TransformableSolid extends Solid implements Transformable {

    @Override
    public void setModelMatrix(Mat4 modelMatrix) {
        if (modelMatrix != null)
            this.modelMatrix = modelMatrix;
    }
}
