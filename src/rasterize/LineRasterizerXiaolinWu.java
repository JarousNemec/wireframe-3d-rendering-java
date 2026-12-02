package rasterize;

import raster.Raster;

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

        boolean steep = Math.abs(p2.y - p1.y) > Math.abs(p2.x - p1.x);

        if (steep) {
            p1.swapAxes();
            p2.swapAxes();
        }
        if (p1.x > p2.x) {
            Point2i.swap(p1, p2);
        }

        float dx = p2.x - p1.x;
        float dy = p2.y - p1.y;

        float gradient = (dx == 0.0) ? 0 : dy / dx;
        float y = p1.y;

        if (steep) {
            for (int x = p1.x; x <= p2.x; x++) {
                int yi = (int) Math.floor(y);
                float f = y - yi;
                //swap x and y coords because of the line steepness
                setPixel(yi,     x, 1 - f);
                setPixel(yi + 1, x, f);

                y += gradient;
            }
        } else {
            for (int x = p1.x; x <= p2.x; x++) {
                int yi = (int) Math.floor(y);
                float f = y - yi;

                setPixel(x, yi,     1 - f);
                setPixel(x, yi + 1, f);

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
        raster.setPixel(x, y, blend(bg, color, I));
    }
}
