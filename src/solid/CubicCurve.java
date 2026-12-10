package solid;

import transforms.Cubic;
import transforms.Mat4;
import transforms.Point3D;

//cubic curve given by 4 control points, drawn as a polyline
//Bezier, Ferguson and Coons cubics differ only in the base matrix, the sampling and the edges are the same for all of them:
//  point(t) = [t^3, t^2, t, 1] * baseMatrix * [P0, P1, P2, P3]
//the curve is sampled into (segments + 1) points for t from [0, 1] and the neighbouring points are joined by edges
//subclasses (BezierCurve, FergusonCurve, CoonsCurve) only pass their base matrix
public class CubicCurve extends TransformableSolid {
    public static final int DEFAULT_SEGMENTS = 100;
    public static final int CONTROL_POINTS_COUNT = 4;

    private final Mat4 baseMatrix;
    private final Point3D[] controlPoints;
    private int segments;

    //baseMatrix: Cubic.BEZIER, Cubic.FERGUSON or Cubic.COONS
    //controlPoints: exactly 4 points, their meaning depends on the base matrix (see the subclasses)
    //segments: number of line segments of the polyline, the more the smoother
    public CubicCurve(Mat4 baseMatrix, Point3D[] controlPoints, int segments) {
        if (controlPoints.length != CONTROL_POINTS_COUNT)
            throw new IllegalArgumentException("Cubic curve needs " + CONTROL_POINTS_COUNT + " control points, found " + controlPoints.length);

        this.baseMatrix = baseMatrix;
        //Point3D is immutable, copying the array is enough so a change of the caller's array doesn't change the curve
        this.controlPoints = controlPoints.clone();
        setSegments(segments);
    }

    public CubicCurve(Mat4 baseMatrix, Point3D[] controlPoints) {
        this(baseMatrix, controlPoints, DEFAULT_SEGMENTS);
    }

    public int getSegments() {
        return segments;
    }

    //changes the precision of the curve and computes its points again
    public void setSegments(int segments) {
        if (segments < 1)
            throw new IllegalArgumentException("Segments must be at least 1, found " + segments);
        this.segments = segments;
        generate();
    }

    public Point3D[] getControlPoints() {
        return controlPoints.clone();
    }

    //fills vb and ib from scratch, so it can be called again after the precision changes
    private void generate() {
        vb.clear();
        ib.clear();

        //the base matrix is multiplied by the control points only once here, compute(t) then just evaluates the polynomial
        Cubic cubic = new Cubic(baseMatrix, controlPoints);

        //i <= segments, so the last point is exactly t = 1
        for (int i = 0; i <= segments; i++)
            vb.add(cubic.compute(i / (double) segments));

        //polyline: every point is joined with the next one
        for (int i = 0; i < segments; i++)
            addIndices(i, i + 1);
    }
}
