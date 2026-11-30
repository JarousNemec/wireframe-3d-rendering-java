package solid;

import transforms.Point3D;

//star prism: like cylinder, points alternate tip / inner corner
//source: https://en.wikipedia.org/wiki/Prism_(geometry)
//example: https://www.songho.ca/opengl/gl_cylinder.html (same construction as cylinder, star instead of circle)
//circle: x = r * cos(t), y = r * sin(t) -> https://en.wikipedia.org/wiki/Circle
public class StarPrism extends TransformableSolid {
    public static final int DEFAULT_TIP_COUNT = 5;
    public static final double DEFAULT_OUTER_RADIUS = 0.5;
    public static final double DEFAULT_INNER_RADIUS = 0.2;
    private final int tips;             //how many tips the star has
    private final double outerRadius;   //tip
    private final double innerRadius;   //inner corner

    public StarPrism() {
        this.tips = DEFAULT_TIP_COUNT;
        this.outerRadius = DEFAULT_OUTER_RADIUS;
        this.innerRadius = DEFAULT_INNER_RADIUS;
        calculatePoints();
    }

    public StarPrism(int tips, double outerRadius, double innerRadius) {
        this.tips = tips;
        this.outerRadius = outerRadius;
        this.innerRadius = innerRadius;
        calculatePoints();
    }

    private void calculatePoints() {
        int count = 2 * tips;           //tips + inner corners
        double angleStep = 2 * Math.PI / count;     //360° / n

        //Points of the bottom star, the distance from the center switches between far and near.
        //v0 .. v(n - 1)
        //x = r * cos(a), y = r * sin(a)
        for (int i = 0; i < count; i++) {
            double angle = i * angleStep;
            double radius = innerRadius;
            if (i % 2 == 0)
                radius = outerRadius;   //even = tip
            vb.add(new Point3D(radius * Math.cos(angle), radius * Math.sin(angle), -0.5));
        }

        //The top star is the same, only moved up.
        //v(n) .. v(2n - 1)
        for (int i = 0; i < count; i++) {
            double angle = i * angleStep;
            double radius = innerRadius;
            if (i % 2 == 0)
                radius = outerRadius;
            vb.add(new Point3D(radius * Math.cos(angle), radius * Math.sin(angle), 0.5));
        }

        //Every point is joined with its neighbour on the star and with the point right above it.
        for (int i = 0; i < count; i++) {
            int next = i + 1;
            if (next == count)
                next = 0;               //last -> first

            int bottom = i;
            int bottomNext = next;
            int top = i + count;        //top = bottom + n
            int topNext = next + count;

            addIndices(bottom, bottomNext); //bottom star
            addIndices(top, topNext);       //top star
            addIndices(bottom, top);        //vertical
        }
    }
}
