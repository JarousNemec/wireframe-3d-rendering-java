package renderer;

import rasterize.LineRasterizer;
import solid.Solid;
import transforms.Mat4;
import transforms.Mat4Identity;
import transforms.Point3D;
import transforms.Vec3D;
import utils.ColorUtil;

import java.util.ArrayList;
import java.util.List;

public class WireRenderer implements Renderer {

    private LineRasterizer lineRasterizer;
    private Mat4 viewMatrix = new Mat4Identity();
    private Mat4 projMatrix = new Mat4Identity();

    private int height = 1;
    private int width = 1;

    public WireRenderer(LineRasterizer lineRasterizer) {
        this.lineRasterizer = lineRasterizer;
    }

    public void setLineRasterizer(LineRasterizer lineRasterizer) {
        this.lineRasterizer = lineRasterizer;
    }

    public LineRasterizer getLineRasterizer() {
        return lineRasterizer;
    }

    public void render(Solid solid) {
        lineRasterizer.setColor(solid.isSelected() ? ColorUtil.SELECTED_LINE_COLOR : solid.getColor());
        for (ScreenEdge edge : projectEdges(solid))
            lineRasterizer.rasterize(edge.x1(), edge.y1(), edge.x2(), edge.y2());
        lineRasterizer.resetColor();
    }

    //the pipeline without rasterization: visible edges of the solid in window coordinates
    //shared by the rendering and the selection, so both always work with the same picture
    public List<ScreenEdge> projectEdges(Solid solid) {
        var vertices = solid.getVb();

        //model space -> world space -> view camera space -> clip space
        //the MVP matrix is computed once for the whole solid, not for every point
        Mat4 mvp = solid.getModelMatrix().mul(viewMatrix).mul(projMatrix);

        //every vertex is transformed only once, even if it is shared by more edges
        Point3D[] csVertices = new Point3D[vertices.size()];
        for (int i = 0; i < vertices.size(); i++) {
            csVertices[i] = vertices.get(i).mul(mvp);
        }

        //get the order of connections between points
        var indexes = solid.getIb();

        List<ScreenEdge> edges = new ArrayList<>(indexes.size() / 2);
        for (int i = 0; i < indexes.size() - 1; i = i + 2) {

            var indexA = indexes.get(i);
            var indexB = indexes.get(i + 1);

            //points of the edge, already in clip space
            var pA = csVertices[indexA];
            var pB = csVertices[indexB];

            //clip
            //edge is thrown away if any of its points is outside
            if (!isInside(pA) || !isInside(pB))
                continue;

            //dehomogenize -> divide by w
            Vec3D vA = pA.mul(1 / pA.getW()).ignoreW();
            Vec3D vB = pB.mul(1 / pB.getW()).ignoreW();

            //transform to window
            vA = transformToWindow(vA);
            vB = transformToWindow(vB);

            //rounded to the nearest pixel, (int) would cut the decimal part off
            edges.add(new ScreenEdge((int) Math.round(vA.getX()), (int) Math.round(vA.getY()), (int) Math.round(vB.getX()), (int) Math.round(vB.getY())));
        }
        return edges;
    }

    // Transformation from NDC [-1, 1] to Window coordinates [0, width-1] x [0, height-1]
    // Formula: x = (width - 1) * (x + 1) / 2; y = (height - 1) * (1 - y) / 2;
    private Vec3D transformToWindow(Vec3D vec) {
        return vec
                .mul(new Vec3D(1, -1, 1)) // Invert Y axis (NDC Y goes up, screen Y goes down)
                .add(new Vec3D(1, 1, 0))  // Shift origin [0,0] from center to top-left: range [-1, 1] -> [0, 2]
                .mul(new Vec3D(((double) this.width - 1) / 2, ((double) this.height - 1) / 2, 1)); // Scale [0, 2] range to actual window pixel dimensions
    }


    //is point inside the view volume (clip space, before dividing by w)
    //Mat4PerspRH maps the visible space to [-1,1] x [-1,1] x [0,1] -> z starts at 0, not -w
    private boolean isInside(Point3D p) {
        double w = p.getW();
        return -w <= p.getX() && p.getX() <= w
                && -w <= p.getY() && p.getY() <= w
                && 0 <= p.getZ() && p.getZ() <= w;
    }

    public void render(List<? extends Solid> solids) {
        for (var target : solids)
            render(target);
    }

    public void setViewMatrix(Mat4 viewMatrix) {
        this.viewMatrix = viewMatrix;
    }

    public void setProjMatrix(Mat4 projMatrix) {
        this.projMatrix = projMatrix;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }
}
