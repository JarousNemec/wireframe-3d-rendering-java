package utils;

import solid.GenericSolid;
import transforms.Point3D;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

//loads only what a wireframe needs: vertex positions (v) and edges of the faces (f), everything else is skipped
public class WavefrontUtil {
    private record WavefrontEdge(int i1, int i2) {
    }

    public static GenericSolid loadSolid(String filename) throws IOException {
        Path path = Paths.get(filename);
        if (!Files.exists(path))
            throw new NoSuchFileException(filename, null, "file does not exist");

        List<Point3D> vertices = new ArrayList<>();
        HashSet<WavefrontEdge> lineRegister = new HashSet<>();
        List<Integer> indices = new ArrayList<>();

        //ISO_8859_1 never fails on a byte, UTF-8 would throw on comments written in another encoding
        //numbers and keywords are plain ASCII, so they are read the same either way
        List<String> lines = Files.readAllLines(path, StandardCharsets.ISO_8859_1);
        for (int lineIndex = 0; lineIndex < lines.size(); lineIndex++) {
            int lineNumber = lineIndex + 1;
            //trim + any whitespace, some exporters write more spaces or tabs between the values
            String line = lines.get(lineIndex).trim();
            if (line.isEmpty())
                continue;
            String[] split = line.split("\\s+");

            try {
                switch (split[0]) {
                    case "v" -> {
                        if (split.length < 4)
                            throw error(lineNumber, "vertex needs 3 coordinates");
                        double x = Double.parseDouble(split[1]);
                        double y = Double.parseDouble(split[2]);
                        double z = Double.parseDouble(split[3]);
                        //the optional 4th value in OBJ is a weight for rational curves, not a homogeneous w, so it is ignored
                        vertices.add(new Point3D(x, y, z, 1));
                    }
                    case "f" -> {
                        if (split.length < 4)
                            throw error(lineNumber, "face needs at least 3 vertices");

                        //a face can have any number of vertices (triangle, quad, n-gon), edges go around it: 0-1, 1-2, ..., (n-1)-0
                        int n = split.length - 1;
                        int[] faceIndices = new int[n];
                        for (int i = 0; i < n; i++)
                            faceIndices[i] = parseVertexIndex(split[i + 1], vertices.size(), lineNumber);

                        for (int i = 0; i < n; i++) {
                            WavefrontEdge edge = getOrientedEdge(faceIndices[i], faceIndices[(i + 1) % n]);
                            //add returns false when the edge is already there (shared with a neighbouring face)
                            if (lineRegister.add(edge)) {
                                indices.add(edge.i1());
                                indices.add(edge.i2());
                            }
                        }
                    }
                    default -> {
                        //comments (#), texture coords (vt), normals (vn), groups, materials ... are not needed for a wireframe
                    }
                }
            } catch (NumberFormatException e) {
                throw error(lineNumber, "invalid number (" + e.getMessage() + ")");
            }
        }

        GenericSolid solid = new GenericSolid();
        solid.setVertices(vertices);
        solid.setIndices(indices);
        return solid;
    }

    //face vertex is "v", "v/vt", "v//vn" or "v/vt/vn", only the position index v is needed
    private static int parseVertexIndex(String token, int vertexCount, int lineNumber) throws IOException {
        int index = Integer.parseInt(token.split("/")[0]);

        //positive index counts from 1 from the start of the file, negative counts back from the last vertex read so far (-1 = last)
        int result;
        if (index > 0)
            result = index - 1;
        else if (index < 0)
            result = vertexCount + index;
        else
            throw error(lineNumber, "vertex index 0 is not valid, indices start from 1");

        //a face can only point to vertices defined above it, otherwise the renderer would crash later on every frame
        if (result < 0 || result >= vertexCount)
            throw error(lineNumber, "vertex index " + index + " is out of range (" + vertexCount + " vertices defined so far)");
        return result;
    }

    private static IOException error(int lineNumber, String message) {
        return new IOException("line " + lineNumber + ": " + message);
    }

    private static WavefrontEdge getOrientedEdge(int i1, int i2) {
        if (i1 < i2)
            return new WavefrontEdge(i1, i2);
        return new WavefrontEdge(i2, i1);
    }
}
