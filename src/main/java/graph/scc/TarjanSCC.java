
package graph.scc;

import common.Graph;
import common.Metrics;
import java.util.*;

public class TarjanSCC {
    private final Graph g;
    private final Metrics m;
    private int time = 0, compCnt = 0;
    private int[] disc, low, compId;
    private Deque<Integer> st = new ArrayDeque<>();
    private boolean[] inSt;

    public TarjanSCC(Graph g, Metrics m) { this.g = g; this.m = m; }

    public int[] compute() {
        int n = g.n;
        disc = new int[n]; Arrays.fill(disc, -1);
        low = new int[n];
        compId = new int[n];
        inSt = new boolean[n];
        for (int i = 0; i < n; i++) if (disc[i] == -1) dfs(i);
        return compId;
    }

    private void dfs(int u) {
        m.dfsVisits++;
        disc[u] = low[u] = time++;
        st.push(u); inSt[u] = true;
        for (var e : g.adj.get(u)) {
            m.dfsEdges++;
            int v = e.v;
            if (disc[v] == -1) {
                dfs(v);
                low[u] = Math.min(low[u], low[v]);
            } else if (inSt[v]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }
        if (low[u] == disc[u]) {
            while (true) {
                int v = st.pop(); inSt[v] = false;
                compId[v] = compCnt;
                if (v == u) break;
            }
            compCnt++;
        }
    }
}
