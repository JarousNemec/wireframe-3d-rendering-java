package solid;

import transforms.Point3D;

//sphere: horizontal circles (parallels) + vertical lines (meridians)
public class Sphere extends Solid {

    public Sphere() {
        int circles = 9;                //bottom -> top, first and last = poles
        int pointsOnCircle = 16;
        double radius = 0.5;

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
