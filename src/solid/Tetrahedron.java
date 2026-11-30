package solid;

import transforms.Point3D;

//tetrahedron: triangle base + top
//source: https://en.wikipedia.org/wiki/Tetrahedron
public class Tetrahedron extends TransformableSolid {

    public Tetrahedron() {
        //The base is an equilateral triangle, its corners are evenly spread on a circle.
        //base on circle r = 0.5, angles 0°, 120°, 240°
        //x = r * cos(a), y = r * sin(a) -> 0.5 * cos(120°) = -0.25, 0.5 * sin(120°) = 0.433
        vb.add(new Point3D(0.5, 0, -0.2));        //v0
        vb.add(new Point3D(-0.25, 0.433, -0.2));  //v1
        vb.add(new Point3D(-0.25, -0.433, -0.2)); //v2

        //The top is right above the center of the base.
        //height 0.7 -> all edges ~0.866
        vb.add(new Point3D(0, 0, 0.5));           //v3

        //Edges: the triangle of the base and then every base corner to the top.
        addIndices(0, 1, 1, 2, 2, 0);   //base
        addIndices(0, 3, 1, 3, 2, 3);   //sides
    }
}
