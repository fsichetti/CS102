import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

import geo.City;
import geo.KdTree;
import geo.Point3d;

// Given, complete: the REPL. Type "help" for the commands.
public class Cities {

    private static final String HELP = String.join("\n",
            "  city <name>                    the cities with that name",
            "  nearest <lat> <lon>            the city nearest to a latitude and longitude, in degrees",
            "  near <name> [n]                the n cities nearest to a city (5 if n is omitted)",
            "  around <name> <km>             the cities within km of a city",
            "  within <lat> <lon> <km>        the cities within km of a latitude and longitude",
            "  stats                          the number of cities, and the height of the tree",
            "  bench                          compares the tree with brute force",
            "  help, quit",
            "A <name> is a city name, in any case; for a name shared by several cities, the most populous one.");

    private static final Path FILE = Path.of("data/cities.tsv");

    private static List<City> cities;
    private static final Map<String, List<City>> byName = new HashMap<>();
    private static KdTree<City> tree;

    public static void main(String[] args) throws IOException {
        cities = City.load(FILE);
        for (City c : cities) byName.computeIfAbsent(c.name.toLowerCase(), key -> new ArrayList<>()).add(c);
        System.out.println("CS102 cities. Type help for the commands.");
        long start = System.nanoTime();
        List<Point3d> points = new ArrayList<>();
        for (City c : cities) points.add(c.point);
        tree = new KdTree<>(points, cities);
        System.out.printf("%d cities: tree of height %d, built in %d ms%n", tree.size(), tree.height(),
                (System.nanoTime() - start) / 1_000_000);
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.print("> ");
            if (!in.hasNextLine()) break;
            if (!run(in.nextLine())) break;
        }
        in.close();
    }

    private static boolean run(String line) {
        line = line.trim();
        if (line.isEmpty()) return true;
        String[] parts = line.split("\\s+");
        String command = parts[0];

        try {
            switch (command) {
                case "quit":
                    return false;
                case "help":
                    System.out.println(HELP);
                    break;
                case "city":
                    for (City c : named(parts, parts.length)) System.out.println(describe(c));
                    break;
                case "nearest": {
                    Point3d q = City.toPoint(Double.parseDouble(parts[1]), Double.parseDouble(parts[2]));
                    City c = tree.nearest(q);
                    if (c == null) System.out.println("no cities");
                    else System.out.printf("%s, %.1f km, %d nodes visited%n", describe(c), City.surfaceKm(c.point.distance(q)), tree.visited());
                    break;
                }
                case "near": {
                    boolean hasN = parts.length > 2 && parts[parts.length - 1].matches("\\d+");
                    int n = hasN ? Integer.parseInt(parts[parts.length - 1]) : 5;
                    City c = mostPopulous(named(parts, hasN ? parts.length - 1 : parts.length));
                    List<City> near = tree.kNearest(c.point, n + 1);      // c itself, and n more
                    near.remove(c);
                    if (near.size() > n) near = near.subList(0, n);
                    print(c.point, near);
                    break;
                }
                case "around": {
                    double km = Double.parseDouble(parts[parts.length - 1]);
                    City c = mostPopulous(named(parts, parts.length - 1));
                    print(c.point, tree.withinDistance(c.point, City.chordKm(km)));
                    break;
                }
                case "within": {
                    Point3d q = City.toPoint(Double.parseDouble(parts[1]), Double.parseDouble(parts[2]));
                    print(q, tree.withinDistance(q, City.chordKm(Double.parseDouble(parts[3]))));
                    break;
                }
                case "stats":
                    System.out.printf("%d cities, height %d (floor(log2 N) = %d)%n",
                            tree.size(), tree.height(), 31 - Integer.numberOfLeadingZeros(Math.max(1, tree.size())));
                    break;
                case "bench":
                    bench();
                    break;
                default:
                    System.out.println("unknown command: " + command);
            }
        } catch (RuntimeException e) {
            System.out.println("error: " + e);
        }
        return true;
    }

    // the cities named by parts[1] to parts[end - 1]
    private static List<City> named(String[] parts, int end) {
        String name = String.join(" ", List.of(parts).subList(1, end)).toLowerCase();
        List<City> found = byName.get(name);
        if (found == null) throw new IllegalArgumentException("no city named " + name);
        return found;
    }

    private static City mostPopulous(List<City> list) {
        City best = list.get(0);
        for (City c : list) if (c.population > best.population) best = c;
        return best;
    }

    private static String describe(City c) {
        return String.format("%s (%,d), %.4f, %.4f", c, c.population, c.latitude, c.longitude);
    }

    // the cities, closest to q first, with their distance; at most 20 of them
    private static void print(Point3d q, List<City> list) {
        List<City> sorted = new ArrayList<>(list);
        sorted.sort(Comparator.comparingDouble(c -> c.point.distance(q)));
        long population = 0;
        for (City c : sorted) population += c.population;
        System.out.printf("%d cities, population %,d, %d nodes visited%n", sorted.size(), population, tree.visited());
        for (City c : sorted.subList(0, Math.min(20, sorted.size())))
            System.out.printf("  %7.1f km  %s%n", City.surfaceKm(c.point.distance(q)), describe(c));
        if (sorted.size() > 20) System.out.println("  ...");
    }

    // queries near random cities: 10,000 with the tree, 500 by brute force (it is much slower)
    private static void bench() {
        Random rng = new Random(102);
        List<Point3d> queries = new ArrayList<>();
        for (int i = 0; i < 10_000; i++) {
            City c = cities.get(rng.nextInt(cities.size()));
            queries.add(City.toPoint(c.latitude + rng.nextGaussian(), c.longitude + rng.nextGaussian()));
        }
        List<Point3d> few = queries.subList(0, 500);
        double r = City.chordKm(100);
        System.out.printf("%d cities, tree of height %d. Microseconds per query, nodes visited per query:%n", tree.size(), tree.height());
        System.out.printf("%-16s %10s %10s %16s%n", "", "tree", "brute", "nodes visited");

        long visited = 0, start = System.nanoTime();
        for (Point3d q : queries) {
            tree.nearest(q);
            visited += tree.visited();
        }
        double treeUs = (System.nanoTime() - start) / 1000.0 / queries.size();
        int disagree = 0;
        start = System.nanoTime();
        for (Point3d q : few) {
            double best = Double.POSITIVE_INFINITY;
            for (City c : cities) best = Math.min(best, c.point.distance(q));
            City fromTree = tree.nearest(q);
            if (fromTree == null || fromTree.point.distance(q) != best) disagree++;
        }
        double bruteUs = (System.nanoTime() - start) / 1000.0 / few.size();
        System.out.printf("%-16s %10.1f %10.1f %16.1f%n", "nearest", treeUs, bruteUs, (double) visited / queries.size());

        visited = 0;
        start = System.nanoTime();
        for (Point3d q : queries) {
            tree.withinDistance(q, r);
            visited += tree.visited();
        }
        treeUs = (System.nanoTime() - start) / 1000.0 / queries.size();
        start = System.nanoTime();
        for (Point3d q : few) {
            List<City> found = new ArrayList<>();
            for (City c : cities) if (c.point.distance(q) <= r) found.add(c);
        }
        bruteUs = (System.nanoTime() - start) / 1000.0 / few.size();
        System.out.printf("%-16s %10.1f %10.1f %16.1f%n", "within 100 km", treeUs, bruteUs, (double) visited / queries.size());
        if (disagree > 0) System.out.println("warning: nearest disagrees with brute force on " + disagree + " of 500 queries");
    }
}
