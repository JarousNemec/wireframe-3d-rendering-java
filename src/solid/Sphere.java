package solid;

import transforms.Point3D;

//sphere: horizontal circles (parallels) + vertical lines (meridians)
//source: https://en.wikipedia.org/wiki/Spherical_coordinate_system
//example: https://www.songho.ca/opengl/gl_sphere.html (UV sphere: stacks + sectors)
//wiki measures the angle from the Z axis (θ), here it is from the equator, so sin and cos are swapped
public class Sphere extends TransformableSolid {
    public static final int DEFAULT_CIRCLE_COUNT = 9;
    public static final int DEFAULT_POINTS_ON_CIRCLE = 16;
    public static final double DEFAULT_RADIUS = 0.5;
    private final int circles;          //bottom -> top, first and last = poles
    private final int pointsOnCircle;
    private final double radius;        //R

    public Sphere() {
        this.circles = DEFAULT_CIRCLE_COUNT;
        this.pointsOnCircle = DEFAULT_POINTS_ON_CIRCLE;
        this.radius = DEFAULT_RADIUS;
        calculatePoints();
    }

    public Sphere(int circles, int pointsOnCircle, double radius) {
        this.circles = circles;
        this.pointsOnCircle = pointsOnCircle;
        this.radius = radius;
        calculatePoints();
    }

    private void calculatePoints() {
        //We go from the bottom pole to the top one and at every height we put one horizontal circle.
        //index = i * pointsOnCircle + j (circle i, point j)
        for (int i = 0; i < circles; i++) {
            //-90° .. +90°
            double verticalAngle = -Math.PI / 2 + i * Math.PI / (circles - 1);
            //z = R * sin(b), r = R * cos(b)
            double z = radius * Math.sin(verticalAngle);
            double circleRadius = radius * Math.cos(verticalAngle);    //smaller near poles

            //x = r * cos(a), y = r * sin(a)
            for (int j = 0; j < pointsOnCircle; j++) {
                double angle = j * 2 * Math.PI / pointsOnCircle;
                vb.add(new Point3D(circleRadius * Math.cos(angle), circleRadius * Math.sin(angle), z));
            }
        }

        //Every point is joined with its neighbour on the same circle and with the point on the circle above.
        for (int i = 0; i < circles; i++) {
            for (int j = 0; j < pointsOnCircle; j++) {
                int nextJ = j + 1;
                if (nextJ == pointsOnCircle)
                    nextJ = 0;          //last -> first

                int current = i * pointsOnCircle + j;
                int right = i * pointsOnCircle + nextJ;     //same circle
                int up = (i + 1) * pointsOnCircle + j;      //circle above

                addIndices(current, right);
                if (i < circles - 1)                        //top has nothing above
                    addIndices(current, up);
            }
        }
    }
}
