package tests;

import common.Graph;
import common.Metrics;
import graph.scc.TarjanSCC;
import graph.scc.KosarajuSCC;
import graph.scc.CondensationGraph;
import org.junit.jupiter.api.Test;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;

public class SccTest {

    private static boolean samePartition(int[] x, int[] y) {
        int n = x.length;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if ((x[i] == x[j]) != (y[i] == y[j])) return false;
            }
        }
        return true;
    }

    @Test
    public void simpleCycle() throws Exception {
        File f = TestUtils.writeTempGraph(new int[][]{
                {0,1,1},{1,2,1},{2,0,1},{2,3,1}
        }, 4);
        Graph g = Graph.fromJson(f);
        Metrics m = new Metrics();
        int[] a = new TarjanSCC(g, m).compute();
        int[] b = new KosarajuSCC(g, m).compute();

        // Expect nodes 0,1,2 in one SCC and 3 separate
        assertEquals(a[0], a[1]);
        assertEquals(a[1], a[2]);
        assertNotEquals(a[2], a[3]);

        // Check partition equality, not raw component IDs
        assertTrue(samePartition(a, b), "Tarjan and Kosaraju should produce same partition");

        Graph dag = CondensationGraph.build(g, a);
        assertTrue(dag.n <= g.n);
    }
}
