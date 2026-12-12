package solid;

import transforms.Point3D;

//conical spiral: helix on the surface of a cone, the radius grows with the height
//source: https://en.wikipedia.org/wiki/Conical_spiral
//x = r(t) * cos(2 * PI * turns * t), y = r(t) * sin(2 * PI * turns * t), z = height * t, r(t) = radius * t, t from [0, 1]
//the tip of the cone is at the bottom, the curve is shifted down by half of the height, so it is centered around the local origin
//like the other solids and fits into the cube [-0.5, 0.5]^3
public class ConicalSpiral extends TransformableSolid {
    public static final int DEFAULT_SEGMENTS = 200;
    public static final int DEFAULT_TURNS = 5;
    public static final double DEFAULT_RADIUS = 0.5;
    public static final double DEFAULT_HEIGHT = 1;
    private final int segments;         //line segments of the polyline, the more the smoother
    private final int turns;            //how many times the curve goes around the axis
    private final double radius;        //radius at the top (t = 1)
    private final double height;        //tip -> top

    public ConicalSpiral() {
        this(DEFAULT_SEGMENTS, DEFAULT_TURNS, DEFAULT_RADIUS, DEFAULT_HEIGHT);
    }

    public ConicalSpiral(int segments, int turns, double radius, double height) {
        this.segments = segments;
        this.turns = turns;
        this.radius = radius;
        this.height = height;
        calculatePoints();
    }

    private void calculatePoints() {
        //i <= segments, so the last point is exactly t = 1
        for (int i = 0; i <= segments; i++) {
            double t = i / (double) segments;
            double angle = 2 * Math.PI * turns * t;
            double r = radius * t;
            double x = r * Math.cos(angle);
            double y = r * Math.sin(angle);
            double z = height * t - height / 2;
            vb.add(new Point3D(x, y, z));
        }

        //polyline: every point is joined with the next one
        for (int i = 0; i < segments; i++)
            addIndices(i, i + 1);
    }
}
