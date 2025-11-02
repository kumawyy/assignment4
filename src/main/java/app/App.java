
package app;

import common.*;
import graph.scc.*;
import graph.topo.*;
import graph.dagsp.*;
import com.google.gson.*;
import java.io.*;
import java.util.*;

public class App {
    private static void usage() {
        System.out.println("Usage:");
        System.out.println("  scc [--algo tarjan|kosaraju] <file>");
        System.out.println("  topo <file>");
        System.out.println("  shortest [--source S] <file>");
        System.out.println("  longest <file>");
        System.out.println("  gen --preset small|medium|large --out <file>");
    }

    public static void main(String[] args) throws Exception {
        if (args.length==0) { usage(); return; }
        String cmd = args[0];
        switch (cmd) {
            case "scc": runScc(Arrays.copyOfRange(args,1,args.length)); break;
            case "topo": runTopo(Arrays.copyOfRange(args,1,args.length)); break;
            case "shortest": runShortest(Arrays.copyOfRange(args,1,args.length)); break;
            case "longest": runLongest(Arrays.copyOfRange(args,1,args.length)); break;
            case "gen": runGen(Arrays.copyOfRange(args,1,args.length)); break;
            default: usage();
        }
    }

    private static void runScc(String[] args) throws Exception {
        String algo = "tarjan";
        List<String> rest = new ArrayList<>();
        for (int i=0;i<args.length;i++) {
            if (args[i].equals("--algo")) { algo = args[++i]; }
            else rest.add(args[i]);
        }
        if (rest.size()!=1) { usage(); return; }
        File in = new File(rest.get(0));
        Graph g = Graph.fromJson(in);
        Metrics m = new Metrics();
        Stopwatch sw = new Stopwatch(); sw.start();
        int[] comp;
        if ("kosaraju".equalsIgnoreCase(algo)) comp = new KosarajuSCC(g, m).compute();
        else comp = new TarjanSCC(g, m).compute();
        long ms = sw.elapsedMillis();
        // print components
        Map<Integer, List<Integer>> groups = new HashMap<>();
        for (int i=0;i<g.n;i++) groups.computeIfAbsent(comp[i], k->new ArrayList<>()).add(i);
        List<List<Integer>> list = new ArrayList<>(groups.values());
        list.sort(Comparator.comparingInt(a->a.get(0)));
        System.out.println("SCCs: " + list);
        System.out.println("Sizes: " + list.stream().map(List::size).toList());
        System.out.printf("Metrics: dfsVisits=%d dfsEdges=%d timeMs=%d%n", m.dfsVisits, m.dfsEdges, ms);
        // build condensation
        Graph dag = CondensationGraph.build(g, comp);
        File out = new File(in.getPath()+".condensed.json");
        dag.saveJson(out);
        System.out.println("Condensation graph saved to: " + out.getPath());
    }

    private static void runTopo(String[] args) throws Exception {
        if (args.length!=1) { usage(); return; }
        Graph g = Graph.fromJson(new File(args[0]));
        var order = TopoSort.kahn(g);
        System.out.println("Topo order: " + order);
    }

    private static void runShortest(String[] args) throws Exception {
        Integer source = null;
        List<String> rest = new ArrayList<>();
        for (int i=0;i<args.length;i++) {
            if (args[i].equals("--source")) source = Integer.parseInt(args[++i]);
            else rest.add(args[i]);
        }
        if (rest.size()!=1) { usage(); return; }
        Graph g = Graph.fromJson(new File(rest.get(0)));
        if (source==null) source = g.source;
        if (source==null) throw new IllegalArgumentException("source is required (flag or in JSON).");
        Metrics m = new Metrics();
        Stopwatch sw = new Stopwatch(); sw.start();
        var res = new ShortestPathsDag(g, m).run(source);
        long ms = sw.elapsedMillis();
        System.out.println("Source: " + source);
        for (int v=0; v<g.n; v++) {
            System.out.printf("dist[%d]=%s path=%s%n", v,
                Double.isInfinite(res.dist[v]) ? "INF" : String.format("%.2f", res.dist[v]),
                res.pathTo(v));
        }
        System.out.printf("Metrics: relaxations=%d timeMs=%d%n", m.relaxations, ms);
    }

    private static void runLongest(String[] args) throws Exception {
        if (args.length!=1) { usage(); return; }
        Graph g = Graph.fromJson(new File(args[0]));
        var res = new LongestPathDag(g).run();
        System.out.printf("Best sink=%d length=%.2f path=%s%n", res.sink, res.best[res.sink], res.path());
    }

    private static void runGen(String[] args) throws Exception {
        String preset = null; String out = null;
        for (int i=0;i<args.length;i++) {
            if (args[i].equals("--preset")) preset = args[++i];
            else if (args[i].equals("--out")) out = args[++i];
        }
        if (preset==null || out==null) { usage(); return; }
        graphgen.Generator.generate(preset, new File(out));
        System.out.println("Generated: " + out);
    }
}
