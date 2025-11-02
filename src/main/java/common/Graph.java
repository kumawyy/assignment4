
package common;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.util.*;

/** Directed weighted graph with edge weight model. */
public class Graph {
    public final boolean directed;
    public final int n;
    public final String weight_model;
    public final Integer source; // optional
    public final List<Edge> edges;
    public final List<List<Edge>> adj;

    public Graph(boolean directed, int n, String weight_model, Integer source, List<Edge> edges) {
        this.directed = directed;
        this.n = n;
        this.weight_model = weight_model;
        this.source = source;
        this.edges = edges;
        this.adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (Edge e : edges) {
            adj.get(e.u).add(e);
            if (!directed) adj.get(e.v).add(new Edge(e.v, e.u, e.w));
        }
    }

    public static Graph fromJson(File f) throws IOException {
        try (Reader r = new BufferedReader(new FileReader(f))) {
            JsonObject root = JsonParser.parseReader(r).getAsJsonObject();
            boolean directed = root.get("directed").getAsBoolean();
            int n = root.get("n").getAsInt();
            String model = root.get("weight_model").getAsString();
            Integer source = null;
            if (root.has("source") && !root.get("source").isJsonNull()) {
                source = root.get("source").getAsInt();
            }
            List<Edge> edges = new ArrayList<>();
            JsonArray arr = root.getAsJsonArray("edges");
            for (JsonElement el : arr) {
                JsonArray t = el.getAsJsonArray();
                int u = t.get(0).getAsInt();
                int v = t.get(1).getAsInt();
                double w = t.get(2).getAsDouble();
                edges.add(new Edge(u, v, w));
            }
            if (!"edge".equalsIgnoreCase(model))
                throw new IllegalArgumentException("Only edge weight_model is supported in this implementation.");
            return new Graph(directed, n, model, source, edges);
        }
    }

    public JsonObject toJson() {
        JsonObject root = new JsonObject();
        root.addProperty("directed", directed);
        root.addProperty("n", n);
        root.addProperty("weight_model", weight_model);
        if (source != null) root.addProperty("source", source);
        JsonArray arr = new JsonArray();
        for (Edge e : edges) {
            JsonArray t = new JsonArray();
            t.add(e.u); t.add(e.v); t.add(e.w);
            arr.add(t);
        }
        root.add("edges", arr);
        return root;
    }

    public void saveJson(File f) throws IOException {
        try (Writer w = new BufferedWriter(new FileWriter(f))) {
            w.write(new GsonBuilder().setPrettyPrinting().create().toJson(toJson()));
        }
    }
}
