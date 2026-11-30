package solid;

import transforms.Point3D;

//cube, edge 1, center in origin
//source: https://en.wikipedia.org/wiki/Cube
public class Cube extends TransformableSolid {

    public Cube() {
        //Four corners of the bottom square, then the same four corners one unit higher.
        //bottom
        vb.add(new Point3D(-0.5, -0.5, -0.5)); //v0
        vb.add(new Point3D(0.5, -0.5, -0.5));  //v1
        vb.add(new Point3D(0.5, 0.5, -0.5));   //v2
        vb.add(new Point3D(-0.5, 0.5, -0.5));  //v3
        //top
        vb.add(new Point3D(-0.5, -0.5, 0.5));  //v4
        vb.add(new Point3D(0.5, -0.5, 0.5));   //v5
        vb.add(new Point3D(0.5, 0.5, 0.5));    //v6
        vb.add(new Point3D(-0.5, 0.5, 0.5));   //v7

        //Edges: both squares and then the four vertical edges that join them.
        addIndices(0, 1, 1, 2, 2, 3, 3, 0);    //bottom
        addIndices(4, 5, 5, 6, 6, 7, 7, 4);    //top
        addIndices(0, 4, 1, 5, 2, 6, 3, 7);    //vertical
    }
}
