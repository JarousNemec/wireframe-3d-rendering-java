package solid;

import transforms.Cubic;
import transforms.Point3D;

//bicubic Coons surface (uniform bicubic B-spline patch)
//approximates the control points and goes through none of them, not even the corners
//it stays near the 4 inner points of the grid, so it is smaller and smoother than the Bezier surface from the same points
public class CoonsSurface extends BicubicSurface {
    public CoonsSurface(Point3D[] controlPoints, int segments) {
        super(Cubic.COONS, controlPoints, segments);
    }

    public CoonsSurface(Point3D[] controlPoints) {
        super(Cubic.COONS, controlPoints);
    }
}
