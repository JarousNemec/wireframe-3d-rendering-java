package solid;

import transforms.Point3D;

//torus knot (trefoil): like torus, but middle of tube
//goes 2x around Z axis and 3x up/down
//source: https://en.wikipedia.org/wiki/Torus_knot (section Geometrical representation)
//example: https://www.songho.ca/opengl/gl_torus.html#example_knot
//wiki: x = r * cos(pt), y = r * sin(pt), z = -sin(qt), r = cos(qt) + 2, here p = 2, q = 3 and own radii
public class TorusKnot extends TransformableSolid {
    public static final int DEFAULT_COUNT = 96;
    public static final int DEFAULT_SMALL_COUNT = 8;
    public static final double DEFAULT_BIG_RADIUS = 0.3;
    public static final double DEFAULT_KNOT_RADIUS = 0.12;
    public static final double DEFAULT_SMALL_RADIUS = 0.05;
    private final int count;            //small circles along knot
    private final int smallCount;       //points on small circle
    private final double bigRadius;     //R
    private final double knotRadius;    //k, how far from big circle
    private final double smallRadius;   //r, tube

    public TorusKnot() {
        this.count = DEFAULT_COUNT;
        this.smallCount = DEFAULT_SMALL_COUNT;
        this.bigRadius = DEFAULT_BIG_RADIUS;
        this.knotRadius = DEFAULT_KNOT_RADIUS;
        this.smallRadius = DEFAULT_SMALL_RADIUS;
        calculatePoints();
    }

    public TorusKnot(int count, int smallCount, double bigRadius, double knotRadius, double smallRadius) {
        this.count = count;
        this.smallCount = smallCount;
        this.bigRadius = bigRadius;
        this.knotRadius = knotRadius;
        this.smallRadius = smallRadius;
        calculatePoints();
    }

    private void calculatePoints() {
        //We walk along the knot and at every step we put one small circle around it, like in the torus.
        //index = i * smallCount + j (small circle i, point j)
        for (int i = 0; i < count; i++) {
            double t = i * 2 * Math.PI / count;

            //The middle of the tube waves in and out and up and down, that is what ties the knot.
            //d = R + k * cos(3t), z = k * sin(3t)
            double centerDistance = bigRadius + knotRadius * Math.cos(3 * t);
            double centerZ = knotRadius * Math.sin(3 * t);

            for (int j = 0; j < smallCount; j++) {
                double smallAngle = j * 2 * Math.PI / smallCount;   //v

                //same as torus, u = 2t:
                //x = (d + r * cos(v)) * cos(2t)
                //y = (d + r * cos(v)) * sin(2t)
                //z = zc + r * sin(v)
                double distance = centerDistance + smallRadius * Math.cos(smallAngle);
                double x = distance * Math.cos(2 * t);
                double y = distance * Math.sin(2 * t);
                double z = centerZ + smallRadius * Math.sin(smallAngle);
                vb.add(new Point3D(x, y, z));
            }
        }

        //Edges are made the same way as in the torus: along the small circle and to the next small circle.
        for (int i = 0; i < count; i++) {
            int nextI = i + 1;
            if (nextI == count)
                nextI = 0;              //last -> first

            for (int j = 0; j < smallCount; j++) {
                int nextJ = j + 1;
                if (nextJ == smallCount)
                    nextJ = 0;          //last -> first

                int current = i * smallCount + j;
                int onSmallCircle = i * smallCount + nextJ;     //same small circle
                int onNextCircle = nextI * smallCount + j;      //next small circle

                addIndices(current, onSmallCircle);
                addIndices(current, onNextCircle);
            }
        }
    }
}
