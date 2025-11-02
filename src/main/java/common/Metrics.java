
package common;

public class Metrics {
    public long dfsVisits = 0;
    public long dfsEdges = 0;
    public long relaxations = 0;
    public void reset() { dfsVisits = dfsEdges = relaxations = 0; }
}
