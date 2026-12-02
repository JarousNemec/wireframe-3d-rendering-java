package rasterize;

import raster.Raster;
import transforms.Point2i;

public class LineRasterizerXiaolinWu extends LineRasterizer {
    public LineRasterizerXiaolinWu(Raster raster) {
        super(raster);
    }
    public LineRasterizerXiaolinWu(Raster raster, int defaultColor) {
        super(raster, defaultColor);
    }

    @Override
    public void rasterize(int x1, int y1, int x2, int y2) {
        Point2i p1 = new Point2i(x1, y1);
        Point2i p2 = new Point2i(x2, y2);

        //if the line is steeper in angle over 45 degrees we need to swap axes
        boolean steep = Math.abs(p2.y - p1.y) > Math.abs(p2.x - p1.x);
        if (steep) {
            p1.swapAxes();
            p2.swapAxes();
        }

        //if p1 is farther from x = 0 than swap points so p1 is always closer to x=0
        if (p1.x > p2.x) {
            Point2i.swap(p1, p2);
        }

        //diffs in coordinates
        float dx = p2.x - p1.x;
        float dy = p2.y - p1.y;

        //length of the step on Y to one step on X
        float gradient = (dx == 0.0) ? 0 : dy / dx;

        //set y beginning
        float y = p1.y;

        //if the line is too steep, than we will setting the pixels with swapped coords
        if (steep) {
            //stepping over every x from P1 to P2
            for (int x = p1.x; x <= p2.x; x++) {
                //get the lower y coord from the two (y and y+1), using floor because we need to round down in negative number so we will have the "higher number" in negative part too -> important because we always do one point on y and the other on y+1
                int yi = (int) Math.floor(y);

                //calculate the fractional part that will work as base for the intensity calculation
                float f = y - yi;

                //swapped x with y coords because of the line steepness so we need to switch axes
                setPixel(yi,     x, 1 - f);
                setPixel(yi + 1, x, f);

                //move on y by calculated step
                y += gradient;
            }
        } else {
            //stepping over every x from P1 to P2
            for (int x = p1.x; x <= p2.x; x++) {
                //get the lower y coord from the two (y and y+1), using floor because we need to round down in negative number so we will have the "higher number" in negative part too -> important because we always do one point on y and the other on y+1
                int yi = (int) Math.floor(y);

                //calculate the fractional part that will work as base for the intensity calculation
                float f = y - yi;

                //axes are normal
                setPixel(x, yi,     1 - f);
                setPixel(x, yi + 1, f);

                //move on y by calculated step
                y += gradient;
            }
        }
    }

    private int blend(int bg, int fg, float I) {
        int r = Math.round(((bg >> 16) & 0xFF) * (1 - I) + ((fg >> 16) & 0xFF) * (I));
        int g = Math.round(((bg >> 8) & 0xFF) * (1 - I) + ((fg >> 8) & 0xFF) * (I));
        int b = Math.round((bg & 0xFF) * (1 - I) + ((fg) & 0xFF) * (I));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private void setPixel(int x, int y, float I) {
        if (!isPointInRaster(x, y))
            return;
        int bg = raster.getPixel(x, y);
        int blended = blend(bg, color, I);
        raster.setPixel(x, y, blended);
    }
}
