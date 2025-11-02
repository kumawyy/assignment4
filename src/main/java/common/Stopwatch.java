
package common;

public class Stopwatch {
    private long start;
    public void start() { start = System.nanoTime(); }
    public long elapsedMillis() { return (System.nanoTime() - start) / 1_000_000; }
}
