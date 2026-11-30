package solid;

import transforms.Point3D;

//icosahedron (20 triangles), layers top -> bottom:
//top point, upper ring 5, lower ring 5 (turned 36°), bottom point
public class Icosahedron extends Solid {

    public Icosahedron() {
        double angleStep = 2 * Math.PI / 5;     //72°
        //These two numbers make all edges the same length (regular icosahedron).
        //R = 0.5 (center -> vertex)
        //ring height = R / sqrt(5) = 0.224
        //ring radius = 2R / sqrt(5) = 0.447
        double ringHeight = 0.224;
        double ringRadius = 0.447;

        //The top point sits on the Z axis.
        //v0
        vb.add(new Point3D(0, 0, 0.5));

        //Upper ring is a pentagon a bit below the top point.
        //v1 .. v5
        //x = r * cos(a), y = r * sin(a)
        for (int i = 0; i < 5; i++) {
            double angle = i * angleStep;
            vb.add(new Point3D(ringRadius * Math.cos(angle), ringRadius * Math.sin(angle), ringHeight));
        }

        //Lower ring is the same pentagon, but lower and turned by half a step, so its points lie between the upper ones.
        //v6 .. v10, +36°
        for (int i = 0; i < 5; i++) {
            double angle = i * angleStep + angleStep / 2;
            vb.add(new Point3D(ringRadius * Math.cos(angle), ringRadius * Math.sin(angle), -ringHeight));
        }

        //The bottom point sits on the Z axis, opposite to the top one.
        //v11
        vb.add(new Point3D(0, 0, -0.5));

        //In each step we add the 6 edges that belong to one position on the rings (5 x 6 = 30 edges).
        int top = 0;
        int bottom = 11;
        for (int i = 0; i < 5; i++) {
            int next = i + 1;
            if (next == 5)
                next = 0;               //last -> first

            int upper = 1 + i;          //upper ring from v1
            int upperNext = 1 + next;
            int lower = 6 + i;          //lower ring from v6
            int lowerNext = 6 + next;

            addIndices(top, upper);         //top -> upper
            addIndices(upper, upperNext);   //upper ring
            addIndices(upper, lower);       //zigzag
            addIndices(lower, upperNext);   //zigzag
            addIndices(lower, lowerNext);   //lower ring
            addIndices(lower, bottom);      //lower -> bottom
        }
    }
}
