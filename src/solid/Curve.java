package solid;

import transforms.Point3D;

public class Curve extends TransformableSolid {
    public Curve() {

        int n = 200;
        int periods = 3;
        double amplitude = 0.5;

        for (int i = 0; i <= n; i++) {
            double t = i / (double) n;
            //centered around the local origin like the other solids, so it rotates and scales in place
            double x = t - 0.5;
            double y = 0;
            double z = amplitude * Math.sin(2 * Math.PI * periods * t);
            vb.add(new Point3D(x, y, z));

        }
        //polyline: every point is joined with the next one
        //addIndices, not ib.add(i, i + 1) -> that is ArrayList.add(index, element) and inserts one value at a position
        for (int i = 0; i < vb.size() - 1; i++) {
            addIndices(i, i + 1);
        }
    }
}
