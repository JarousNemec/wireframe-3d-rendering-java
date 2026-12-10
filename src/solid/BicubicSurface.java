package solid;

import transforms.Bicubic;
import transforms.Mat4;
import transforms.Point3D;

//bicubic surface given by a 4 x 4 grid of control points, drawn as a wire grid
//like the cubic curves, Bezier and Coons surfaces differ only in the base matrix, the sampling and the edges are the same:
//  each of the 4 rows of the grid is a cubic in u, the 4 points computed on them give a cubic in v
//the surface is sampled into (segments + 1) x (segments + 1) points for u, v from [0, 1]
//and the neighbouring points are joined in both directions (u lines and v lines)
//subclasses (BezierSurface, CoonsSurface) only pass their base matrix
public class BicubicSurface extends TransformableSolid {
    public static final int DEFAULT_SEGMENTS = 20;
    public static final int GRID_SIZE = 4;
    public static final int CONTROL_POINTS_COUNT = GRID_SIZE * GRID_SIZE;

    private final Mat4 baseMatrix;
    private final Point3D[] controlPoints;
    private int segments;

    //baseMatrix: Cubic.BEZIER or Cubic.COONS
    //controlPoints: exactly 16 points of the 4 x 4 grid, row by row (p11, p12, p13, p14, p21, ...)
    //segments: number of segments in each direction, the more the smoother
    public BicubicSurface(Mat4 baseMatrix, Point3D[] controlPoints, int segments) {
        if (controlPoints.length != CONTROL_POINTS_COUNT)
            throw new IllegalArgumentException("Bicubic surface needs " + CONTROL_POINTS_COUNT + " control points, found " + controlPoints.length);

        this.baseMatrix = baseMatrix;
        //Point3D is immutable, copying the array is enough so a change of the caller's array doesn't change the surface
        this.controlPoints = controlPoints.clone();
        setSegments(segments);
    }

    public BicubicSurface(Mat4 baseMatrix, Point3D[] controlPoints) {
        this(baseMatrix, controlPoints, DEFAULT_SEGMENTS);
    }

    public int getSegments() {
        return segments;
    }

    //changes the precision of the surface and computes its points again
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

        Bicubic surface = new Bicubic(baseMatrix, controlPoints);

        //vertices: row i is parameter u, column j is parameter v, the point index is i * (segments + 1) + j
        //i, j <= segments, so the edges of the surface are exactly u, v = 1
        for (int i = 0; i <= segments; i++) {
            double u = i / (double) segments;
            for (int j = 0; j <= segments; j++)
                vb.add(surface.compute(u, j / (double) segments));
        }

        //edges: each point is joined with the next one in the row (v line) and with the one below it in the next row (u line)
        int rowLength = segments + 1;
        for (int i = 0; i <= segments; i++) {
            for (int j = 0; j <= segments; j++) {
                int index = i * rowLength + j;
                if (j < segments)
                    addIndices(index, index + 1);
                if (i < segments)
                    addIndices(index, index + rowLength);
            }
        }
    }
}
