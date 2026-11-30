package solid;

import transforms.Point3D;

//pyramid: square base 1x1 + top, height 1
//source: https://en.wikipedia.org/wiki/Square_pyramid
public class Pyramid extends TransformableSolid {

    public Pyramid() {
        //Four corners of the square base and one top point above its center.
        //base
        vb.add(new Point3D(-0.5, -0.5, -0.5)); //v0
        vb.add(new Point3D(0.5, -0.5, -0.5));  //v1
        vb.add(new Point3D(0.5, 0.5, -0.5));   //v2
        vb.add(new Point3D(-0.5, 0.5, -0.5));  //v3
        //top
        vb.add(new Point3D(0, 0, 0.5));        //v4

        //Edges: the square of the base and then every corner to the top.
        addIndices(0, 1, 1, 2, 2, 3, 3, 0);    //base
        addIndices(0, 4, 1, 4, 2, 4, 3, 4);    //sides
    }
}
