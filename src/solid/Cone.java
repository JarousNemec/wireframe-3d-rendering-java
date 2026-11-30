package solid;

import transforms.Point3D;

//cone: circle at bottom + top
//source: https://en.wikipedia.org/wiki/Cone
//example: https://www.songho.ca/opengl/gl_cylinder.html (base radius 0 -> cone)
//circle: x = r * cos(t), y = r * sin(t) -> https://en.wikipedia.org/wiki/Circle
public class Cone extends TransformableSolid {
    public static final int DEFAULT_SEGMENT_COUNT = 16;
    public static final double DEFAULT_RADIUS = 0.5;
    private final int segments;
    private final double radius;

    public Cone() {
        this.segments = DEFAULT_SEGMENT_COUNT;
        this.radius = DEFAULT_RADIUS;
        calculatePoints();
    }

    public Cone(int segments, double radius){
        this.segments = segments;
        this.radius = radius;
        calculatePoints();
    }

    private void calculatePoints() {
        double angleStep = 2 * Math.PI / segments;  //360° / n

        //Points of the bottom circle, we go around it with a constant angle step.
        //v0 .. v15
        //x = r * cos(a), y = r * sin(a)
        for (int i = 0; i < segments; i++) {
            double angle = i * angleStep;
            double x = radius * Math.cos(angle);
            double y = radius * Math.sin(angle);
            vb.add(new Point3D(x, y, -0.5));
        }

        //The top is a single point above the center of the circle.
        //v16
        vb.add(new Point3D(0, 0, 0.5));
        int top = segments;

        //Every circle point is joined with the next one and with the top.
        for (int i = 0; i < segments; i++) {
            int next = i + 1;
            if (next == segments)
                next = 0;               //last -> first

            addIndices(i, next);        //circle
            addIndices(i, top);         //side
        }
    }
}
