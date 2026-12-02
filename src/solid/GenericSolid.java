package solid;

import transforms.Point3D;

import java.util.ArrayList;

public class GenericSolid extends TransformableSolid {
    public void setVertices(ArrayList<Point3D> v){
        this.addVertices(v);
    }

    public void setIndices(ArrayList<Integer> v){
        this.addIndices(v);
    }
}
