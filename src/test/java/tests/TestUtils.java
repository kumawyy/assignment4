
package tests;

import com.google.gson.*;
import java.io.*;
import java.util.*;

public class TestUtils {
    public static File writeTempGraph(int[][] triples, int n) throws Exception {
        File f = File.createTempFile("graph", ".json");
        JsonObject root = new JsonObject();
        root.addProperty("directed", true);
        root.addProperty("n", n);
        root.addProperty("weight_model", "edge");
        JsonArray arr = new JsonArray();
        for (int[] t : triples) {
            JsonArray e = new JsonArray();
            e.add(t[0]); e.add(t[1]); e.add(t[2]);
            arr.add(e);
        }
        root.add("edges", arr);
        try (Writer w = new BufferedWriter(new FileWriter(f))) {
            w.write(new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(root));
        }
        return f;
    }
}
