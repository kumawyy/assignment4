
package tests;

import common.Graph;
import common.Metrics;
import graph.dagsp.ShortestPathsDag;
import graph.dagsp.LongestPathDag;
import org.junit.jupiter.api.Test;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;

public class DagSpTest {
    @Test
    public void shortestAndLongest() throws Exception {
        // 0->1 (2), 0->2 (5), 1->2 (1)
        File f = TestUtils.writeTempGraph(new int[][]{{0,1,2},{0,2,5},{1,2,1}}, 3);
        Graph g = Graph.fromJson(f);
        var res = new ShortestPathsDag(g, new Metrics()).run(0);
        assertEquals(0.0, res.dist[0], 1e-9);
        assertEquals(3.0, res.dist[2], 1e-9); // 0->1->2
        var lres = new LongestPathDag(g).run();
        assertTrue(lres.best[lres.sink] >= 3.0);
    }
}
