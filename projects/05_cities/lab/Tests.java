import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

import geo.*;

// Given, complete. Run with
//     java Tests                  every section
//     java Tests build within     only the named sections
//
// Sections: build, within, nearest.
public class Tests {

    static int passed, failed;
    static boolean timedOut;

    static List<City> cities;                       // data/cities.tsv, read once

    public static void main(String[] args) throws IOException {
        cities = City.load(Path.of("data/cities.tsv"));
        Set<String> only = new HashSet<>(Arrays.asList(args));
        section(only, "build", Tests::build);
        section(only, "within", Tests::within);
        section(only, "nearest", Tests::nearest);
        System.out.printf("%n%d/%d passed%n", passed, passed + failed);
    }

    // The example of the instructions: A (2, 3), B (5, 4), C (9, 6), D (4, 7), E (8, 1), F (7, 2), all with z = 0.
    static KdTree<String> example() {
        double[][] coords = {{2, 3}, {5, 4}, {9, 6}, {4, 7}, {8, 1}, {7, 2}};
        List<Point3d> points = new ArrayList<>();
        List<String> values = new ArrayList<>();
        for (int i = 0; i < coords.length; i++) {
            points.add(new Point3d(coords[i][0], coords[i][1], 0));
            values.add("" + (char) ('A' + i));
        }
        return new KdTree<>(points, values);
    }

    // ---------------------------------------------------------------------------------------------
    // Part 1: building the tree

    static void build() {
        test("the example: shape", () -> {
            KdTree<String> t = example();
            assertEquals("F(B(A, D), C(E, ))", t.toString());
            assertEquals(6, t.size(), "size");
            assertEquals(2, t.height(), "height");
        });
        test("the axis cycles x, y, z, x, ...", () -> {
            int[][] coords = {{6, 7, 4}, {3, 2, 1}, {7, 4, 9}, {11, 14, 3}, {1, 9, 5}, {2, 15, 7}, {9, 1, 12},
                    {10, 12, 2}, {14, 8, 11}, {5, 6, 13}, {12, 5, 10}, {8, 11, 8}, {15, 3, 14}, {13, 10, 6}, {4, 13, 15}};
            List<Point3d> points = new ArrayList<>();
            List<String> values = new ArrayList<>();
            for (int i = 0; i < coords.length; i++) {
                points.add(new Point3d(coords[i][0], coords[i][1], coords[i][2]));
                values.add("" + (char) ('a' + i));
            }
            assertEquals("l(a(c(b, j), f(e, o)), i(g(k, m), d(h, n)))", new KdTree<>(points, values).toString());
        });
        test("height floor(log2 N), for N from 1 to 300", () -> {
            Random rng = new Random(102);
            for (int n = 1; n <= 300; n++) {
                KdTree<Point3d> t = randomTree(rng, n, 1000);
                assertEquals(31 - Integer.numberOfLeadingZeros(n), t.height(), "N = " + n);
                assertEquals(n, t.size(), "size, N = " + n);
            }
        });
        test("an empty tree", () -> {
            KdTree<String> t = new KdTree<>(List.of(), List.of());
            assertEquals(-1, t.height(), "height");
            assertEquals(0, t.size(), "size");
            assertEquals("", t.toString(), "toString");
        });
        test("the same point 1000 times", () -> {
            List<Point3d> points = new ArrayList<>();
            List<Integer> values = new ArrayList<>();
            for (int i = 0; i < 1000; i++) {
                points.add(new Point3d(7, 7, 7));
                values.add(i);
            }
            KdTree<Integer> t = new KdTree<>(points, values);
            assertEquals(9, t.height(), "height");
            assertEquals(1000, t.size(), "size");
        });
        test("the lists given to the constructor are not modified", () -> {
            List<Point3d> points = new ArrayList<>(List.of(new Point3d(3, 1, 2), new Point3d(1, 3, 1), new Point3d(2, 2, 3)));
            List<String> values = new ArrayList<>(List.of("x", "y", "z"));
            new KdTree<>(points, values);
            assertEquals(List.of(new Point3d(3, 1, 2), new Point3d(1, 3, 1), new Point3d(2, 2, 3)), points, "points");
            assertEquals(List.of("x", "y", "z"), values, "values");
        });
        test("lists of different sizes: IllegalArgumentException", () -> {
            assertThrows(IllegalArgumentException.class,
                    () -> new KdTree<>(List.of(new Point3d(1, 1, 1)), List.of()), "1 point, 0 values");
        });
        test("the cities: height 15", () -> assertEquals(15, cityTree().height()));
        test("100,000 points, fast", () -> {
            KdTree<Point3d> t = randomTree(new Random(102), 100_000, 1000);
            assertEquals(16, t.height(), "height");
        });
    }

    // ---------------------------------------------------------------------------------------------
    // Part 2: withinDistance

    static void within() {
        test("the example", () -> {
            KdTree<String> t = example();
            assertEquals(List.of("B", "F"), sorted(t.withinDistance(new Point3d(6, 3, 0), 2.5)), "(6, 3), 2.5");
            assertEquals(List.of(), t.withinDistance(new Point3d(0, 9, 0), 1), "(0, 9), 1");
            assertEquals(List.of("A", "B", "C", "D", "E", "F"), sorted(t.withinDistance(new Point3d(5, 5, 0), 100)), "(5, 5), 100");
        });
        test("distance exactly r counts; r = 0 finds the points equal to q", () -> {
            KdTree<String> t = example();
            assertEquals(List.of("B"), t.withinDistance(new Point3d(5, 4, 0), 0), "(5, 4), 0");
            assertEquals(List.of("B", "F"), sorted(t.withinDistance(new Point3d(6, 3, 0), Math.sqrt(2))), "(6, 3, 0), sqrt(2)");
            KdTree<String> twice = new KdTree<>(List.of(new Point3d(5, 4, 0), new Point3d(1, 1, 0), new Point3d(5, 4, 0)), List.of("B", "X", "G"));
            assertEquals(List.of("B", "G"), sorted(twice.withinDistance(new Point3d(5, 4, 0), 0)), "(5, 4) twice");
        });
        test("empty tree, negative r", () -> {
            KdTree<String> t = new KdTree<>(List.of(), List.of());
            assertEquals(List.of(), t.withinDistance(new Point3d(1, 1, 1), 5), "empty tree");
            assertThrows(IllegalArgumentException.class, () -> t.withinDistance(new Point3d(1, 1, 1), -1), "r = -1");
        });
        test("random points, against brute force", () -> {
            Random rng = new Random(102);
            for (int range : new int[] {1000, 10}) {             // 10: many equal coordinates
                List<Point3d> points = randomPoints(rng, 1000, range);
                KdTree<Point3d> t = treeOf(points);
                for (int i = 0; i < 100; i++) {
                    Point3d q = randomPoint(rng, range);
                    double r = rng.nextDouble() * range / 8;
                    List<Point3d> expected = new ArrayList<>();
                    for (Point3d p : points) if (p.distance(q) <= r) expected.add(p);
                    assertEquals(sorted(expected), sorted(t.withinDistance(q, r)),
                            "q = " + q + ", r = " + r);
                }
            }
        });
        test("pruning: small distances visit few nodes", () -> {
            Random rng = new Random(102);
            KdTree<Point3d> t = randomTree(rng, 100_000, 1000);
            long visited = 0;
            for (int i = 0; i < 1000; i++) {
                t.withinDistance(randomPoint(rng, 1000), 10);
                visited += t.visited();
            }
            assertTrue(visited / 1000 < 1000, "visited " + visited / 1000 + " nodes per query, on average, out of 100,000");
        });
        test("the cities within 30 km of Rome", () -> {
            KdTree<City> t = cityTree();
            City rome = city("Rome", "Italy");
            List<String> expected = new ArrayList<>();
            for (City c : cities) if (c.distanceKm(rome) <= 30) expected.add(c.toString());
            assertEquals(sorted(expected), sorted(names(t.withinDistance(rome.point, City.chordKm(30)))));
        });
    }

    // ---------------------------------------------------------------------------------------------
    // Part 3: nearest, kNearest

    static void nearest() {
        test("nearest: the example", () -> {
            KdTree<String> t = example();
            assertEquals("E", t.nearest(new Point3d(9, 2, 0)), "(9, 2)");
            assertEquals("A", t.nearest(new Point3d(0, 0, 0)), "(0, 0)");
            assertEquals("D", t.nearest(new Point3d(4, 7, 0)), "(4, 7), the point of D");
        });
        test("nearest: empty tree", () -> {
            assertEquals(null, new KdTree<String>(List.of(), List.of()).nearest(new Point3d(1, 1, 1)));
        });
        test("nearest: random points, against brute force", () -> {
            Random rng = new Random(102);
            for (int range : new int[] {1000, 10}) {
                List<Point3d> points = randomPoints(rng, 2000, range);
                KdTree<Point3d> t = treeOf(points);
                for (int i = 0; i < 200; i++) {
                    Point3d q = randomPoint(rng, 1.2 * range);
                    double best = Double.POSITIVE_INFINITY;
                    for (Point3d p : points) best = Math.min(best, p.distance(q));
                    assertEquals(best, t.nearest(q).distance(q), "distance of nearest, q = " + q);
                }
            }
        });
        test("nearest: pruning visits few nodes", () -> {
            Random rng = new Random(102);
            KdTree<Point3d> t = randomTree(rng, 100_000, 1000);
            long visited = 0;
            for (int i = 0; i < 1000; i++) {
                t.nearest(randomPoint(rng, 1000));
                visited += t.visited();
            }
            assertTrue(visited / 1000 < 1000, "visited " + visited / 1000 + " nodes per query, on average, out of 100,000");
        });
        test("kNearest: the example", () -> {
            KdTree<String> t = example();
            assertEquals(List.of("D", "B", "C"), t.kNearest(new Point3d(5, 6, 0), 3), "(5, 6), 3");
            assertEquals(List.of("E"), t.kNearest(new Point3d(9, 2, 0), 1), "(9, 2), 1");
            assertEquals(List.of(), t.kNearest(new Point3d(9, 2, 0), 0), "(9, 2), 0");
            assertEquals(List.of("D", "B", "C", "A", "F", "E"), t.kNearest(new Point3d(5, 6, 0), 10), "(5, 6), 10: all of them");
        });
        test("kNearest: negative n", () -> {
            assertThrows(IllegalArgumentException.class, () -> example().kNearest(new Point3d(1, 2, 0), -1), "n = -1");
        });
        test("kNearest: random points, against brute force", () -> {
            Random rng = new Random(102);
            for (int range : new int[] {1000, 10}) {
                List<Point3d> points = randomPoints(rng, 2000, range);
                KdTree<Point3d> t = treeOf(points);
                for (int i = 0; i < 100; i++) {
                    Point3d q = randomPoint(rng, 1.2 * range);
                    int n = 1 + rng.nextInt(20);
                    List<Double> expected = new ArrayList<>();
                    for (Point3d p : points) expected.add(p.distance(q));
                    Collections.sort(expected);
                    List<Double> actual = new ArrayList<>();
                    for (Point3d p : t.kNearest(q, n)) actual.add(p.distance(q));
                    assertEquals(expected.subList(0, n), actual, "distances, n = " + n + ", q = " + q);
                }
            }
        });
        test("the cities: New York, Rome, and across the date line", () -> {
            KdTree<City> t = cityTree();
            assertEquals("New York City, United States", "" + t.nearest(City.toPoint(40.7128, -74.0060)), "40.7128, -74.0060");
            assertEquals("Labasa, Fiji", "" + t.nearest(City.toPoint(-16.8, -179.95)), "-16.8, -179.95");
            City rome = city("Rome", "Italy");
            List<City> byDistance = new ArrayList<>(cities);
            byDistance.sort(Comparator.comparingDouble(c -> c.distanceKm(rome)));
            assertEquals(names(byDistance.subList(0, 6)), names(t.kNearest(rome.point, 6)), "the 6 nearest to Rome");
        });
        test("the cities: 20,000 queries, fast", () -> {
            KdTree<City> t = cityTree();
            Random rng = new Random(102);
            for (int i = 0; i < 10_000; i++) {
                City c = cities.get(rng.nextInt(cities.size()));
                t.nearest(City.toPoint(c.latitude + rng.nextGaussian(), c.longitude + rng.nextGaussian()));
                t.kNearest(c.point, 5);
            }
        });
    }

    // ---------------------------------------------------------------------------------------------
    // Helpers

    static KdTree<City> cityTree() {
        List<Point3d> points = new ArrayList<>();
        for (City c : cities) points.add(c.point);
        return new KdTree<>(points, cities);
    }

    static City city(String name, String country) {
        for (City c : cities) if (c.name.equals(name) && c.country.equals(country)) return c;
        throw new AssertionError("no city " + name + ", " + country);
    }

    // with range 10, integer coordinates from 0 to 9, so that many points have equal coordinates
    static Point3d randomPoint(Random rng, double range) {
        if (range == 10) return new Point3d(rng.nextInt(10), rng.nextInt(10), rng.nextInt(10));
        return new Point3d(rng.nextDouble() * range, rng.nextDouble() * range, rng.nextDouble() * range);
    }

    static List<Point3d> randomPoints(Random rng, int n, double range) {
        List<Point3d> points = new ArrayList<>();
        for (int i = 0; i < n; i++) points.add(randomPoint(rng, range));
        return points;
    }

    // a tree of points, each mapped to itself
    static KdTree<Point3d> treeOf(List<Point3d> points) { return new KdTree<>(points, points); }

    static KdTree<Point3d> randomTree(Random rng, int n, double range) { return treeOf(randomPoints(rng, n, range)); }

    static <T> List<String> names(List<T> values) {
        List<String> out = new ArrayList<>();
        for (T v : values) out.add("" + v);
        return out;
    }

    static <T> List<T> sorted(List<T> values) {
        List<T> out = new ArrayList<>(values);
        out.sort(Comparator.comparing(Object::toString));
        return out;
    }

    interface Test { void run() throws Exception; }

    static void section(Set<String> only, String name, Runnable body) {
        if (!only.isEmpty() && !only.contains(name)) return;
        System.out.println("== " + name);
        int p = passed, f = failed;
        timedOut = false;
        body.run();
        System.out.printf("   %d/%d passed%n", passed - p, passed - p + failed - f);
    }

    static final long TIMEOUT_MS = 5000;

    static void test(String name, Test t) {
        if (timedOut) {
            failed++;
            return;
        }
        Throwable[] error = new Throwable[1];
        Thread thread = new Thread(() -> {
            try {
                t.run();
            } catch (Throwable e) {
                error[0] = e;
            }
        });
        thread.setDaemon(true);
        thread.start();
        try {
            thread.join(TIMEOUT_MS);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        String problem = null;
        if (thread.isAlive()) {
            timedOut = true;
            problem = "did not finish within " + TIMEOUT_MS + " ms: infinite loop? The rest of this section is skipped.";
        } else if (error[0] instanceof AssertionError) problem = error[0].getMessage();
        else if (error[0] != null) problem = "threw " + error[0];
        if (problem == null) {
            passed++;
        } else {
            failed++;
            System.out.println("   FAIL " + name + "\n        " + problem);
        }
    }

    static void assertThrows(Class<? extends Throwable> type, Test t, String what) {
        try {
            t.run();
        } catch (Throwable e) {
            if (type.isInstance(e)) return;
            throw new AssertionError(what + ": expected " + type.getSimpleName() + ", got " + e);
        }
        throw new AssertionError(what + ": expected " + type.getSimpleName() + ", nothing was thrown");
    }

    static void assertEquals(Object expected, Object actual) { assertEquals(expected, actual, null); }

    static void assertEquals(Object expected, Object actual, String what) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError((what == null ? "" : what + ": ") + "expected " + expected + ", got " + actual);
        }
    }

    static void assertTrue(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
