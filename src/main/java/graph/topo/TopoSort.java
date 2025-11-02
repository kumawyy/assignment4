
package graph.topo;

import common.Graph;
import common.Edge;
import java.util.*;

public class TopoSort {
    public static List<Integer> kahn(Graph g) {
        int n = g.n;
        int[] indeg = new int[n];
        for (Edge e : g.edges) indeg[e.v]++;
        Deque<Integer> q = new ArrayDeque<>();
        for (int i=0;i<n;i++) if (indeg[i]==0) q.add(i);
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.poll();
            order.add(u);
            for (Edge e : g.adj.get(u)) {
                indeg[e.v]--;
                if (indeg[e.v]==0) q.add(e.v);
            }
        }
        if (order.size()!=n) throw new IllegalStateException("Graph is not a DAG (cycle detected)");
        return order;
    }
}
