package solid;

import transforms.Mat4;

//solid that can be moved, rotated and scaled by its model matrix
public interface Transformable {
    void setModelMatrix(Mat4 modelMatrix);

    void translate(double dx, double dy, double dz);

    void translateX(double step);

    void translateX();

    void translateY(double step);

    void translateY();

    void translateZ(double step);

    void translateZ();

    void rotateX(double step, boolean bySolidAxes);

    void rotateX(boolean bySolidAxes);

    void rotateY(double step, boolean bySolidAxes);

    void rotateY(boolean bySolidAxes);

    void rotateZ(double step, boolean bySolidAxes);

    void rotateZ(boolean bySolidAxes);

    void scale(double step);

    void scale();
}
