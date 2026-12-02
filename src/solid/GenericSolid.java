package solid;

import transforms.Point3D;

import java.util.List;

//solid with vertices and indices given from outside (e.g. loaded from a file)
public class GenericSolid extends TransformableSolid {
    //replaces the current vertices, calling it twice doesn't pile them up
    public void setVertices(List<Point3D> vertices) {
        vb.clear();
        vb.addAll(vertices);
    }

    //replaces the current indices, two indices = one edge
    public void setIndices(List<Integer> indices) {
        ib.clear();
        ib.addAll(indices);
    }
}
