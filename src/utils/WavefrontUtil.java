package utils;

import solid.GenericSolid;
import transforms.Point3D;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;


public class WavefrontUtil {
    private record WavefrontEdge(int i1, int i2) {
    }

    public static GenericSolid loadSolid(String filename) throws IOException {
        Path path = Paths.get(filename);
        if (!Files.exists(path))
            return null;

        ArrayList<Point3D> vertices = new ArrayList<>();
        HashSet<WavefrontEdge> lineRegister = new HashSet<>();
        ArrayList<Integer> indices = new ArrayList<>();

        List<String> lines = Files.readAllLines(path);
        for (String line : lines) {
            String[] split = line.split(" ");
            switch (split[0]) {
                case "v" -> {
                    double x = Double.parseDouble(split[1]);
                    double y = Double.parseDouble(split[2]);
                    double z = Double.parseDouble(split[3]);
                    if (split.length > 4) {
                        double w = Double.parseDouble(split[4]);
                        vertices.add(new Point3D(x, y, z, w));
                    } else {
                        vertices.add(new Point3D(x, y, z, 1));
                    }

                }
                case "f" -> {
                    int indexA = Integer.parseInt(split[1].split("/")[0]) - 1; //remove 1 because in Wavefront indices start from 1 not from 0
                    int indexB = Integer.parseInt(split[2].split("/")[0]) - 1; //remove 1 because in Wavefront indices start from 1 not from 0
                    int indexC = Integer.parseInt(split[3].split("/")[0]) - 1; //remove 1 because in Wavefront indices start from 1 not from 0

                    WavefrontEdge edgeA = getOrientedEdge(indexB, indexC);
                    WavefrontEdge edgeB = getOrientedEdge(indexA, indexC);
                    WavefrontEdge edgeC = getOrientedEdge(indexA, indexB);

                    if (lineRegister.add(edgeA)) {
                        indices.add(edgeA.i1);
                        indices.add(edgeA.i2);
                    }
                    if (lineRegister.add(edgeB)) {
                        indices.add(edgeB.i1);
                        indices.add(edgeB.i2);
                    }
                    if (lineRegister.add(edgeC)) {
                        indices.add(edgeC.i1);
                        indices.add(edgeC.i2);
                    }
                }
                default -> {
                }
            }
        }

        GenericSolid solid = new GenericSolid();
        solid.setVertices(vertices);
        solid.setIndices(indices);
        return solid;
    }

    private static WavefrontEdge getOrientedEdge(int i1, int i2) {
        if (i1 < i2)
            return new WavefrontEdge(i1, i2);
        return new WavefrontEdge(i2, i1);
    }
}
