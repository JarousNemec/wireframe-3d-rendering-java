package solid;

import transforms.Cubic;
import transforms.Point3D;

//Ferguson (Hermite) cubic
//control points: P0 (start), P1 (end), T0 (tangent vector at the start), T1 (tangent vector at the end)
//T0 and T1 are directions, not positions: they are stored as Point3D only because Cubic takes 4 points
//the curve goes through P0 and P1, the longer the tangent, the more the curve bends in its direction
public class FergusonCurve extends CubicCurve {
    public FergusonCurve(Point3D[] controlPoints, int segments) {
        super(Cubic.FERGUSON, controlPoints, segments);
    }

    public FergusonCurve(Point3D[] controlPoints) {
        super(Cubic.FERGUSON, controlPoints);
    }
}
