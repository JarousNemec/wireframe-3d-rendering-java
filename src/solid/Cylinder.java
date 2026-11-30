package solid;

import transforms.Point3D;

//cylinder: bottom circle + top circle + vertical edges
//source: https://en.wikipedia.org/wiki/Cylinder
//example: https://www.songho.ca/opengl/gl_cylinder.html
//circle: x = r * cos(t), y = r * sin(t) -> https://en.wikipedia.org/wiki/Circle
public class Cylinder extends TransformableSolid {
    public static final int DEFAULT_SEGMENT_COUNT = 16;
    public static final double DEFAULT_RADIUS = 0.5;
    private final int segments;         //points on circle
    private final double radius;

    public Cylinder() {
        this.segments = DEFAULT_SEGMENT_COUNT;
        this.radius = DEFAULT_RADIUS;
        calculatePoints();
    }

    public Cylinder(int segments, double radius) {
        this.segments = segments;
        this.radius = radius;
        calculatePoints();
    }

    private void calculatePoints() {
        double angleStep = 2 * Math.PI / segments;  //360° / n

        //Points of the bottom circle, we go around it with a constant angle step.
        //v0 .. v(n - 1)
        //x = r * cos(a), y = r * sin(a)
        for (int i = 0; i < segments; i++) {
            double angle = i * angleStep;
            vb.add(new Point3D(radius * Math.cos(angle), radius * Math.sin(angle), -0.5));
        }

        //The top circle is the same, only moved up.
        //v(n) .. v(2n - 1)
        //x = r * cos(a), y = r * sin(a)
        for (int i = 0; i < segments; i++) {
            double angle = i * angleStep;
            vb.add(new Point3D(radius * Math.cos(angle), radius * Math.sin(angle), 0.5));
        }

        //Every point is joined with its neighbour on the circle and with the point right above it.
        for (int i = 0; i < segments; i++) {
            int next = i + 1;
            if (next == segments)
                next = 0;               //last -> first

            int bottom = i;
            int bottomNext = next;
            int top = i + segments;     //top = bottom + n
            int topNext = next + segments;

            addIndices(bottom, bottomNext); //bottom circle
            addIndices(top, topNext);       //top circle
            addIndices(bottom, top);        //vertical
        }
    }
}
