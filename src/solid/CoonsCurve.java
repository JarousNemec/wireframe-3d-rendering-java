package solid;

import transforms.Cubic;
import transforms.Point3D;

//Coons cubic (uniform cubic B-spline segment)
//control points: P0, P1, P2, P3, the curve approximates them and goes through none of them
//it starts at (P0 + 4 P1 + P2) / 6 and ends at (P1 + 4 P2 + P3) / 6, so it stays near P1 and P2
public class CoonsCurve extends CubicCurve {
    public CoonsCurve(Point3D[] controlPoints, int segments) {
        super(Cubic.COONS, controlPoints, segments);
    }

    public CoonsCurve(Point3D[] controlPoints) {
        super(Cubic.COONS, controlPoints);
    }
}
