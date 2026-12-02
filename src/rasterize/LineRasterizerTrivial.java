package rasterize;

import raster.Raster;
import transforms.Point2i;

//Implementation of line rasterizer that uses the Trivial (Naive) algorithm
public class LineRasterizerTrivial extends LineRasterizer {

    public LineRasterizerTrivial(Raster raster) {
        super(raster);
    }

    public LineRasterizerTrivial(Raster raster, int defaultColor) {
        super(raster, defaultColor);
    }

    @Override
    public void rasterize(int x1, int y1, int x2, int y2) {
        Point2i p1 = new Point2i(x1, y1);
        Point2i p2 = new Point2i(x2, y2);

        //Distances between points = lengths of triangle arms
        float dx = p2.x - p1.x;
        float dy = p2.y - p1.y;

        //Check for dividing by zero
        if (dx == 0 && dy == 0) {
            raster.setPixel(p1.x, p1.y, color);
            return;
        }

        //Tangent is the opposite side over the adjacent side. For example dy / dx depending on used quadrant.
        if (Math.abs(dx) >= Math.abs(dy)) {

            //Swap points if one is bigger than the other
            if (p1.x > p2.x) {
                Point2i.swap(p1, p2);
            }

            //Calculate the slopes for the slope-intercept form of the equation of a line segment
            float k = dy / dx;
            float q = p1.y - k * p1.x; //y = kx + q -> q = y - kx

            //Iterate through every point and draw it
            for (int x = p1.x; x <= p2.x; x++) {
                int y = Math.round(k * x + q);
                raster.setPixel(x, y, color);
            }

        } else {
            //Swap points if one is bigger than the other
            if (p1.y > p2.y) {
                Point2i.swap(p1, p2);
            }

            //Calculate the slopes for the slope-intercept form of the equation of a line segment
            float k = dx / dy;
            float q = p1.x - k * p1.y;

            //Iterate through every point and draw it
            for (int y = p1.y; y <= p2.y; y++) {
                int x = Math.round(k * y + q);
                raster.setPixel(x, y, color);
            }
        }
    }
}
