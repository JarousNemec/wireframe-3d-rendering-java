package solid;

import transforms.Point3D;

//arrow in the XY plane pointing along X, length 1
public class Arrow extends TransformableSolid {

    public Arrow() {
        vb.add(new Point3D(0, 0, 0));       //v0 start
        vb.add(new Point3D(0.8, 0, 0));     //v1 base of the head
        vb.add(new Point3D(0.8, -0.2, 0));  //v2
        vb.add(new Point3D(1, 0, 0));       //v3 tip
        vb.add(new Point3D(0.8, 0.2, 0));   //v4

        addIndices(0, 1);               //shaft
        addIndices(2, 3, 2, 4, 4, 3);   //head
    }
}
