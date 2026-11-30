package solid;

import transforms.Mat4;

//solid that can be moved, rotated and scaled by its model matrix
public interface Transformable {
    void setModelMatrix(Mat4 modelMatrix);
}
