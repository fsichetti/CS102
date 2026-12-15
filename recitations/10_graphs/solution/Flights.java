import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.IntFunction;

/*  The airports of the world, and the direct routes between them.
 *      java Flights            with your ListGraph
 *      java Flights matrix     with your MatrixGraph
 *      java Flights edges      with your EdgeListGraph (bonus)
 *  Then type, one per line:
 *      JFK             an airport: its destinations, and how far the other airports are
 *      JFK NOU         an itinerary with the fewest flights
 *      rome            the airports of the cities whose name contains "rome"
 *      extremes        the two airports farthest apart, and the most central airport
 *  and an empty line to quit.
 */
public class Flights {

    // Part 5
    // the node with the most neighbors; if several nodes have the most, the one with the smallest number
    public static int mostDestinations(Graph g) {
        int best = 0;
        for (int v = 1; v < g.nodeCount(); v++)
            if (g.degree(v) > g.degree(best)) best = v;
        return best;
    }

    // Part 5
    // the nodes at the largest distance from `from`, in increasing order
    public static List<Integer> farthest(Graph g, int from) {
        int[] dist = Search.distances(g, from);
        int max = 0;
        for (int d : dist) max = Math.max(max, d);
        List<Integer> result = new ArrayList<>();
        for (int v = 0; v < dist.length; v++) if (dist[v] == max) result.add(v);
        return result;
    }

    // ==== given: the data, and the queries ====

    final String[] code, name, city, country;                   // airport v: code[v], name[v], ...
    final Map<String, Integer> index = new HashMap<>();         // code -> airport
    final Graph g;                                              // an edge u-v: a route between u and v

    // reads data/airports.tsv and data/routes.tsv into an empty graph from make
    Flights(IntFunction<Graph> make) throws IOException {
        List<String> airports = Files.readAllLines(Path.of("data", "airports.tsv"));
        int n = airports.size();
        code = new String[n];
        name = new String[n];
        city = new String[n];
        country = new String[n];
        for (int v = 0; v < n; v++) {
            String[] f = airports.get(v).split("\t");
            code[v] = f[0];
            name[v] = f[1];
            city[v] = f[2];
            country[v] = f[3];
            index.put(code[v], v);
        }
        g = make.apply(n);
        for (String line : Files.readAllLines(Path.of("data", "routes.tsv"))) {
            String[] f = line.split(" ");
            g.addEdge(index.get(f[0]), index.get(f[1]));
        }
    }

    static String plural(int count, String word) {
        return count == 1 ? word : word + "s";
    }

    String describe(int v) {
        return code[v] + "  " + name[v] + ", " + city[v] + ", " + country[v];
    }

    // runs r; a method not written yet is reported instead of stopping the program
    static void attempt(Runnable r) {
        try {
            r.run();
        } catch (UnsupportedOperationException e) {
            System.out.println("  not written yet: " + e.getMessage());
        }
    }

    void summary() {
        System.out.println(g.nodeCount() + " airports, " + g.edgeCount() + " routes");
        attempt(() -> {
            int v = Flights.mostDestinations(g);
            System.out.println("most destinations: " + describe(v) + ": " + g.degree(v));
        });
        attempt(() -> {
            int[] component = Search.components(g);
            List<List<Integer>> members = new ArrayList<>();
            for (int v = 0; v < component.length; v++) {
                while (members.size() <= component[v]) members.add(new ArrayList<>());
                members.get(component[v]).add(v);
            }
            int largest = 0;
            for (int c = 0; c < members.size(); c++)
                if (members.get(c).size() > members.get(largest).size()) largest = c;
            System.out.println(members.size() + " components: " + members.get(largest).size() + " airports, and");
            for (int c = 0; c < members.size(); c++) {
                if (c == largest) continue;
                List<String> airports = new ArrayList<>();
                for (int v : members.get(c)) airports.add(code[v] + " " + city[v]);
                System.out.print("  " + String.join(", ", airports));
                int k = c;
                try {
                    System.out.print(Search.isTree(g, component, k) ? ": a tree" : ": not a tree");
                } catch (UnsupportedOperationException e) {
                    // the bonus is not written: nothing to add
                }
                System.out.println();
            }
        });
    }

    void airport(int v) {
        System.out.println(describe(v));
        System.out.println("  " + g.degree(v) + " destinations");
        attempt(() -> {
            int[] dist = Search.distances(g, v);
            int[] count = new int[g.nodeCount()];       // count[d]: the airports at distance d
            int unreachable = 0;
            for (int d : dist) {
                if (d < 0) unreachable++;
                else count[d]++;
            }
            for (int d = 1; d < count.length && count[d] > 0; d++)
                System.out.println("  " + count[d] + plural(count[d], " airport") + " at " + d + plural(d, " flight"));
            System.out.println("  " + unreachable + " airports unreachable");
        });
        attempt(() -> {
            List<Integer> far = Flights.farthest(g, v);
            System.out.println("  farthest:");
            for (int i = 0; i < far.size() && i < 10; i++) System.out.println("    " + describe(far.get(i)));
            if (far.size() > 10) System.out.println("    and " + (far.size() - 10) + " more");
        });
    }

    void itinerary(int from, int to) {
        attempt(() -> {
            List<Integer> path = Search.shortestPath(g, from, to);
            if (path == null) {
                System.out.println("no itinerary from " + code[from] + " to " + code[to]);
                return;
            }
            for (int i = 0; i < path.size(); i++) System.out.println((i == 0 ? "    " : " -> ") + describe(path.get(i)));
            System.out.println(path.size() - 1 + plural(path.size() - 1, " flight"));
        });
    }

    void search(String text) {
        String t = text.toLowerCase();
        int found = 0;
        for (int v = 0; v < g.nodeCount(); v++) {
            if (city[v].toLowerCase().contains(t)) {
                if (found < 20) System.out.println(describe(v));
                found++;
            }
        }
        if (found == 0) System.out.println("no airport matches \"" + text + "\"");
        if (found > 20) System.out.println("and " + (found - 20) + " more");
    }

    // a BFS from every airport of the largest component
    void extremes() {
        attempt(() -> {
            long start = System.currentTimeMillis();
            int[] component = Search.components(g);
            int[] size = new int[g.nodeCount()];
            for (int c : component) size[c]++;
            int largest = 0;
            for (int c = 0; c < size.length; c++) if (size[c] > size[largest]) largest = c;
            int center = -1, centerMax = Integer.MAX_VALUE;     // the airport with the smallest largest distance
            int farA = -1, farB = -1, farMax = -1;              // the two airports farthest apart
            for (int v = 0; v < g.nodeCount(); v++) {
                if (component[v] != largest) continue;
                int[] dist = Search.distances(g, v);
                int max = 0;
                for (int u = 0; u < dist.length; u++) {
                    if (dist[u] > farMax) {
                        farMax = dist[u];
                        farA = v;
                        farB = u;
                    }
                    max = Math.max(max, dist[u]);
                }
                if (max < centerMax) {
                    centerMax = max;
                    center = v;
                }
            }
            System.out.println("the two airports farthest apart:");
            itinerary(farA, farB);
            System.out.println("the most central airport, every airport within " + centerMax + " flights:");
            System.out.println("    " + describe(center));
            System.out.println("in " + (System.currentTimeMillis() - start) + " ms");
        });
    }

    public static void main(String[] args) throws IOException {
        String kind = args.length > 0 ? args[0] : "list";
        IntFunction<Graph> make;
        switch (kind) {
            case "list" -> make = n -> new ListGraph(n);
            case "matrix" -> make = n -> new MatrixGraph(n);
            case "edges" -> make = n -> new EdgeListGraph(n);
            default -> {
                System.out.println("usage: java Flights [list | matrix | edges]");
                return;
            }
        }
        long start = System.currentTimeMillis();
        Flights f;
        try {
            f = new Flights(make);
        } catch (UnsupportedOperationException e) {
            System.out.println("not written yet: " + e.getMessage());
            return;
        }
        System.out.println(f.g.getClass().getSimpleName() + " built in " + (System.currentTimeMillis() - start) + " ms");
        f.summary();

        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.print("\n> ");
            if (!in.hasNextLine()) break;
            String line = in.nextLine().trim();
            if (line.isEmpty()) break;
            String[] words = line.toUpperCase().split("\\s+");
            Integer a = f.index.get(words[0]), b = words.length > 1 ? f.index.get(words[1]) : null;
            if (line.equals("extremes")) f.extremes();
            else if (words.length == 1 && a != null) f.airport(a);
            else if (words.length == 2 && a != null && b != null) f.itinerary(a, b);
            else f.search(line);
        }
    }
}
