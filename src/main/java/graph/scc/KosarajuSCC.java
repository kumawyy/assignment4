
package graph.scc;

import common.Graph;
import common.Metrics;
import common.Edge;
import java.util.*;

public class KosarajuSCC {
    private final Graph g;
    private final Metrics m;

    public KosarajuSCC(Graph g, Metrics m) { this.g = g; this.m = m; }

    public int[] compute() {
        int n = g.n;
        boolean[] vis = new boolean[n];
        Deque<Integer> order = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (!vis[i]) dfs1(i, vis, order);
        // build reverse
        List<List<Integer>> radj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) radj.add(new ArrayList<>());
        for (var e : g.edges) radj.get(e.v).add(e.u);
        int[] comp = new int[n]; Arrays.fill(comp, -1);
        int cid = 0;
        while (!order.isEmpty()) {
            int v = order.pop();
            if (comp[v] != -1) continue;
            Deque<Integer> st = new ArrayDeque<>();
            st.push(v); comp[v] = cid;
            while (!st.isEmpty()) {
                int u = st.pop();
                for (int w : radj.get(u)) {
                    m.dfsEdges++;
                    if (comp[w] == -1) { comp[w] = cid; st.push(w); }
                }
            }
            cid++;
        }
        return comp;
    }

    private void dfs1(int u, boolean[] vis, Deque<Integer> order) {
        m.dfsVisits++;
        vis[u] = true;
        for (var e : g.adj.get(u)) {
            m.dfsEdges++;
            if (!vis[e.v]) dfs1(e.v, vis, order);
        }
        order.push(u);
    }
}
