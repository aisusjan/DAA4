import java.io.*;
import java.util.*;

public class GraphAlgorithms {

    static class Edge {
        int u, v;
        long w;
        Edge(int u, int v, long w) { this.u = u; this.v = v; this.w = w; }
    }

    static class TarjanSCC {
        final int n;
        List<List<Edge>> adj;
        int index = 0;
        int[] indices, lowlink;
        boolean[] onstack;
        Deque<Integer> stack = new ArrayDeque<>();
        List<List<Integer>> comps = new ArrayList<>();

        TarjanSCC(List<List<Edge>> adj) {
            this.adj = adj;
            n = adj.size();
            indices = new int[n];
            Arrays.fill(indices, -1);
            lowlink = new int[n];
            onstack = new boolean[n];
            for (int v = 0; v < n; v++)
                if (indices[v] == -1)
                    dfs(v);
        }

        void dfs(int v) {
            indices[v] = index;
            lowlink[v] = index;
            index++;
            stack.push(v);
            onstack[v] = true;
            for (Edge e : adj.get(v)) {
                int w = e.v;
                if (indices[w] == -1) {
                    dfs(w);
                    lowlink[v] = Math.min(lowlink[v], lowlink[w]);
                } else if (onstack[w]) {
                    lowlink[v] = Math.min(lowlink[v], indices[w]);
                }
            }
            if (lowlink[v] == indices[v]) {
                List<Integer> comp = new ArrayList<>();
                while (true) {
                    int w = stack.pop();
                    onstack[w] = false;
                    comp.add(w);
                    if (w == v) break;
                }
                comps.add(comp);
            }
        }
    }

    static class Condensation {
        List<List<Edge>> adj;
        int[] nodeToComp;
        int compCount;

        Condensation(List<List<Edge>> orig, List<List<Integer>> comps) {
            compCount = comps.size();
            adj = new ArrayList<>();
            for (int i = 0; i < compCount; i++) adj.add(new ArrayList<>());
            nodeToComp = new int[orig.size()];
            for (int i = 0; i < comps.size(); i++)
                for (int v : comps.get(i))
                    nodeToComp[v] = i;

            List<Map<Integer, Long>> mp = new ArrayList<>();
            for (int i = 0; i < compCount; i++) mp.add(new HashMap<>());
            for (int u = 0; u < orig.size(); u++)
                for (Edge e : orig.get(u)) {
                    int cu = nodeToComp[u], cv = nodeToComp[e.v];
                    if (cu == cv) continue;
                    mp.get(cu).merge(cv, e.w, Math::min);
                }
            for (int u = 0; u < compCount; u++)
                for (Map.Entry<Integer, Long> en : mp.get(u).entrySet())
                    adj.get(u).add(new Edge(u, en.getKey(), en.getValue()));
        }
    }

    static List<Integer> topo(List<List<Edge>> adj) {
        int n = adj.size();
        int[] indeg = new int[n];
        for (int u = 0; u < n; u++)
            for (Edge e : adj.get(u))
                indeg[e.v]++;
        Deque<Integer> dq = new ArrayDeque<>();
        for (int i = 0; i < n; i++)
            if (indeg[i] == 0)
                dq.add(i);
        List<Integer> order = new ArrayList<>();
        while (!dq.isEmpty()) {
            int u = dq.poll();
            order.add(u);
            for (Edge e : adj.get(u)) {
                indeg[e.v]--;
                if (indeg[e.v] == 0)
                    dq.add(e.v);
            }
        }
        return order;
    }

    static long INF = Long.MAX_VALUE / 4;

    static class Result {
        long[] dist;
        int[] pred;
        Result(long[] d, int[] p) { dist = d; pred = p; }
    }

    static Result shortestDAG(List<List<Edge>> dag, int src) {
        int n = dag.size();
        long[] dist = new long[n];
        Arrays.fill(dist, INF);
        int[] pred = new int[n];
        Arrays.fill(pred, -1);
        dist[src] = 0;
        List<Integer> order = topo(dag);
        for (int u : order) {
            if (dist[u] == INF) continue;
            for (Edge e : dag.get(u))
                if (dist[e.v] > dist[u] + e.w) {
                    dist[e.v] = dist[u] + e.w;
                    pred[e.v] = u;
                }
        }
        return new Result(dist, pred);
    }

    static long[] longestDAG(List<List<Edge>> dag) {
        int n = dag.size();
        long[] val = new long[n];
        List<Integer> order = topo(dag);
        for (int u : order)
            for (Edge e : dag.get(u))
                if (val[e.v] < val[u] + e.w)
                    val[e.v] = val[u] + e.w;
        return val;
    }

    static void addEdge(List<List<Edge>> a, int u, int v, long w) {
        a.get(u).add(new Edge(u, v, w));
    }

    // ✅ MAIN METHOD HERE
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--csv-output")) {
            if (args.length < 3) {
                System.out.println("Usage: java GraphAlgorithms --csv-output <input_folder> <output_csv>");
                return;
            }
            File folder = new File(args[1]);
            PrintWriter csv = new PrintWriter(args[2]);
            csv.println("file,n,m,comp_count,tarjan_ns,cond_ns,topo_ns,shortest_ns,longest_ns,critical_path_length");
            File[] files = folder.listFiles((d, n) -> n.endsWith(".txt"));
            if (files != null) {
                Arrays.sort(files);
                for (File f : files) {
                    processFile(f.getPath(), csv);
                }
            }
            csv.close();
            System.out.println("CSV saved to " + args[2]);
            return;
        }

        if (args.length > 0) {
            processSingle(args[0]);
            return;
        }

        runBuiltIn();
    }

    static void processSingle(String path) throws Exception {
        BufferedReader br = new BufferedReader(new FileReader(path));
        String[] hdr = br.readLine().trim().split("\\s+");
        int n = Integer.parseInt(hdr[0]);
        int m = Integer.parseInt(hdr[1]);
        int src = (hdr.length >= 3) ? Integer.parseInt(hdr[2]) : 0;
        List<List<Edge>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int i = 0; i < m; i++) {
            String line = br.readLine();
            if (line == null) break;
            String[] p = line.trim().split("\\s+");
            if (p.length < 3) continue;
            addEdge(adj, Integer.parseInt(p[0]), Integer.parseInt(p[1]), Long.parseLong(p[2]));
        }
        br.close();
        runAll(adj, src, path);
    }

    static void processFile(String path, PrintWriter csv) throws Exception {
        BufferedReader br = new BufferedReader(new FileReader(path));
        String[] hdr = br.readLine().trim().split("\\s+");
        int n = Integer.parseInt(hdr[0]);
        int m = Integer.parseInt(hdr[1]);
        int src = (hdr.length >= 3) ? Integer.parseInt(hdr[2]) : 0;
        List<List<Edge>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int i = 0; i < m; i++) {
            String line = br.readLine();
            if (line == null) break;
            String[] p = line.trim().split("\\s+");
            if (p.length < 3) continue;
            addEdge(adj, Integer.parseInt(p[0]), Integer.parseInt(p[1]), Long.parseLong(p[2]));
        }
        br.close();
        long t0 = System.nanoTime();
        TarjanSCC tar = new TarjanSCC(adj);
        long t1 = System.nanoTime();
        Condensation cond = new Condensation(adj, tar.comps);
        long t2 = System.nanoTime();
        List<Integer> order = topo(cond.adj);
        long t3 = System.nanoTime();
        int srcComp = cond.nodeToComp[src];
        Result sp = shortestDAG(cond.adj, srcComp);
        long t4 = System.nanoTime();
        long[] lp = longestDAG(cond.adj);
        long t5 = System.nanoTime();
        long maxLen = Arrays.stream(lp).max().orElse(0);
        csv.printf(Locale.US, "%s,%d,%d,%d,%d,%d,%d,%d,%d,%d\n", new File(path).getName(), n, m, tar.comps.size(), (t1 - t0), (t2 - t1), (t3 - t2), (t4 - t3), (t5 - t4), maxLen);
    }

    static void runBuiltIn() {
        int n = 8;
        int src = 4;
        List<List<Edge>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        addEdge(adj, 0, 1, 3);
        addEdge(adj, 1, 2, 1);
        addEdge(adj, 2, 3, 1);
        addEdge(adj, 3, 1, 0);
        addEdge(adj, 4, 5, 2);
        addEdge(adj, 5, 6, 5);
        addEdge(adj, 6, 7, 1);
        runAll(adj, src, "Built-in Example");
    }

    static void runAll(List<List<Edge>> adj, int src, String name) {
        long t0 = System.nanoTime();
        TarjanSCC t = new TarjanSCC(adj);
        long t1 = System.nanoTime();
        Condensation c = new Condensation(adj, t.comps);
        long t2 = System.nanoTime();
        List<Integer> order = topo(c.adj);
        long t3 = System.nanoTime();
        int srcComp = c.nodeToComp[src];
        Result sp = shortestDAG(c.adj, srcComp);
        long t4 = System.nanoTime();
        long[] lp = longestDAG(c.adj);
        long t5 = System.nanoTime();
        long maxLen = Arrays.stream(lp).max().orElse(0);
        System.out.println("File: " + name);
        System.out.println("SCC count: " + t.comps.size() + "  Components: " + c.compCount);
        System.out.println("Topological order: " + order);
        System.out.println("Critical path length: " + maxLen);
        System.out.println("Timing (ns): Tarjan=" + (t1 - t0) + " Cond=" + (t2 - t1) + " Topo=" + (t3 - t2)
                + " Shortest=" + (t4 - t3) + " Longest=" + (t5 - t4));
    }
}
