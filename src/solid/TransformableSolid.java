package solid;

import transforms.Mat4;
import transforms.Mat4RotX;
import transforms.Mat4RotY;
import transforms.Mat4RotZ;
import transforms.Mat4Scale;
import transforms.Mat4Transl;
import transforms.Point3D;

//common parent of all solids that can be transformed, so setModelMatrix is written only once
//solids that must not be transformed (axes) extend Solid directly and don't have the setter at all
public abstract class TransformableSolid extends Solid implements Transformable {
    public static final double DEFAULT_TRANSLATE_STEP = 0.1;                //units
    public static final double DEFAULT_ROTATE_STEP = Math.toRadians(5);     //radians
    public static final double DEFAULT_SCALE_STEP = 1.1;                    //factor, > 1 grows, < 1 shrinks

    @Override
    public void setModelMatrix(Mat4 modelMatrix) {
        if (modelMatrix != null)
            this.modelMatrix = modelMatrix;
    }

    //points are row vectors (point * matrix), so the order of multiplication decides where the transformation happens:
    //  modelMatrix * T -> applied after the model matrix = along the world axes
    //  T * modelMatrix -> applied before the model matrix = in the solid's own axes, around its own center

    //translation goes along the world axes
    @Override
    public void translate(double dx, double dy, double dz) {
        modelMatrix = modelMatrix.mul(new Mat4Transl(dx, dy, dz));
    }

    @Override
    public void translateX(double step) {
        translate(step, 0, 0);
    }

    @Override
    public void translateX() {
        translateX(DEFAULT_TRANSLATE_STEP);
    }

    @Override
    public void translateY(double step) {
        translate(0, step, 0);
    }

    @Override
    public void translateY() {
        translateY(DEFAULT_TRANSLATE_STEP);
    }

    @Override
    public void translateZ(double step) {
        translate(0, 0, step);
    }

    @Override
    public void translateZ() {
        translateZ(DEFAULT_TRANSLATE_STEP);
    }

    //rotation always turns the solid in place around its center (its local origin), it doesn't orbit the world center
    //bySolidAxes = true  -> around the solid's own axes, they turn together with the solid
    //bySolidAxes = false -> around axes parallel to the world X, Y, Z going through the solid's center
    private void rotate(Mat4 rotation, boolean bySolidAxes) {
        if (bySolidAxes) {
            modelMatrix = rotation.mul(modelMatrix);
        } else {
            //move the center to the world origin, rotate there, move it back
            Point3D center = new Point3D(0, 0, 0).mul(modelMatrix);
            modelMatrix = modelMatrix
                    .mul(new Mat4Transl(-center.getX(), -center.getY(), -center.getZ()))
                    .mul(rotation)
                    .mul(new Mat4Transl(center.getX(), center.getY(), center.getZ()));
        }
    }

    @Override
    public void rotateX(double step, boolean bySolidAxes) {
        rotate(new Mat4RotX(step), bySolidAxes);
    }

    @Override
    public void rotateX(boolean bySolidAxes) {
        rotateX(DEFAULT_ROTATE_STEP, bySolidAxes);
    }

    @Override
    public void rotateY(double step, boolean bySolidAxes) {
        rotate(new Mat4RotY(step), bySolidAxes);
    }

    @Override
    public void rotateY(boolean bySolidAxes) {
        rotateY(DEFAULT_ROTATE_STEP, bySolidAxes);
    }

    @Override
    public void rotateZ(double step, boolean bySolidAxes) {
        rotate(new Mat4RotZ(step), bySolidAxes);
    }

    @Override
    public void rotateZ(boolean bySolidAxes) {
        rotateZ(DEFAULT_ROTATE_STEP, bySolidAxes);
    }

    //uniform scale, step is a factor (1.1 = 10 % bigger, 1 / 1.1 = back to the original size)
    @Override
    public void scale(double step) {
        modelMatrix = new Mat4Scale(step).mul(modelMatrix);
    }

    @Override
    public void scale() {
        scale(DEFAULT_SCALE_STEP);
    }
}
