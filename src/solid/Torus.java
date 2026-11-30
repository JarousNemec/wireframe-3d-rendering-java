package solid;

import transforms.Point3D;

//torus: small circles (tube) placed around big circle
//source: https://en.wikipedia.org/wiki/Torus (section Geometry)
//example: https://www.songho.ca/opengl/gl_torus.html
public class Torus extends TransformableSolid {
    public static final int DEFAULT_BIG_COUNT = 24;
    public static final int DEFAULT_SMALL_COUNT = 12;
    public static final double DEFAULT_BIG_RADIUS = 0.35;
    public static final double DEFAULT_SMALL_RADIUS = 0.15;
    private final int bigCount;         //small circles around
    private final int smallCount;       //points on small circle
    private final double bigRadius;     //R, center -> middle of tube
    private final double smallRadius;   //r, tube

    public Torus() {
        this.bigCount = DEFAULT_BIG_COUNT;
        this.smallCount = DEFAULT_SMALL_COUNT;
        this.bigRadius = DEFAULT_BIG_RADIUS;
        this.smallRadius = DEFAULT_SMALL_RADIUS;
        calculatePoints();
    }

    public Torus(int bigCount, int smallCount, double bigRadius, double smallRadius) {
        this.bigCount = bigCount;
        this.smallCount = smallCount;
        this.bigRadius = bigRadius;
        this.smallRadius = smallRadius;
        calculatePoints();
    }

    private void calculatePoints() {
        //We walk around the big circle and at every step we put one small circle (cross-section of the tube).
        //index = i * smallCount + j (small circle i, point j)
        for (int i = 0; i < bigCount; i++) {
            double bigAngle = i * 2 * Math.PI / bigCount;       //u

            for (int j = 0; j < smallCount; j++) {
                double smallAngle = j * 2 * Math.PI / smallCount;   //v

                //x = (R + r * cos(v)) * cos(u)
                //y = (R + r * cos(v)) * sin(u)
                //z = r * sin(v)
                double distance = bigRadius + smallRadius * Math.cos(smallAngle);
                double x = distance * Math.cos(bigAngle);
                double y = distance * Math.sin(bigAngle);
                double z = smallRadius * Math.sin(smallAngle);
                vb.add(new Point3D(x, y, z));
            }
        }

        //Every point is joined with its neighbour on the same small circle and with the same point on the next small circle.
        for (int i = 0; i < bigCount; i++) {
            int nextI = i + 1;
            if (nextI == bigCount)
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
