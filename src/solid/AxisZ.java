package solid;

import transforms.Point3D;
import utils.ColorUtil;

//extends Solid, not TransformableSolid -> axes have no setModelMatrix, they always stay in the origin
public class AxisZ extends Solid{
    public AxisZ(){
        vb.add(new Point3D(0,0,0));
        vb.add(new Point3D(0,0,1));
        addIndices(0,1);
        setColor(ColorUtil.hexToInteger("#0000ff"));
    }
}
