
package graph.dagsp;

import common.Graph;
import common.Edge;
import common.Metrics;
import graph.topo.TopoSort;
import java.util.*;

public class ShortestPathsDag {
    private final Graph g;
    private final Metrics m;

    public ShortestPathsDag(Graph g, Metrics m) { this.g = g; this.m = m; }

    public Result run(int s) {
        List<Integer> order = TopoSort.kahn(g);
        double[] dist = new double[g.n];
        int[] prev = new int[g.n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(prev, -1);
        dist[s] = 0.0;
        for (int u : order) {
            if (Double.isInfinite(dist[u])) continue;
            for (Edge e : g.adj.get(u)) {
                m.relaxations++;
                double nd = dist[u] + e.w;
                if (nd < dist[e.v]) {
                    dist[e.v] = nd;
                    prev[e.v] = u;
                }
            }
        }
        return new Result(dist, prev, s);
    }

    public static class Result {
        public final double[] dist; public final int[] prev; public final int s;
        public Result(double[] d, int[] p, int s) { this.dist=d; this.prev=p; this.s=s; }
        public List<Integer> pathTo(int t) {
            if (Double.isInfinite(dist[t])) return Collections.emptyList();
            List<Integer> path = new ArrayList<>();
            for (int v=t; v!=-1; v=prev[v]) path.add(v);
            Collections.reverse(path);
            return path;
        }
    }
}
