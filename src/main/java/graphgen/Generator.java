
package graphgen;

import com.google.gson.*;
import java.io.*;
import java.util.*;

public class Generator {
    static class Edge { int u,v; double w; Edge(int u,int v,double w){this.u=u;this.v=v;this.w=w;} }
    public static void generate(String preset, File out) throws IOException {
        Random rnd = new Random(42 + preset.hashCode());
        int nMin, nMax, baseEdges;
        switch (preset) {
            case "small": nMin=6; nMax=10; baseEdges=14; break;
            case "medium": nMin=12; nMax=18; baseEdges=40; break;
            case "large": nMin=24; nMax=40; baseEdges=140; break;
            default: throw new IllegalArgumentException("Unknown preset: " + preset);
        }
        int n = nMin + rnd.nextInt(nMax - nMin + 1);
        // Start with a DAG backbone (random topo)
        List<Integer> order = new ArrayList<>();
        for (int i=0;i<n;i++) order.add(i);
        Collections.shuffle(order, rnd);
        boolean[][] has = new boolean[n][n];
        List<Edge> edges = new ArrayList<>();
        for (int i=0;i<n-1;i++) {
            int u = order.get(i), v = order.get(i+1);
            addEdge(u,v,1+rnd.nextInt(9), has, edges);
        }
        // Add random forward edges
        int targetEdges = baseEdges;
        while (edges.size()<targetEdges) {
            int i = rnd.nextInt(n-1), j = i+1+rnd.nextInt(n-1-i);
            int u = order.get(i), v = order.get(j);
            addEdge(u,v,1+rnd.nextInt(9), has, edges);
        }
        // Optionally add a few small cycles (1-3) to allow SCC compression tasks
        int cycles = rnd.nextInt(3);
        for (int c=0;c<cycles;c++) {
            int a = rnd.nextInt(n-2);
            int b = a+1+rnd.nextInt(Math.min(3, n-a-1));
            int u = order.get(a), v = order.get(b);
            addEdge(v,u,1+rnd.nextInt(9), has, edges);
        }
        writeJson(out, n, edges);
    }

    private static void addEdge(int u,int v,double w, boolean[][] has, List<Edge> edges){
        if (u==v || has[u][v]) return;
        has[u][v]=true; edges.add(new Edge(u,v,w));
    }
    private static void writeJson(File out, int n, List<Edge> edges) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("directed", true);
        root.addProperty("n", n);
        root.addProperty("weight_model", "edge");
        root.addProperty("source", 0);
        JsonArray arr = new JsonArray();
        for (Edge e : edges) {
            JsonArray t = new JsonArray();
            t.add(e.u); t.add(e.v); t.add(e.w);
            arr.add(t);
        }
        root.add("edges", arr);
        try (Writer w = new BufferedWriter(new FileWriter(out))) {
            w.write(new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(root));
        }
    }
}
