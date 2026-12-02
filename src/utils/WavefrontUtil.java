package utils;

import solid.GenericSolid;
import transforms.Point3D;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WavefrontUtil {
    private record WavefrontEdge(int i1, int i2) {
    }

    public static GenericSolid loadSolid(String filename) throws IOException {
        List<Point3D> vertices = new ArrayList<>();
        Set<WavefrontEdge> edges = new HashSet<>();
        List<Integer> indices = new ArrayList<>();

        //ISO_8859_1 so that comments in other encodings don't break the import
        for (String line : Files.readAllLines(Paths.get(filename), StandardCharsets.ISO_8859_1)) {
            //split the line per items
            String[] split = line.trim().split("\\s+");

            //v means vertex so at the line are recorded data about one vertex
            if (split[0].equals("v") && split.length >= 4) {
                double x = Double.parseDouble(split[1]);
                double y = Double.parseDouble(split[2]);
                double z = Double.parseDouble(split[3]);
                vertices.add(new Point3D(x, y, z, 1));
            }
            //f means faces so at the line are recorded data about one face
            else if (split[0].equals("f") && split.length >= 4) {

                //Face in Wavefront is valid even if it has more than 3 vertexes, so we need to handle that case by read all possible connections recorded in one line
                int n = split.length - 1;
                int[] face = new int[n];
                for (int i = 0; i < n; i++)
                    face[i] = parseVertexIndex(split[i + 1], vertices.size());

                //edges go around the face: 0-1, 1-2, ..., last-0
                for (int i = 0; i < n; i++) {
                    WavefrontEdge edge = getOrientedEdge(face[i], face[(i + 1) % n]);
                    if (edges.add(edge)) {
                        indices.add(edge.i1());
                        indices.add(edge.i2());
                    }
                }
            }
        }

        GenericSolid solid = new GenericSolid();
        solid.setVertices(vertices);
        solid.setIndices(indices);
        return solid;
    }

    //v normal index counts from 0, negative index counts back from the last vertex, index equal 0 is an error in file format
    private static int parseVertexIndex(String token, int vertexCount) {
        int index = Integer.parseInt(token.split("/")[0]);
        int result = index > 0 ? index - 1 : vertexCount + index;
        if (result < 0 || result >= vertexCount)
            throw new IllegalArgumentException("Invalid vertex index: " + index);
        return result;
    }

    private static WavefrontEdge getOrientedEdge(int i1, int i2) {
        return i1 < i2 ? new WavefrontEdge(i1, i2) : new WavefrontEdge(i2, i1);
    }
}
