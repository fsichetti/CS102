/*  Tests Parts 1 to 5.
 *      javac *.java
 *      java Test          tests Parts 1 to 5
 *      java Test bonus    also tests the bonus
 *
 *  Parts 3 to 5 are tested first on a graph written here, so they do not depend on
 *  Parts 1 and 2, and then on your graphs.
 */
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.function.IntFunction;

public class Test {
    static volatile int failures = 0;

    // ==== helpers ====

    static void ok(String what) { System.out.println("OK    " + what); }

    static void fail(String what) {
        failures++;
        System.out.println("FAIL  " + what);
    }

    static void check(String what, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) ok(what);
        else fail(what + ": expected " + expected + ", got " + actual);
    }

    // runs one group of tests: an unexpected exception fails the group, and testing goes on
    // a group running longer than 5 seconds fails: probably an infinite loop, or too slow
    static void run(String name, Runnable tests) {
        System.out.println("== " + name);
        Thread t = new Thread(null, () -> {
            try {
                tests.run();
            } catch (UnsupportedOperationException e) {
                fail("not written yet: " + e.getMessage() + where(e));
            } catch (RuntimeException e) {
                fail("threw " + e + where(e));
            } catch (StackOverflowError e) {
                fail("StackOverflowError: a recursion too deep, or one that never reaches its base case");
            }
        }, name, 256L << 20);   // a large stack: a recursive DFS on a long path goes deep
        t.setDaemon(true);      // a group still running does not keep the program alive
        t.start();
        try {
            t.join(5000);
        } catch (InterruptedException e) {
            return;
        }
        if (t.isAlive())
            fail("still running after 5 seconds: an infinite loop, or too slow?");
    }

    // where e was thrown; the JVM may omit the stack trace of an exception thrown many times
    static String where(Throwable e) {
        return e.getStackTrace().length == 0 ? "" : "\n      at " + e.getStackTrace()[0];
    }

    static List<Integer> sorted(List<Integer> list) {
        List<Integer> copy = new ArrayList<>(list);
        Collections.sort(copy);
        return copy;
    }

    static List<Integer> toList(int[] a) {
        List<Integer> list = new ArrayList<>();
        for (int x : a) list.add(x);
        return list;
    }

    static Graph build(IntFunction<Graph> make, int n, int[][] edges) {
        Graph g = make.apply(n);
        for (int[] e : edges) g.addEdge(e[0], e[1]);
        return g;
    }

    // one line per node, with its neighbors in increasing order: "3: [1, 4]"
    static String show(Graph g) {
        StringBuilder sb = new StringBuilder();
        for (int v = 0; v < g.nodeCount(); v++) sb.append("      ").append(v).append(": ").append(sorted(g.neighbors(v))).append("\n");
        return sb.toString();
    }

    // m distinct random edges on n nodes, as {u, v}
    static int[][] randomEdges(int n, int m, Random rnd) {
        Set<Long> seen = new HashSet<>();
        int[][] edges = new int[m][];
        for (int i = 0; i < m; ) {
            int u = rnd.nextInt(n), v = rnd.nextInt(n);
            if (u != v && seen.add(key(u, v))) edges[i++] = new int[] {u, v};
        }
        return edges;
    }

    static long key(int u, int v) { return (long) Math.min(u, v) * Integer.MAX_VALUE + Math.max(u, v); }

    // the path 0 - 1 - 2 - ... - (n - 1)
    static int[][] path(int n) {
        int[][] edges = new int[Math.max(n - 1, 0)][];
        for (int i = 0; i + 1 < n; i++) edges[i] = new int[] {i, i + 1};
        return edges;
    }

    // ==== a reference graph, with adjacency lists ====

    static class Ref implements Graph {
        final List<List<Integer>> adj = new ArrayList<>();
        int edges;

        Ref(int n) {
            for (int v = 0; v < n; v++) adj.add(new ArrayList<>());
        }

        public int nodeCount() { return adj.size(); }

        public int edgeCount() { return edges; }

        public boolean addEdge(int u, int v) {
            adj.get(u).add(v);      // the edges given by the tests and the data are never repeated
            adj.get(v).add(u);
            edges++;
            return true;
        }

        public boolean hasEdge(int u, int v) { return adj.get(u).contains(v); }

        public List<Integer> neighbors(int v) { return Collections.unmodifiableList(adj.get(v)); }

        public int degree(int v) { return adj.get(v).size(); }
    }

    static int[] refDistances(Graph g, int source) {
        int[] dist = new int[g.nodeCount()];
        Arrays.fill(dist, -1);
        dist[source] = 0;
        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(source);
        while (!queue.isEmpty()) {
            int v = queue.remove();
            for (int u : g.neighbors(v)) if (dist[u] < 0) { dist[u] = dist[v] + 1; queue.add(u); }
        }
        return dist;
    }

    // components numbered in order of their smallest node, with union-find
    static int[] refComponents(int n, int[][] edges) {
        int[] root = new int[n];
        for (int v = 0; v < n; v++) root[v] = v;
        for (int[] e : edges) {
            int a = find(root, e[0]), b = find(root, e[1]);
            if (a != b) root[Math.max(a, b)] = Math.min(a, b);
        }
        int[] id = new int[n], component = new int[n];
        Arrays.fill(id, -1);
        int count = 0;
        for (int v = 0; v < n; v++) {
            int r = find(root, v);
            if (id[r] < 0) id[r] = count++;
            component[v] = id[r];
        }
        return component;
    }

    static int find(int[] root, int v) {
        while (root[v] != v) v = root[v] = root[root[v]];
        return v;
    }

    // why path is not a shortest path from `from` to `to` in g, or null if it is one
    static String badPath(Graph g, int from, int to, List<Integer> path, int distance) {
        if (path == null) return "got null, but there is a path of length " + distance;
        if (path.isEmpty() || path.get(0) != from || path.get(path.size() - 1) != to)
            return "got " + path + ": it should start at " + from + " and end at " + to;
        for (int i = 0; i + 1 < path.size(); i++)
            if (!g.neighbors(path.get(i)).contains(path.get(i + 1)))
                return "got " + path + ": there is no edge " + path.get(i) + "-" + path.get(i + 1);
        if (path.size() - 1 != distance)
            return "got " + path + ", of length " + (path.size() - 1) + ", but the shortest has length " + distance;
        return null;
    }

    // ==== the example graphs ====

    // nine nodes, one component
    static final int[][] EXAMPLE = {
        {0, 1}, {0, 5}, {0, 7}, {1, 2}, {1, 4}, {2, 3}, {2, 8}, {3, 6}, {3, 5}, {4, 3}, {5, 7},
    };
    static final List<List<Integer>> EXAMPLE_NEIGHBORS = List.of(
        List.of(1, 5, 7), List.of(0, 2, 4), List.of(1, 3, 8), List.of(2, 4, 5, 6), List.of(1, 3),
        List.of(0, 3, 7), List.of(3), List.of(0, 5), List.of(2));

    // seven nodes, three components: 0 1 2, 3 4 5, and 6 alone
    static final int[][] SPLIT = { {0, 1}, {1, 2}, {2, 0}, {5, 3}, {4, 5} };

    // ==== Parts 1 and 2, and the bonus: one graph class ====

    static void basics(IntFunction<Graph> make) {
        Graph g = make.apply(9);
        check("new graph of 9 nodes: nodeCount()", 9, g.nodeCount());
        check("edgeCount()", 0, g.edgeCount());
        check("neighbors(0)", List.of(), g.neighbors(0));
        check("degree(0)", 0, g.degree(0));
        check("hasEdge(0, 1)", false, g.hasEdge(0, 1));
        boolean all = true;
        for (int[] e : EXAMPLE) all &= g.addEdge(e[0], e[1]);
        System.out.print("      add the 11 edges of the example graph:\n" + show(g));
        check("all addEdge return true", true, all);
        check("edgeCount()", 11, g.edgeCount());
        check("hasEdge(0, 1)", true, g.hasEdge(0, 1));
        check("hasEdge(1, 0)", true, g.hasEdge(1, 0));
        check("hasEdge(3, 6)", true, g.hasEdge(3, 6));
        check("hasEdge(6, 3)", true, g.hasEdge(6, 3));
        check("hasEdge(0, 2)", false, g.hasEdge(0, 2));
        check("hasEdge(8, 6)", false, g.hasEdge(8, 6));
        check("hasEdge(3, 3)", false, g.hasEdge(3, 3));
        for (int v = 0; v < 9; v++)
            check("neighbors(" + v + "), sorted", EXAMPLE_NEIGHBORS.get(v), sorted(g.neighbors(v)));
        List<Integer> degrees = new ArrayList<>();
        for (int v = 0; v < 9; v++) degrees.add(g.degree(v));
        check("degree(v) of every node", List.of(3, 3, 3, 4, 2, 3, 1, 2, 1), degrees);
        check("addEdge(1, 0) again returns", false, g.addEdge(1, 0));
        check("addEdge(5, 3) again returns", false, g.addEdge(5, 3));
        check("edgeCount() is still", 11, g.edgeCount());
        check("neighbors(0) did not change, sorted", List.of(1, 5, 7), sorted(g.neighbors(0)));
        try {
            g.addEdge(2, 2);
            fail("addEdge(2, 2): expected IllegalArgumentException, nothing thrown");
        } catch (IllegalArgumentException e) {
            ok("addEdge(2, 2): throws IllegalArgumentException");
        }
        check("edgeCount() is still", 11, g.edgeCount());

        Graph empty = make.apply(0);
        check("new graph of 0 nodes: nodeCount(), edgeCount()", List.of(0, 0), List.of(empty.nodeCount(), empty.edgeCount()));
        Graph one = make.apply(1);
        check("new graph of 1 node: neighbors(0)", List.of(), one.neighbors(0));
    }

    static void neighborsCopy(IntFunction<Graph> make) {
        Graph g = build(make, 9, EXAMPLE);
        List<Integer> list = g.neighbors(0);
        try {
            list.clear();
            list.add(8);
            System.out.println("      example graph: the list of neighbors(0) is changed to " + list);
        } catch (UnsupportedOperationException e) {
            System.out.println("      example graph: the list of neighbors(0) cannot be changed");
        }
        check("neighbors(0), sorted, is still", List.of(1, 5, 7), sorted(g.neighbors(0)));
        check("degree(0) is still", 3, g.degree(0));
        check("hasEdge(0, 8) is still", false, g.hasEdge(0, 8));
        check("hasEdge(1, 0) is still", true, g.hasEdge(1, 0));
    }

    static void randomOps(IntFunction<Graph> make) {
        Random rnd = new Random(102);
        int n = 40;
        Graph g = make.apply(n);
        Set<Long> ref = new HashSet<>();
        for (int step = 1; step <= 5000; step++) {
            int u = rnd.nextInt(n), v = rnd.nextInt(n);
            if (u == v) continue;
            if (rnd.nextBoolean()) {
                boolean expected = ref.add(key(u, v)), actual = g.addEdge(u, v);
                if (expected != actual) {
                    fail("step " + step + ": addEdge(" + u + ", " + v + "): expected " + expected + ", got " + actual);
                    return;
                }
            } else {
                boolean expected = ref.contains(key(u, v)), actual = g.hasEdge(u, v);
                if (expected != actual) {
                    fail("step " + step + ": hasEdge(" + u + ", " + v + "): expected " + expected + ", got " + actual);
                    return;
                }
            }
            if (g.edgeCount() != ref.size()) {
                fail("step " + step + ": edgeCount(): expected " + ref.size() + ", got " + g.edgeCount());
                return;
            }
            if (step % 50 == 0) {
                List<Integer> expected = new ArrayList<>();
                for (int w = 0; w < n; w++) if (w != u && ref.contains(key(u, w))) expected.add(w);
                List<Integer> actual = sorted(g.neighbors(u));
                if (!expected.equals(actual)) {
                    fail("step " + step + ": neighbors(" + u + "), sorted: expected " + expected + ", got " + actual);
                    return;
                }
                if (g.degree(u) != expected.size()) {
                    fail("step " + step + ": degree(" + u + "): expected " + expected.size() + ", got " + g.degree(u));
                    return;
                }
            }
        }
        ok("5000 random addEdge and hasEdge on 40 nodes, compared with a set of edges");
    }

    // a sparse graph: neighbors must not cost O(n), addEdge and hasEdge must not cost O(m), degree must cost O(1)
    static void sparseCost(IntFunction<Graph> make) {
        int n = 200_000, m = 600_000;
        int[][] edges = randomEdges(n, m, new Random(102));
        Graph g = build(make, n, edges);
        check("random graph, " + n + " nodes, " + m + " edges: edgeCount()", m, g.edgeCount());
        long total = 0;
        for (int v = 0; v < n; v++) total += g.neighbors(v).size();
        check("neighbors of every node: total size", 2L * m, total);
        int found = 0;
        for (int i = 0; i < 100_000; i++) if (g.hasEdge(edges[i][1], edges[i][0])) found++;
        check("hasEdge on 100000 edges of the graph: all true", 100_000, found);

        Graph star = make.apply(n);
        for (int v = 1; v < n; v++) star.addEdge(0, v);
        long sum = 0;
        for (int v = 0; v < n; v++) sum += star.degree(0);
        check("node 0 connected to all the others: degree(0), " + n + " times", (long) n * (n - 1), sum);
    }

    // a dense graph: hasEdge must cost O(1)
    static void denseCost(IntFunction<Graph> make) {
        int n = 1500;
        Graph g = make.apply(n);
        for (int v = 1; v < n; v++) g.addEdge(0, v);
        for (int u = 1; u < n; u++) for (int v = u + 1; v < n; v += 3) g.addEdge(u, v);
        int found = 0;
        for (int r = 0; r < 1000; r++) for (int v = 1; v < n; v++) if (g.hasEdge(v, 0)) found++;
        check("node 0 connected to all the others, plus 1/3 of the other edges: 1499000 hasEdge(v, 0), all true",
              1000 * (n - 1), found);
    }

    // ==== Parts 3 and 4: Search ====

    static void distances() {
        Graph g = build(Ref::new, 9, EXAMPLE);
        check("example graph: distances(g, 0)", List.of(0, 1, 2, 2, 2, 1, 3, 1, 3), toList(Search.distances(g, 0)));
        check("distances(g, 8)", List.of(3, 2, 1, 2, 3, 3, 3, 4, 0), toList(Search.distances(g, 8)));
        check("distances(g, 6)", List.of(3, 3, 2, 1, 2, 2, 0, 3, 3), toList(Search.distances(g, 6)));
        Graph s = build(Ref::new, 7, SPLIT);
        check("graph with 3 components: distances(g, 0)", List.of(0, 1, 1, -1, -1, -1, -1), toList(Search.distances(s, 0)));
        check("distances(g, 4)", List.of(-1, -1, -1, 2, 0, 1, -1), toList(Search.distances(s, 4)));
        check("distances(g, 6)", List.of(-1, -1, -1, -1, -1, -1, 0), toList(Search.distances(s, 6)));
        check("graph of 1 node: distances(g, 0)", List.of(0), toList(Search.distances(new Ref(1), 0)));

        Random rnd = new Random(102);
        for (int round = 0; round < 200; round++) {
            int n = 1 + rnd.nextInt(30);
            int m = rnd.nextInt(Math.min(2 * n, n * (n - 1) / 2) + 1);
            Graph r = build(Ref::new, n, randomEdges(n, m, rnd));
            int source = rnd.nextInt(n);
            int[] expected = refDistances(r, source), actual = Search.distances(r, source);
            if (!Arrays.equals(expected, actual)) {
                fail("random graph:\n" + show(r) + "distances(g, " + source + "): expected " + Arrays.toString(expected)
                     + ", got " + Arrays.toString(actual));
                return;
            }
        }
        ok("200 random graphs");
    }

    static void shortestPath() {
        Graph g = build(Ref::new, 9, EXAMPLE);
        check("example graph: shortestPath(g, 0, 6)", List.of(0, 5, 3, 6), Search.shortestPath(g, 0, 6));
        check("shortestPath(g, 0, 8)", List.of(0, 1, 2, 8), Search.shortestPath(g, 0, 8));
        check("shortestPath(g, 6, 7)", List.of(6, 3, 5, 7), Search.shortestPath(g, 6, 7));
        check("shortestPath(g, 4, 1)", List.of(4, 1), Search.shortestPath(g, 4, 1));
        check("shortestPath(g, 4, 4)", List.of(4), Search.shortestPath(g, 4, 4));
        String bad = badPath(g, 8, 4, Search.shortestPath(g, 8, 4), 3);
        if (bad == null) ok("shortestPath(g, 8, 4): one of the two shortest paths");
        else fail("shortestPath(g, 8, 4): " + bad);
        Graph s = build(Ref::new, 7, SPLIT);
        check("graph with 3 components: shortestPath(g, 0, 4)", null, Search.shortestPath(s, 0, 4));
        check("shortestPath(g, 6, 0)", null, Search.shortestPath(s, 6, 0));
        check("shortestPath(g, 3, 4)", List.of(3, 5, 4), Search.shortestPath(s, 3, 4));

        Random rnd = new Random(102);
        for (int round = 0; round < 200; round++) {
            int n = 2 + rnd.nextInt(30);
            int m = rnd.nextInt(Math.min(2 * n, n * (n - 1) / 2) + 1);
            Graph r = build(Ref::new, n, randomEdges(n, m, rnd));
            int from = rnd.nextInt(n), to = rnd.nextInt(n);
            int d = refDistances(r, from)[to];
            List<Integer> path = Search.shortestPath(r, from, to);
            String why = d < 0 ? (path == null ? null : "got " + path + ", but there is no path") : badPath(r, from, to, path, d);
            if (why != null) {
                fail("random graph:\n" + show(r) + "shortestPath(g, " + from + ", " + to + "): " + why);
                return;
            }
        }
        ok("200 random graphs");
    }

    static void components() {
        check("example graph: components(g)", List.of(0, 0, 0, 0, 0, 0, 0, 0, 0), toList(Search.components(build(Ref::new, 9, EXAMPLE))));
        check("graph with 3 components: components(g)", List.of(0, 0, 0, 1, 1, 1, 2), toList(Search.components(build(Ref::new, 7, SPLIT))));
        check("5 nodes, no edges: components(g)", List.of(0, 1, 2, 3, 4), toList(Search.components(new Ref(5))));
        int[][] mixed = { {4, 1}, {3, 5}, {1, 6} };
        check("edges 4-1, 3-5, 1-6 on 7 nodes: components(g)", List.of(0, 1, 2, 3, 1, 3, 1), toList(Search.components(build(Ref::new, 7, mixed))));
        check("0 nodes: components(g)", List.of(), toList(Search.components(new Ref(0))));

        Random rnd = new Random(102);
        for (int round = 0; round < 200; round++) {
            int n = 1 + rnd.nextInt(30);
            int m = rnd.nextInt(Math.min(n, n * (n - 1) / 2) + 1);
            int[][] edges = randomEdges(n, m, rnd);
            Graph r = build(Ref::new, n, edges);
            int[] expected = refComponents(n, edges), actual = Search.components(r);
            if (!Arrays.equals(expected, actual)) {
                fail("random graph:\n" + show(r) + "components(g): expected " + Arrays.toString(expected) + ", got " + Arrays.toString(actual));
                return;
            }
        }
        ok("200 random graphs");
    }

    // large graphs: every method must cost O(n + m)
    static void searchCost() {
        int n = 200_000;
        Graph p = build(Ref::new, n, path(n));
        int[] dist = Search.distances(p, 0);
        boolean good = true;
        for (int v = 0; v < n; v++) good &= dist[v] == v;
        check("the path 0 - 1 - ... - " + (n - 1) + ": distances(g, 0)[v] is v", true, good);
        List<Integer> sp = Search.shortestPath(p, n - 1, 0);
        check("shortestPath(g, " + (n - 1) + ", 0): its size", n, sp == null ? null : sp.size());
        check("components(g): all 0", 0, Arrays.stream(Search.components(p)).max().getAsInt());

        int m = 150_000;
        int[][] edges = randomEdges(n, m, new Random(102));
        Graph r = build(Ref::new, n, edges);
        check("random graph, " + n + " nodes, " + m + " edges: distances(g, 0)", true, Arrays.equals(refDistances(r, 0), Search.distances(r, 0)));
        int[] expected = refComponents(n, edges);
        int count = Arrays.stream(expected).max().getAsInt() + 1;
        check("components(g), " + count + " components", true, Arrays.equals(expected, Search.components(r)));
    }

    // Search on one of your graph classes
    static void searchOn(IntFunction<Graph> make) {
        Graph g = build(make, 9, EXAMPLE);
        check("example graph: distances(g, 0)", List.of(0, 1, 2, 2, 2, 1, 3, 1, 3), toList(Search.distances(g, 0)));
        check("shortestPath(g, 0, 6)", List.of(0, 5, 3, 6), Search.shortestPath(g, 0, 6));
        check("graph with 3 components: components(g)", List.of(0, 0, 0, 1, 1, 1, 2), toList(Search.components(build(make, 7, SPLIT))));
    }

    // ==== Part 5: Flights ====

    static void flightMethods() {
        Graph g = build(Ref::new, 9, EXAMPLE);
        check("example graph: mostDestinations(g)", 3, Flights.mostDestinations(g));
        check("farthest(g, 0)", List.of(6, 8), Flights.farthest(g, 0));
        check("farthest(g, 6)", List.of(0, 1, 7, 8), Flights.farthest(g, 6));
        check("farthest(g, 7)", List.of(8), Flights.farthest(g, 7));
        Graph s = build(Ref::new, 7, SPLIT);
        check("graph with 3 components: mostDestinations(g), the smallest of 0, 1, 2, 5", 0, Flights.mostDestinations(s));
        check("farthest(g, 4)", List.of(3), Flights.farthest(s, 4));
        check("farthest(g, 6)", List.of(6), Flights.farthest(s, 6));
        check("5 nodes, no edges: mostDestinations(g)", 0, Flights.mostDestinations(new Ref(5)));
        Graph r = build(Ref::new, 6, new int[][] { {0, 1}, {2, 3}, {2, 4}, {5, 4}, {5, 3} });
        check("edges 0-1, 2-3, 2-4, 5-4, 5-3 on 6 nodes: mostDestinations(g)", 2, Flights.mostDestinations(r));
    }

    static Flights load(IntFunction<Graph> make) {
        try {
            return new Flights(make);
        } catch (IOException e) {
            throw new UncheckedIOException("run Test from the folder that contains data/", e);
        }
    }

    // the flight data, in the reference graph
    static void flightData() {
        Flights f = load(Ref::new);
        check("the flight data: mostDestinations(g)", "FRA", f.code[Flights.mostDestinations(f.g)]);
        List<String> far = new ArrayList<>();
        for (int v : Flights.farthest(f.g, f.index.get("JFK"))) far.add(f.code[v]);
        check("farthest(g, JFK)", List.of("YPO"), far);
        far.clear();
        for (int v : Flights.farthest(f.g, f.index.get("LGA"))) far.add(f.code[v]);
        check("farthest(g, LGA)", List.of("BUX", "BVI", "NYK", "THU", "XTG", "YPO"), far);
    }

    // the flight data, in one of your graph classes
    static void flightDataOn(IntFunction<Graph> make) {
        Flights f = load(make);
        Flights ref = load(Ref::new);
        check("the flight data: edgeCount()", ref.g.edgeCount(), f.g.edgeCount());
        boolean same = true;
        for (int v = 0; v < ref.g.nodeCount(); v++) same &= ref.g.degree(v) == f.g.degree(v);
        check("degree(v) of every airport", true, same);
        int jfk = f.index.get("JFK");
        check("distances(g, JFK)", true, Arrays.equals(refDistances(ref.g, jfk), Search.distances(f.g, jfk)));
    }

    // ==== bonus ====

    static void isTree() {
        Graph s = build(Ref::new, 7, SPLIT);
        int[] cs = refComponents(7, SPLIT);
        check("graph with 3 components: isTree(g, component, 0), the triangle 0 1 2", false, Search.isTree(s, cs, 0));
        check("isTree(g, component, 1), the path 3 5 4", true, Search.isTree(s, cs, 1));
        check("isTree(g, component, 2), the node 6 alone", true, Search.isTree(s, cs, 2));
        Graph g = build(Ref::new, 9, EXAMPLE);
        check("example graph: isTree(g, component, 0)", false, Search.isTree(g, refComponents(9, EXAMPLE), 0));
        int[][] edges = { {0, 1}, {0, 2}, {0, 3}, {4, 5}, {5, 6}, {6, 4}, {1, 7}, {8, 4} };
        Graph h = build(Ref::new, 9, edges);
        int[] ch = refComponents(9, edges);
        check("edges 0-1, 0-2, 0-3, 4-5, 5-6, 6-4, 1-7, 8-4: isTree(g, component, 0)", true, Search.isTree(h, ch, 0));
        check("isTree(g, component, 1)", false, Search.isTree(h, ch, 1));
    }

    static void testClass(String part, String name, IntFunction<Graph> make, boolean sparse, boolean dense) {
        run(part + ": " + name, () -> basics(make));
        run(part + ": " + name + ", changing neighbors(v)", () -> neighborsCopy(make));
        run(part + ": " + name + ", random", () -> randomOps(make));
        if (sparse) run(part + ": " + name + ", cost on a sparse graph", () -> sparseCost(make));
        if (dense) run(part + ": " + name + ", cost on a dense graph", () -> denseCost(make));
    }

    public static void main(String[] args) {
        boolean bonus = args.length > 0 && args[0].equals("bonus");

        testClass("Part 1", "ListGraph", ListGraph::new, true, false);
        testClass("Part 2", "MatrixGraph", MatrixGraph::new, false, true);
        run("Part 3: distances", Test::distances);
        run("Part 3: shortestPath", Test::shortestPath);
        run("Part 4: components", Test::components);
        run("Parts 3 and 4: cost", Test::searchCost);
        run("Parts 3 and 4: on ListGraph", () -> searchOn(ListGraph::new));
        run("Parts 3 and 4: on MatrixGraph", () -> searchOn(MatrixGraph::new));
        run("Part 5: mostDestinations and farthest", Test::flightMethods);
        run("Part 5: the flight data", Test::flightData);
        run("Part 5: the flight data in ListGraph", () -> flightDataOn(ListGraph::new));
        run("Part 5: the flight data in MatrixGraph", () -> flightDataOn(MatrixGraph::new));
        if (bonus) {
            testClass("Bonus", "EdgeListGraph", EdgeListGraph::new, false, false);
            run("Bonus: Search on EdgeListGraph", () -> searchOn(EdgeListGraph::new));
            run("Bonus: isTree", Test::isTree);
        }

        System.out.println(failures == 0 ? "\nall tests passed" : "\n" + failures + " failed");
    }
}
