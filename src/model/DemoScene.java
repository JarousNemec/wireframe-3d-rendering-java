package model;

import solid.BezierCurve;
import solid.BezierSurface;
import solid.BicubicSurface;
import solid.CoonsCurve;
import solid.CoonsSurface;
import solid.Cone;
import solid.Cube;
import solid.Curve;
import solid.Cylinder;
import solid.FergusonCurve;
import solid.Icosahedron;
import solid.Pyramid;
import solid.Sphere;
import solid.StarPrism;
import solid.Tetrahedron;
import solid.Torus;
import solid.TorusKnot;
import solid.TransformableSolid;
import transforms.Mat4;
import transforms.Mat4Transl;
import transforms.Point3D;
import utils.ColorUtil;

//content of the demo scene loaded by the Load Demo button
//only builds the solids and places them, keeping them (and the camera, axes, selection) is the job of SceneModel
public final class DemoScene {
    private static final int BOUNDING_CUBE_COLOR = ColorUtil.hexToInteger("#606060");  //cubes around the curves and surfaces

    private DemoScene() {
    }

    //clears the solids of the scene first, so loading the demo again doesn't stack a second copy on top of the first one
    //the camera and the axes stay as they are
    public static void load(SceneModel scene) {
        scene.removeAllSolids();
        addSolids(scene);
        addCurvesAndSurfaces(scene);
    }

    //two rows behind the world center, every solid is about 1 unit big, so they have 1.2 unit of space between them
    //the back row is a bit higher, otherwise the front row would cover it
    private static void addSolids(SceneModel scene) {
        scene.addSolid(new Tetrahedron(), new Mat4Transl(-2.4, 2, 0.5));
        scene.addSolid(new Cube(), new Mat4Transl(-1.2, 2, 0.5));
        scene.addSolid(new Pyramid(), new Mat4Transl(0, 2, 0.5));
        scene.addSolid(new Cone(), new Mat4Transl(1.2, 2, 0.5));
        scene.addSolid(new Cylinder(), new Mat4Transl(2.4, 2, 0.5));
        scene.addSolid(new Icosahedron(), new Mat4Transl(-2.4, 3.5, 2));
        scene.addSolid(new StarPrism(), new Mat4Transl(-1.2, 3.5, 2));
        scene.addSolid(new Torus(), new Mat4Transl(0, 3.5, 2));
        scene.addSolid(new Sphere(), new Mat4Transl(1.2, 3.5, 2));
        scene.addSolid(new TorusKnot(), new Mat4Transl(2.4, 3.5, 2));
    }

    //third row in front of the solids: every curve and surface inside its own cube
    //the row is lifted a bit (y, z = 0.7), so the cubes next to the world center don't cross the axes
    //all of them are defined in the cube's coordinates [-0.5, 0.5]^3, the cube and its content get the same model matrix
    private static void addCurvesAndSurfaces(SceneModel scene) {
        //corners of the cube: start and end on the opposite corners (space diagonal), the inner points on other corners,
        //so the 4 points don't lie in one plane and the curve bends in space
        Point3D[] cornerPoints = {
                new Point3D(-0.5, -0.5, -0.5),
                new Point3D(0.5, -0.5, 0.5),
                new Point3D(0.5, 0.5, -0.5),
                new Point3D(0.5, 0.5, 0.5)
        };
        //Ferguson: the same start and end corners, the last two are tangent vectors (up at the start, along Y at the end)
        Point3D[] fergusonPoints = {
                new Point3D(-0.5, -0.5, -0.5),
                new Point3D(0.5, 0.5, 0.5),
                new Point3D(0, 0, 2),
                new Point3D(0, 2, 0)
        };
        Point3D[] surfacePoints = createSurfaceControlPoints();

        //Bezier and Coons from the same points next to each other: Bezier goes through the corners, Coons doesn't
        addInCube(scene, new BezierCurve(cornerPoints), new Mat4Transl(-3.0, 0.7, 0.7));
        addInCube(scene, new CoonsCurve(cornerPoints), new Mat4Transl(-1.8, 0.7, 0.7));
        addInCube(scene, new FergusonCurve(fergusonPoints), new Mat4Transl(-0.6, 0.7, 0.7));
        addInCube(scene, new Curve(), new Mat4Transl(0.6, 0.7, 0.7));
        //the same pair for the surfaces
        addInCube(scene, new BezierSurface(surfacePoints), new Mat4Transl(1.8, 0.7, 0.7));
        addInCube(scene, new CoonsSurface(surfacePoints), new Mat4Transl(3.0, 0.7, 0.7));
    }

    //adds a gray cube and the solid inside it, both placed by the same matrix
    private static void addInCube(SceneModel scene, TransformableSolid solid, Mat4 placement) {
        Cube cube = new Cube();
        cube.setColor(BOUNDING_CUBE_COLOR);
        scene.addSolid(cube, placement);
        scene.addSolid(solid, placement);
    }

    //control points of a bicubic surface in the cube's coordinates: 4 x 4 grid over the whole floor of the cube,
    //corners low, the 4 inner points high -> a hill with a wavy edge, every point stays inside the cube
    private static Point3D[] createSurfaceControlPoints() {
        double[][] heights = {
                {-0.4, -0.1, -0.3, -0.4},
                {-0.2, 0.4, 0.4, -0.3},
                {-0.3, 0.4, 0.4, -0.2},
                {-0.4, -0.3, -0.1, -0.4}
        };
        Point3D[] points = new Point3D[BicubicSurface.CONTROL_POINTS_COUNT];
        for (int i = 0; i < BicubicSurface.GRID_SIZE; i++)
            for (int j = 0; j < BicubicSurface.GRID_SIZE; j++)
                points[i * BicubicSurface.GRID_SIZE + j] = new Point3D(i / 3.0 - 0.5, j / 3.0 - 0.5, heights[i][j]);
        return points;
    }
}
