package transforms;

public class Point2i {
    public int x, y;

    public Point2i(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public static void swap(Point2i p1, Point2i p2) {
        int tX = p1.x;
        int tY = p1.y;

        p1.x = p2.x;
        p1.y = p2.y;
        p2.x = tX;
        p2.y = tY;
    }

    public Vec2D toVec2D() {
        return new Vec2D(x, y);
    }

    //rounds to the nearest pixel
    public static Point2i of(Vec2D v) {
        return new Point2i((int) Math.round(v.getX()), (int) Math.round(v.getY()));
    }

    public void swapAxes() {
        int t = this.x;
        this.x = this.y;
        this.y = t;
    }


}
