package solid;

import transforms.Point3D;

//cone: circle at bottom + apex
public class Cone extends Solid {

    public Cone() {
        int segments = 16;              //points on circle
        double radius = 0.5;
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

        //The apex is a single point above the center of the circle.
        //v16
        vb.add(new Point3D(0, 0, 0.5));
        int apex = segments;

        //Every circle point is joined with the next one and with the apex.
        for (int i = 0; i < segments; i++) {
            int next = i + 1;
            if (next == segments)
                next = 0;               //last -> first

            addIndices(i, next);        //circle
            addIndices(i, apex);        //side
        }
    }
}
