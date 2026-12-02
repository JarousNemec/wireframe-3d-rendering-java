package solid;

import transforms.Mat4;
import transforms.Mat4Identity;
import transforms.Point3D;
import utils.ColorUtil;
import java.util.ArrayList;
import java.util.Arrays;

public abstract class Solid {
    protected ArrayList<Point3D> vb = new ArrayList<>();
    protected ArrayList<Integer> ib = new ArrayList<>();
    protected int color = ColorUtil.DEFAULT_LINE_COLOR;
    protected Mat4 modelMatrix = new Mat4Identity();
    protected boolean selected = false;

    public ArrayList<Point3D> getVb() {
        return vb;
    }

    public ArrayList<Integer> getIb() {
        return ib;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public int getColor() {
        return this.color;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public void toggleSelected() {
        this.selected = !this.selected;
    }

    protected void addIndices(Integer... i) {
        ib.addAll(Arrays.asList(i));
    }

    protected void addIndices(ArrayList<Integer> i) {
        ib.addAll(i);
    }

    protected void addVertices(Point3D... v) {
        vb.addAll(Arrays.asList(v));
    }

    protected void addVertices(ArrayList<Point3D> v) {
        vb.addAll(v);
    }

    //only reading here (renderer needs it), the setter is in TransformableSolid
    public Mat4 getModelMatrix() {
        return modelMatrix;
    }
}
