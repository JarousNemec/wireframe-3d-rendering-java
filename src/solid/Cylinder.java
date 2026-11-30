package solid;

import transforms.Point3D;

//cylinder: bottom circle + top circle + vertical edges
public class Cylinder extends Solid {

    public Cylinder() {
        int segments = 16;              //points on circle
        double radius = 0.5;
        double angleStep = 2 * Math.PI / segments;  //360° / n

        //Points of the bottom circle, we go around it with a constant angle step.
        //v0 .. v15
        //x = r * cos(a), y = r * sin(a)
        for (int i = 0; i < segments; i++) {
            double angle = i * angleStep;
            vb.add(new Point3D(radius * Math.cos(angle), radius * Math.sin(angle), -0.5));
        }

        //The top circle is the same, only moved up.
        //v16 .. v31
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
