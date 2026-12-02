package utils;

import renderer.ScreenEdge;
import renderer.WireRenderer;
import solid.Solid;

import java.util.List;

public class SelectionUtil {
    private SelectionUtil() {
    }

    //returns the solid with the edge closest to the point (x, y) on screen, null when no edge is closer than the tolerance
    //edges come from the same pipeline as the rendering, so only what is visible can be selected
    public static <T extends Solid> T findSolidAt(List<T> solids, WireRenderer renderer, int x, int y, int tolerance) {
        double bestDistanceSq = tolerance * tolerance;
        T best = null;
        for (T solid : solids) {
            for (ScreenEdge edge : renderer.projectEdges(solid)) {
                double distanceSq = GeometryUtil.distanceSquaredToSegment(x, y, edge.x1(), edge.y1(), edge.x2(), edge.y2());
                if (distanceSq <= bestDistanceSq) {
                    bestDistanceSq = distanceSq;
                    best = solid;
                }
            }
        }
        return best;
    }
}
