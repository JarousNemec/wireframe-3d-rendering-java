package solid;

import transforms.Cubic;
import transforms.Point3D;

//Bezier cubic
//control points: P0 (start), P1, P2 (pull the curve towards them), P3 (end)
//the curve goes through P0 and P3, it leaves P0 in the direction of P1 and comes to P3 from the direction of P2
public class BezierCurve extends CubicCurve {
    public BezierCurve(Point3D[] controlPoints, int segments) {
        super(Cubic.BEZIER, controlPoints, segments);
    }

    public BezierCurve(Point3D[] controlPoints) {
        super(Cubic.BEZIER, controlPoints);
    }
}
