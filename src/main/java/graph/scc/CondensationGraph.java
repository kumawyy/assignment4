
package graph.scc;

import common.Graph;
import common.Edge;
import com.google.gson.*;
import java.io.*;
import java.util.*;

public class CondensationGraph {
    public static Graph build(Graph g, int[] comp) {
        int n = g.n;
        int compCount = 0;
        for (int x : comp) compCount = Math.max(compCount, x+1);
        Set<Long> seen = new HashSet<>();
        List<Edge> edges = new ArrayList<>();
        for (Edge e : g.edges) {
            int a = comp[e.u], b = comp[e.v];
            if (a != b) {
                long key = ((long)a<<32) | (b & 0xffffffffL);
                if (seen.add(key)) edges.add(new Edge(a, b, e.w));
            }
        }
        return new Graph(true, compCount, g.weight_model, g.source == null ? null : comp[g.source], edges);
    }

    public static void save(Graph dag, File out) throws IOException {
        dag.saveJson(out);
    }
}
