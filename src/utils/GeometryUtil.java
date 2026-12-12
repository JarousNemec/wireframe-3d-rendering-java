package utils;

public class GeometryUtil {
    private GeometryUtil() {
    }

    //squared distance of the point P from the segment AB, used for selecting a solid by its edge
    public static double distanceSquaredToSegment(int px, int py, int ax, int ay, int bx, int by) {
        //parameter to line equation
        double t = projectOntoSegment(px, py, ax, ay, bx, by);

        //calculate the point on the segment that is closest to the observed point
        //parametrized line equation
        double closestX = lerp(ax, bx, t);
        double closestY = lerp(ay, by, t);

        //calculate the length of the vector from the closest point to the observed point
        return distanceSquared(closestX, closestY, px, py);
    }

    public static double lerp(double a, double b, double t) {
        return a + t * (b - a);
    }

    public static double projectOntoSegment(int px, int py, int ax, int ay, int bx, int by) {
        //vector of the segment
        double vx = bx - ax;
        double vy = by - ay;

        //vector from A to Point
        double ux = px - ax;
        double uy = py - ay;

        //squared length of the segment
        double vLengthSq = lengthSquared(vx, vy);

        //squared length of the segment must not be zero to avoid division by zero
        if (vLengthSq <= 0) return 0;

        //dot product of the segment vector and the observed point vector
        double dotProduct = dot(vx, vy, ux, uy);

        //scalar product divided by the squared length gives us the position of the closest point as a portion of the segment
        double t = dotProduct / vLengthSq;

        //handle edge cases where the observed point lies before the start or past the end of the segment, so the closest point is one of the segment's endpoints
        if (t < 0) t = 0;
        else if (t > 1) t = 1;

        return t;
    }

    public static double distanceSquared(double x1, double y1, double x2, double y2) {
        double diffX = x2 - x1;
        double diffY = y2 - y1;
        return diffX * diffX + diffY * diffY;
    }

    public static double dot(double vx, double vy, double ux, double uy) {
        return vx * ux + vy * uy;
    }

    public static double lengthSquared(double x, double y) {
        return x * x + y * y;
    }
}
