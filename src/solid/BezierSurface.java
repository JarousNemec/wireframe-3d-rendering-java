package solid;

import transforms.Cubic;
import transforms.Point3D;

//bicubic Bezier surface
//goes through the 4 corner control points only, the other 12 pull the surface towards them
//its border lines are the Bezier curves given by the border rows and columns of the grid
public class BezierSurface extends BicubicSurface {
    public BezierSurface(Point3D[] controlPoints, int segments) {
        super(Cubic.BEZIER, controlPoints, segments);
    }

    public BezierSurface(Point3D[] controlPoints) {
        super(Cubic.BEZIER, controlPoints);
    }
}
