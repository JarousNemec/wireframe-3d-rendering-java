package model;

import solid.*;
import transforms.Mat4;
import transforms.Mat4Transl;
import transforms.Point3D;
import utils.ColorUtil;

//content of the demo scene loaded by the Load Demo button
//only builds the solids and places them, keeping them (and the camera, axes, selection) is the job of SceneModel
public final class DemoScene {
    private static final int BOUNDING_CUBE_COLOR = ColorUtil.hexToInteger("#606060");  //cubes around the curves and surfaces

    //all the demo is one wall behind the world center, three rows above each other
    //the heights are chosen so the whole wall fits into the view from the start position of the camera
    private static final double WALL_Y = 2;
    private static final double TOP_ROW_Z = 1.5;       //solids of the 2nd and 3rd group
    private static final double MIDDLE_ROW_Z = 0;      //solids of the 1st and 2nd group
    private static final double BOTTOM_ROW_Z = -1.5;   //curves and surfaces

    private DemoScene() {
    }

    //clears the solids of the scene first, so loading the demo again doesn't stack a second copy on top of the first one
    //the camera and the axes stay as they are
    public static void load(SceneModel scene) {
        scene.removeAllSolids();
        addSolids(scene);
        addCurvesAndSurfaces(scene);
    }

    //two upper rows of the wall, every solid is about 1 unit big, so they have 1.2 unit of space between them
    private static void addSolids(SceneModel scene) {
        scene.addSolid(new Icosahedron(), new Mat4Transl(-2.4, WALL_Y, TOP_ROW_Z));
        scene.addSolid(new StarPrism(), new Mat4Transl(-1.2, WALL_Y, TOP_ROW_Z));
        scene.addSolid(new Torus(), new Mat4Transl(0, WALL_Y, TOP_ROW_Z));
        scene.addSolid(new Sphere(), new Mat4Transl(1.2, WALL_Y, TOP_ROW_Z));
        scene.addSolid(new TorusKnot(), new Mat4Transl(2.4, WALL_Y, TOP_ROW_Z));
        scene.addSolid(new Tetrahedron(), new Mat4Transl(-2.4, WALL_Y, MIDDLE_ROW_Z));
        scene.addSolid(new Cube(), new Mat4Transl(-1.2, WALL_Y, MIDDLE_ROW_Z));
        scene.addSolid(new Pyramid(), new Mat4Transl(0, WALL_Y, MIDDLE_ROW_Z));
        scene.addSolid(new Cone(), new Mat4Transl(1.2, WALL_Y, MIDDLE_ROW_Z));
        scene.addSolid(new Cylinder(), new Mat4Transl(2.4, WALL_Y, MIDDLE_ROW_Z));
        scene.addSolid(new Arrow());
    }

    //bottom row of the wall: every curve and surface inside its own cube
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
        addInCube(scene, new BezierCurve(cornerPoints), new Mat4Transl(-3.6, WALL_Y, BOTTOM_ROW_Z));
        addInCube(scene, new CoonsCurve(cornerPoints), new Mat4Transl(-2.4, WALL_Y, BOTTOM_ROW_Z));
        addInCube(scene, new FergusonCurve(fergusonPoints), new Mat4Transl(-1.2, WALL_Y, BOTTOM_ROW_Z));
        //parametric curves: conical spiral and the sine wave
        addInCube(scene, new ConicalSpiral(), new Mat4Transl(0, WALL_Y, BOTTOM_ROW_Z));
        addInCube(scene, new Curve(), new Mat4Transl(1.2, WALL_Y, BOTTOM_ROW_Z));
        //the same pair for the surfaces
        addInCube(scene, new BezierSurface(surfacePoints), new Mat4Transl(2.4, WALL_Y, BOTTOM_ROW_Z));
        addInCube(scene, new CoonsSurface(surfacePoints), new Mat4Transl(3.6, WALL_Y, BOTTOM_ROW_Z));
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
