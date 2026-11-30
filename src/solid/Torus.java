package solid;

import transforms.Point3D;

//torus: small circles (tube) placed around big circle
public class Torus extends Solid {

    public Torus() {
        int bigCount = 24;              //small circles around
        int smallCount = 12;            //points on small circle
        double bigRadius = 0.35;        //R, center -> middle of tube
        double smallRadius = 0.15;      //r, tube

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
