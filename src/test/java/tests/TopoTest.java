
package tests;

import common.Graph;
import graph.topo.TopoSort;
import org.junit.jupiter.api.Test;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;

public class TopoTest {
    @Test
    public void dagOrder() throws Exception {
        File f = TestUtils.writeTempGraph(new int[][]{{0,1,1},{1,2,1},{0,2,1}}, 3);
        Graph g = Graph.fromJson(f);
        var order = TopoSort.kahn(g);
        assertEquals(3, order.size());
        assertEquals(0, order.get(0));
    }
}
