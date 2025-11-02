
package graph.dagsp;

import common.Graph;
import common.Edge;
import graph.topo.TopoSort;
import java.util.*;

public class LongestPathDag {
    private final Graph g;
    public LongestPathDag(Graph g) { this.g = g; }

    public Result run() {
        List<Integer> order = TopoSort.kahn(g);
        double[] best = new double[g.n];
        int[] prev = new int[g.n];
        Arrays.fill(best, Double.NEGATIVE_INFINITY);
        Arrays.fill(prev, -1);
        // nodes with indeg==0 start at 0
        int[] indeg = new int[g.n];
        for (Edge e : g.edges) indeg[e.v]++;
        for (int i=0;i<g.n;i++) if (indeg[i]==0) best[i]=0.0;
        for (int u : order) {
            if (Double.isInfinite(-best[u])) continue;
            for (Edge e : g.adj.get(u)) {
                double nd = best[u] + e.w;
                if (nd > best[e.v]) { best[e.v]=nd; prev[e.v]=u; }
            }
        }
        // find sink with best score
        int sink = 0;
        for (int i=1;i<g.n;i++) if (best[i]>best[sink]) sink=i;
        return new Result(best, prev, sink);
    }

    public static class Result {
        public final double[] best; public final int[] prev; public final int sink;
        public Result(double[] b, int[] p, int sink){ this.best=b; this.prev=p; this.sink=sink; }
        public List<Integer> path() {
            if (Double.isInfinite(-best[sink])) return Collections.emptyList();
            List<Integer> path = new ArrayList<>();
            for (int v=sink; v!=-1; v=prev[v]) path.add(v);
            Collections.reverse(path);
            return path;
        }
    }
}
