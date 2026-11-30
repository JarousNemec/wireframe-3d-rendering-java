package solid;

import transforms.Point3D;

//star prism: like cylinder, points alternate tip / inner corner
public class StarPrism extends Solid {

    public StarPrism() {
        int count = 10;                 //5 tips + 5 inner corners
        double outerRadius = 0.5;       //tip
        double innerRadius = 0.2;       //inner corner
        double angleStep = 2 * Math.PI / count;     //36°

        //Points of the bottom star, the distance from the center switches between far and near.
        //v0 .. v9
        //x = r * cos(a), y = r * sin(a)
        for (int i = 0; i < count; i++) {
            double angle = i * angleStep;
            double radius = innerRadius;
            if (i % 2 == 0)
                radius = outerRadius;   //even = tip
            vb.add(new Point3D(radius * Math.cos(angle), radius * Math.sin(angle), -0.5));
        }

        //The top star is the same, only moved up.
        //v10 .. v19
        for (int i = 0; i < count; i++) {
            double angle = i * angleStep;
            double radius = innerRadius;
            if (i % 2 == 0)
                radius = outerRadius;
            vb.add(new Point3D(radius * Math.cos(angle), radius * Math.sin(angle), 0.5));
        }

        //Every point is joined with its neighbour on the star and with the point right above it.
        for (int i = 0; i < count; i++) {
            int next = i + 1;
            if (next == count)
                next = 0;               //last -> first

            int bottom = i;
            int bottomNext = next;
            int top = i + count;        //top = bottom + n
            int topNext = next + count;

            addIndices(bottom, bottomNext); //bottom star
            addIndices(top, topNext);       //top star
            addIndices(bottom, top);        //vertical
        }
    }
}
