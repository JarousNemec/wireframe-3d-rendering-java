package solid;

import transforms.Point3D;

//icosahedron (20 triangles), layers top -> bottom:
//top point, upper ring 5, lower ring 5 (turned 36°), bottom point
//source: https://en.wikipedia.org/wiki/Regular_icosahedron
//example: https://www.songho.ca/opengl/gl_sphere.html (section IcoSphere)
//rings at elevation ±atan(1/2) = ±26.565°, sin(atan(1/2)) = 1/sqrt(5) -> ring height R/sqrt(5), ring radius 2R/sqrt(5)
public class Icosahedron extends TransformableSolid {
    public static final double DEFAULT_RADIUS = 0.5;
    private final double radius;        //R, center -> vertex

    public Icosahedron() {
        this.radius = DEFAULT_RADIUS;
        calculatePoints();
    }

    public Icosahedron(double radius) {
        this.radius = radius;
        calculatePoints();
    }

    private void calculatePoints() {
        double angleStep = 2 * Math.PI / 5;     //72°
        //These two numbers make all edges the same length (regular icosahedron).
        //ring height = R / sqrt(5)    (0.224 for R = 0.5)
        //ring radius = 2R / sqrt(5)   (0.447 for R = 0.5)
        double ringHeight = radius / Math.sqrt(5);
        double ringRadius = 2 * radius / Math.sqrt(5);

        //The top point sits on the Z axis.
        //v0
        vb.add(new Point3D(0, 0, radius));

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
        vb.add(new Point3D(0, 0, -radius));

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
