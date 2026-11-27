/*  Tests Parts 1 to 4.
 *      javac *.java
 *      java Test          tests Parts 1 to 4
 *      java Test bonus    also tests the automatic rebalancing
 *
 *  Parts 2 to 4 use your BST: Part 1 first.
 */
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Random;
import java.util.TreeSet;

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

    static <X extends RuntimeException> void checkThrows(String what, Class<X> type, Runnable r) {
        String name = type.getSimpleName();
        try {
            r.run();
            fail(what + ": expected " + name + ", nothing thrown");
        } catch (UnsupportedOperationException e) {
            throw e;
        } catch (RuntimeException e) {
            if (type.isInstance(e)) ok(what + ": throws " + name);
            else fail(what + ": expected " + name + ", got " + e);
        }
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
                fail("StackOverflowError: a recursion that never reaches its base case?");
            }
        }, name, 64 << 20);     // a large stack: some tests use deep trees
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

    // the values 0 to n - 1, shuffled
    static List<Integer> shuffled(int n, Random rnd) {
        List<Integer> values = new ArrayList<>();
        for (int i = 0; i < n; i++) values.add(i);
        Collections.shuffle(values, rnd);
        return values;
    }

    static List<Integer> range(int n) {
        List<Integer> values = new ArrayList<>();
        for (int i = 0; i < n; i++) values.add(i);
        return values;
    }

    static <T extends Comparable<T>> BST<T> bst(List<T> values) {
        BST<T> t = new BST<>();
        for (T v : values) t.add(v);
        return t;
    }

    // the tree, written for a message: in full if small
    static <T extends Comparable<T>> String show(BST<T> t) {
        String s = t.toString();
        return s.length() <= 200 ? (s.isEmpty() ? "the empty tree" : s) : "a tree of " + inorder(t.root).size() + " nodes";
    }

    // ==== reference implementations, on the nodes ====

    static <E> int height(BTNode<E> n) { return n == null ? -1 : 1 + Math.max(height(n.left), height(n.right)); }

    static <E> List<E> inorder(BTNode<E> root) {
        List<E> out = new ArrayList<>();
        inorder(root, out);
        return out;
    }

    static <E> void inorder(BTNode<E> n, List<E> out) {
        if (n == null) return;
        inorder(n.left, out);
        out.add(n.data);
        inorder(n.right, out);
    }

    // a BST if and only if its inorder is strictly increasing
    static <T extends Comparable<T>> boolean ordered(BTNode<T> root) {
        List<T> values = inorder(root);
        for (int i = 1; i < values.size(); i++) if (values.get(i - 1).compareTo(values.get(i)) >= 0) return false;
        return true;
    }

    static int floorLog2(int n) { return 31 - Integer.numberOfLeadingZeros(n); }

    // compares only by number: two pairs with the same number and different names are equal for compareTo
    static class Pair implements Comparable<Pair> {
        final int number;
        final String name;

        Pair(int number, String name) {
            this.number = number;
            this.name = name;
        }

        public int compareTo(Pair other) { return Integer.compare(number, other.number); }

        public String toString() { return number + name; }
    }

    static final List<Integer> RUNNING = List.of(55, 30, 78, 20, 42, 63, 97, 35, 58, 70, 72);
    static final String RUNNING_SHAPE = "55(30(20, 42(35, )), 78(63(58, 70(, 72)), 97))";

    // ==== Part 1 ====

    static void add() {
        BST<Integer> t = new BST<>();
        check("new BST: toString()", "", t.toString());
        boolean all = true;
        for (int v : RUNNING) all &= t.add(v);
        check("add " + RUNNING + ": all return true", true, all);
        check("toString()", RUNNING_SHAPE, t.toString());
        check("size()", 11, t.size());
        check("add(42) again returns", false, t.add(42));
        check("size() is still", 11, t.size());
        check("toString() did not change", RUNNING_SHAPE, t.toString());
        for (int v : List.of(13, 65, 75)) t.add(v);
        check("add 13, 65, 75: toString()", "55(30(20(13, ), 42(35, )), 78(63(58, 70(65, 72(, 75))), 97))", t.toString());
        BST<String> s = bst(List.of("dog", "cat", "emu", "ant"));
        check("add dog, cat, emu, ant: toString()", "dog(cat(ant, ), emu)", s.toString());
    }

    static void find() {
        BST<Integer> t = bst(RUNNING);
        check("contains(58)", true, t.contains(58));
        check("contains(40)", false, t.contains(40));
        check("contains(55)", true, t.contains(55));
        check("contains(97)", true, t.contains(97));
        check("new BST: contains(1)", false, new BST<Integer>().contains(1));
        BST<Pair> p = new BST<>();
        Pair a = new Pair(5, "a"), b = new Pair(3, "b"), c = new Pair(8, "c");
        p.add(a);
        p.add(b);
        p.add(c);
        System.out.println("      Pair: compareTo looks only at the number; tree " + p);
        check("find(3x) returns the pair in the tree", true, p.find(new Pair(3, "x")) == b);
        check("find(8x)", true, p.find(new Pair(8, "x")) == c);
        check("find(5x)", true, p.find(new Pair(5, "x")) == a);
        check("find(4x)", null, p.find(new Pair(4, "x")));
        check("contains(8x)", true, p.contains(new Pair(8, "x")));
        check("add(5x) returns", false, p.add(new Pair(5, "x")));
        check("find(5y) still returns 5a", true, p.find(new Pair(5, "y")) == a);
    }

    static void checkRemove(int value, boolean expected, String shape) {
        BST<Integer> t = bst(RUNNING);
        check("tree of lecture: remove(" + value + ") returns", expected, t.remove(value));
        check("toString()", shape, t.toString());
        check("size()", expected ? 10 : 11, t.size());
    }

    static void remove() {
        checkRemove(35, true, "55(30(20, 42), 78(63(58, 70(, 72)), 97))");
        checkRemove(70, true, "55(30(20, 42(35, )), 78(63(58, 72), 97))");
        checkRemove(30, true, "55(20(, 42(35, )), 78(63(58, 70(, 72)), 97))");
        checkRemove(55, true, "42(30(20, 35), 78(63(58, 70(, 72)), 97))");
        checkRemove(78, true, "55(30(20, 42(35, )), 72(63(58, 70), 97))");
        checkRemove(40, false, RUNNING_SHAPE);
        BST<Integer> one = bst(List.of(1));
        check("tree 1: remove(1) returns", true, one.remove(1));
        check("toString()", "", one.toString());
        check("size()", 0, one.size());
        check("remove(1) again returns", false, one.remove(1));
        BST<Integer> t = bst(RUNNING);
        for (int v : RUNNING) t.remove(v);
        check("remove all the values: size()", 0, t.size());
        check("toString()", "", t.toString());
    }

    static void minMaxHeight() {
        BST<Integer> t = bst(RUNNING);
        check("tree of lecture: min()", 20, t.min());
        check("max()", 97, t.max());
        check("height()", 4, t.height());
        check("toList()", List.of(20, 30, 35, 42, 55, 58, 63, 70, 72, 78, 97), t.toList());
        BST<Integer> one = bst(List.of(7));
        check("tree 7: min(), max(), height()", List.of(7, 7, 0), List.of(one.min(), one.max(), one.height()));
        BST<Integer> empty = new BST<>();
        check("new BST: height()", -1, empty.height());
        check("toList()", List.of(), empty.toList());
        checkThrows("min()", NoSuchElementException.class, () -> empty.min());
        checkThrows("max()", NoSuchElementException.class, () -> empty.max());
        BST<Integer> stick = bst(range(3000));
        check("add 0, 1, ..., 2999 in order: height()", 2999, stick.height());
        check("min(), max()", List.of(0, 2999), List.of(stick.min(), stick.max()));
        check("toList()", range(3000), stick.toList());
    }

    static void randomOps() {
        Random rnd = new Random(102);
        BST<Integer> t = new BST<>();
        TreeSet<Integer> ref = new TreeSet<>();
        for (int step = 1; step <= 20_000; step++) {
            int v = rnd.nextInt(300);
            String what;
            Object expected, actual;
            switch (rnd.nextInt(3)) {
                case 0 -> {
                    what = "add(" + v + ")";
                    expected = ref.add(v);
                    actual = t.add(v);
                }
                case 1 -> {
                    what = "remove(" + v + ")";
                    expected = ref.remove(v);
                    actual = t.remove(v);
                }
                default -> {
                    what = "contains(" + v + ")";
                    expected = ref.contains(v);
                    actual = t.contains(v);
                }
            }
            if (!expected.equals(actual)) {
                fail("step " + step + ": " + what + ": expected " + expected + ", got " + actual);
                return;
            }
            if (t.size() != ref.size()) {
                fail("step " + step + ": " + what + ": expected size " + ref.size() + ", got " + t.size());
                return;
            }
            if (step % 100 == 0) {
                List<Integer> values = new ArrayList<>(ref);
                if (!ordered(t.root) || !inorder(t.root).equals(values) || !t.toList().equals(values)) {
                    fail("step " + step + ": " + what + ": expected the values " + values + ", got the tree " + show(t));
                    return;
                }
                if (!ref.isEmpty() && (!ref.first().equals(t.min()) || !ref.last().equals(t.max()))) {
                    fail("step " + step + ": min() and max(): expected " + ref.first() + " and " + ref.last()
                         + ", got " + t.min() + " and " + t.max());
                    return;
                }
                if (t.height() != height(t.root)) {
                    fail("step " + step + ": height(): expected " + height(t.root) + ", got " + t.height());
                    return;
                }
            }
        }
        ok("20000 random add, remove and contains");
    }

    // ==== Part 2 ====

    static void entry() {
        TreeMap.Entry<String, Integer> a1 = new TreeMap.Entry<>("a", 1), a2 = new TreeMap.Entry<>("a", 2);
        TreeMap.Entry<String, Integer> b0 = new TreeMap.Entry<>("b", 0);
        check("(a=1).compareTo(b=0) < 0", true, a1.compareTo(b0) < 0);
        check("(b=0).compareTo(a=1) > 0", true, b0.compareTo(a1) > 0);
        check("(a=1).compareTo(a=2) == 0", 0, a1.compareTo(a2));
    }

    static void mapBasics() {
        TreeMap<String, Integer> m = new TreeMap<>();
        check("new TreeMap: size()", 0, m.size());
        check("get(\"cat\")", null, m.get("cat"));
        check("put(\"cat\", 1) returns", null, m.put("cat", 1));
        check("put(\"ant\", 2) returns", null, m.put("ant", 2));
        check("put(\"dog\", 3) returns", null, m.put("dog", 3));
        check("get(\"cat\")", 1, m.get("cat"));
        check("get(\"ant\")", 2, m.get("ant"));
        check("get(\"emu\")", null, m.get("emu"));
        check("containsKey(\"dog\")", true, m.containsKey("dog"));
        check("containsKey(\"emu\")", false, m.containsKey("emu"));
        check("size()", 3, m.size());
        check("put(\"cat\", 10) returns the old value", 1, m.put("cat", 10));
        check("get(\"cat\")", 10, m.get("cat"));
        check("size() is still", 3, m.size());
        check("keys()", List.of("ant", "cat", "dog"), m.keys());
        check("firstKey()", "ant", m.firstKey());
        check("lastKey()", "dog", m.lastKey());
        check("toString()", "{ant=2, cat=10, dog=3}", m.toString());
        check("remove(\"cat\") returns", 10, m.remove("cat"));
        check("remove(\"cat\") again returns", null, m.remove("cat"));
        check("get(\"cat\")", null, m.get("cat"));
        check("size()", 2, m.size());
        check("keys()", List.of("ant", "dog"), m.keys());
        checkThrows("put(null, 1)", IllegalArgumentException.class, () -> m.put(null, 1));
        checkThrows("put(\"emu\", null)", IllegalArgumentException.class, () -> m.put("emu", null));
        checkThrows("get(null)", IllegalArgumentException.class, () -> m.get(null));
        checkThrows("containsKey(null)", IllegalArgumentException.class, () -> m.containsKey(null));
        checkThrows("remove(null)", IllegalArgumentException.class, () -> m.remove(null));
        check("size() is still", 2, m.size());
        TreeMap<String, Integer> empty = new TreeMap<>();
        checkThrows("new TreeMap: firstKey()", NoSuchElementException.class, () -> empty.firstKey());
        checkThrows("lastKey()", NoSuchElementException.class, () -> empty.lastKey());
        check("keys()", List.of(), empty.keys());

        TreeMap<Integer, String> sorted = new TreeMap<>();
        for (int i = 0; i < 50; i++) sorted.put(i, "v" + i);
        check("put 0, 1, ..., 49 in order: height()", 49, sorted.height());
    }

    static void mapRandom() {
        Random rnd = new Random(102);
        TreeMap<String, Integer> m = new TreeMap<>();
        java.util.TreeMap<String, Integer> ref = new java.util.TreeMap<>();
        for (int step = 1; step <= 20_000; step++) {
            String key = "k" + rnd.nextInt(200);
            String what;
            Object expected, actual;
            switch (rnd.nextInt(4)) {
                case 0 -> {
                    int v = rnd.nextInt(10);
                    what = "put(\"" + key + "\", " + v + ")";
                    expected = ref.put(key, v);
                    actual = m.put(key, v);
                }
                case 1 -> {
                    what = "remove(\"" + key + "\")";
                    expected = ref.remove(key);
                    actual = m.remove(key);
                }
                case 2 -> {
                    what = "get(\"" + key + "\")";
                    expected = ref.get(key);
                    actual = m.get(key);
                }
                default -> {
                    what = "containsKey(\"" + key + "\")";
                    expected = ref.containsKey(key);
                    actual = m.containsKey(key);
                }
            }
            if (!Objects.equals(expected, actual)) {
                fail("step " + step + ": " + what + ": expected " + expected + ", got " + actual);
                return;
            }
            if (m.size() != ref.size()) {
                fail("step " + step + ": " + what + ": expected size " + ref.size() + ", got " + m.size());
                return;
            }
            if (step % 100 == 0 && !m.keys().equals(new ArrayList<>(ref.keySet()))) {
                fail("step " + step + ": keys(): expected " + ref.keySet() + ", got " + m.keys());
                return;
            }
        }
        ok("20000 random put, remove, get and containsKey, compared with java.util.TreeMap");
    }

    // ==== Part 3 ====

    static final List<Integer> EX = List.of(42, 21, 64, 10, 32, 54, 75, 28, 37, 50, 59, 26);

    static void floorCeiling() {
        BST<Integer> t = bst(EX);
        System.out.println("      add " + EX + ":\n      " + t);
        int[][] cases = {   // value, floor, ceiling; -1 for null
            {52, 50, 54}, {42, 42, 42}, {5, -1, 10}, {10, 10, 10}, {80, 75, -1},
            {75, 75, 75}, {27, 26, 28}, {38, 37, 42}, {41, 37, 42}, {43, 42, 50}, {60, 59, 64},
        };
        for (int[] c : cases) {
            check("floor(" + c[0] + ")", c[1] < 0 ? null : c[1], t.floor(c[0]));
            check("ceiling(" + c[0] + ")", c[2] < 0 ? null : c[2], t.ceiling(c[0]));
        }
        BST<Integer> empty = new BST<>();
        check("new BST: floor(1)", null, empty.floor(1));
        check("ceiling(1)", null, empty.ceiling(1));

        Random rnd = new Random(102);
        for (int round = 0; round < 200; round++) {
            BST<Integer> r = new BST<>();
            TreeSet<Integer> ref = new TreeSet<>();
            for (int i = rnd.nextInt(40); i > 0; i--) {
                int v = 2 * rnd.nextInt(50);    // even values: odd ones are never in the tree
                r.add(v);
                ref.add(v);
            }
            for (int v = -1; v <= 100; v++) {
                if (!Objects.equals(ref.floor(v), r.floor(v)) || !Objects.equals(ref.ceiling(v), r.ceiling(v))) {
                    fail(show(r) + ": floor(" + v + "), ceiling(" + v + "): expected " + ref.floor(v) + ", "
                         + ref.ceiling(v) + ", got " + r.floor(v) + ", " + r.ceiling(v));
                    return;
                }
            }
        }
        ok("200 random BSTs, every value from -1 to 100");
    }

    static void floorCeilingFast() {
        int n = 300_000;
        List<Integer> evens = new ArrayList<>();
        for (int v : shuffled(n, new Random(102))) evens.add(2 * v);
        BST<Integer> t = bst(evens);
        for (int v = 1; v < 2 * n; v += 14) {   // odd values: never in the tree
            Integer f = t.floor(v), c = t.ceiling(v);
            if (f == null || f != v - 1 || (v + 1 < 2 * n ? c == null || c != v + 1 : c != null)) {
                fail("BST of 0, 2, ..., " + (2 * n - 2) + ": floor(" + v + ") = " + f + ", ceiling(" + v + ") = " + c);
                return;
            }
        }
        ok("floor and ceiling, " + (n / 7) + " times each, on a random BST of " + n + " values");
    }

    static void floorCeilingKey() {
        TreeMap<String, Integer> m = new TreeMap<>();
        for (String k : List.of("dog", "cat", "emu", "ant")) m.put(k, k.length());
        check("TreeMap of ant, cat, dog, emu: floorKey(\"cow\")", "cat", m.floorKey("cow"));
        check("ceilingKey(\"cow\")", "dog", m.ceilingKey("cow"));
        check("floorKey(\"dog\")", "dog", m.floorKey("dog"));
        check("ceilingKey(\"dog\")", "dog", m.ceilingKey("dog"));
        check("floorKey(\"aardvark\")", null, m.floorKey("aardvark"));
        check("ceilingKey(\"fox\")", null, m.ceilingKey("fox"));
        checkThrows("floorKey(null)", IllegalArgumentException.class, () -> m.floorKey(null));
        checkThrows("ceilingKey(null)", IllegalArgumentException.class, () -> m.ceilingKey(null));

        Random rnd = new Random(102);
        TreeMap<Integer, Integer> r = new TreeMap<>();
        java.util.TreeMap<Integer, Integer> ref = new java.util.TreeMap<>();
        for (int step = 1; step <= 5000; step++) {
            int k = rnd.nextInt(400);
            if (rnd.nextInt(3) == 0) {
                r.remove(k);
                ref.remove(k);
            } else {
                r.put(k, step);
                ref.put(k, step);
            }
            int q = rnd.nextInt(420) - 10;
            if (!Objects.equals(ref.floorKey(q), r.floorKey(q)) || !Objects.equals(ref.ceilingKey(q), r.ceilingKey(q))) {
                fail("step " + step + ": floorKey(" + q + "), ceilingKey(" + q + "): expected " + ref.floorKey(q) + ", "
                     + ref.ceilingKey(q) + ", got " + r.floorKey(q) + ", " + r.ceilingKey(q));
                return;
            }
        }
        ok("5000 random put and remove, each followed by floorKey and ceilingKey, compared with java.util.TreeMap");
    }

    // ==== Part 4 ====

    static void rebalance() {
        for (int n = 0; n <= 130; n++) {
            BST<Integer> t = bst(range(n));
            t.rebalance();
            int expected = n == 0 ? -1 : floorLog2(n);
            if (height(t.root) != expected || !inorder(t.root).equals(range(n)) || t.size() != n) {
                fail("add 0, 1, ..., " + (n - 1) + " in order, then rebalance(): expected height " + expected
                     + " and the same values, got " + show(t) + ", size " + t.size());
                return;
            }
        }
        ok("add 0, 1, ..., n - 1 in order, then rebalance(): height log2(n), for n up to 130");
        BST<Integer> seven = bst(range(7));
        seven.rebalance();
        check("add 0, 1, ..., 6 in order, then rebalance()", "3(1(0, 2), 5(4, 6))", seven.toString());

        Random rnd = new Random(102);
        for (int round = 0; round < 100; round++) {
            int n = 1 + rnd.nextInt(500);
            BST<Integer> t = bst(shuffled(n, rnd));
            t.rebalance();
            if (height(t.root) != floorLog2(n) || !inorder(t.root).equals(range(n))) {
                fail("a random BST of " + n + " values, then rebalance(): expected height " + floorLog2(n)
                     + ", got " + height(t.root));
                return;
            }
            for (int v = 0; v < n; v += 2) t.remove(v);
            t.add(-1);
            List<Integer> expected = new ArrayList<>();
            expected.add(-1);
            for (int v = 1; v < n; v += 2) expected.add(v);
            if (!ordered(t.root) || !inorder(t.root).equals(expected) || t.size() != expected.size()) {
                fail("a random BST of " + n + " values, rebalance(), then remove the even values and add -1: got "
                     + show(t) + ", size " + t.size());
                return;
            }
        }
        ok("100 random BSTs: rebalance(), then remove and add still work");

        TreeMap<Integer, String> m = new TreeMap<>();
        for (int i = 0; i < 1000; i++) m.put(i, "v" + i);
        m.rebalance();
        check("TreeMap: put 0, 1, ..., 999 in order, rebalance(): height()", 9, m.height());
        check("get(500)", "v500", m.get(500));
        check("put(500, \"x\") returns", "v500", m.put(500, "x"));
        check("size()", 1000, m.size());
    }

    // counts its calls to compareTo
    static class Counted implements Comparable<Counted> {
        static long compares = 0;
        final int value;

        Counted(int value) { this.value = value; }

        public int compareTo(Counted other) {
            compares++;
            return Integer.compare(value, other.value);
        }
    }

    static void rebalanceCost() {
        int n = 10_000;
        BST<Counted> t = new BST<>();
        for (int v : shuffled(n, new Random(102))) t.add(new Counted(v));
        Counted.compares = 0;
        t.rebalance();
        long compares = Counted.compares;
        if (compares > n) fail("rebalance() of " + n + " values: " + compares + " calls to compareTo; the values are already in order");
        else ok("rebalance() of " + n + " values: " + compares + " calls to compareTo");

        int big = 300_000;
        BST<Integer> b = bst(shuffled(big, new Random(102)));
        for (int i = 0; i < 3; i++) b.rebalance();
        check("rebalance() 3 times, " + big + " values: height", floorLog2(big), height(b.root));
    }

    // ==== Bonus ====

    static boolean balancedEnough(BTNode<Integer> root, int size) {
        return height(root) <= 2 * BST.log2(size + 1);
    }

    static void autoSorted() {
        BST<Integer> t = new BST<>(true);
        for (int i = 0; i < 20_000; i++) {
            t.add(i);
            if (i % 100 == 0 && !balancedEnough(t.root, t.size())) {
                fail("new BST(true), add 0, 1, ..., " + i + " in order: height " + height(t.root)
                     + ", more than 2 log2(size + 1) = " + 2 * BST.log2(t.size() + 1));
                return;
            }
        }
        check("new BST(true), add 0, 1, ..., 19999 in order: the values", range(20_000), inorder(t.root));
        ok("height at most 2 log2(size + 1) all along: " + height(t.root) + " at the end");
        BST<Integer> plain = bst(range(100));
        check("new BST(), add 0, 1, ..., 99 in order: no rebalancing, height()", 99, plain.height());
    }

    static void autoRandom() {
        Random rnd = new Random(102);
        BST<Integer> t = new BST<>(true);
        TreeSet<Integer> ref = new TreeSet<>();
        for (int step = 1; step <= 20_000; step++) {
            int v = rnd.nextInt(2000);
            if (rnd.nextInt(3) == 0) {
                t.remove(v);
                ref.remove(v);
            } else {
                t.add(v);
                ref.add(v);
            }
            if (step % 200 == 0 && (!inorder(t.root).equals(new ArrayList<>(ref)) || t.size() != ref.size())) {
                fail("new BST(true), step " + step + ": the values are wrong, or size() is");
                return;
            }
        }
        ok("new BST(true): 20000 random add and remove");
        TreeMap<Integer, Integer> m = new TreeMap<>(true);
        for (int i = 0; i < 20_000; i++) m.put(i, i);
        check("new TreeMap(true), put 0, 1, ..., 19999 in order: height at most 2 log2(size + 1)",
              true, m.height() <= 2 * BST.log2(m.size() + 1));
    }

    public static void main(String[] args) {
        boolean bonus = args.length > 0 && args[0].equals("bonus");

        run("Part 1: add", Test::add);
        run("Part 1: find and contains", Test::find);
        run("Part 1: remove", Test::remove);
        run("Part 1: min, max, height, toList", Test::minMaxHeight);
        run("Part 1: random", Test::randomOps);
        run("Part 2: Entry", Test::entry);
        run("Part 2: TreeMap", Test::mapBasics);
        run("Part 2: random", Test::mapRandom);
        run("Part 3: floor and ceiling", Test::floorCeiling);
        run("Part 3: floor and ceiling, cost", Test::floorCeilingFast);
        run("Part 3: floorKey and ceilingKey", Test::floorCeilingKey);
        run("Part 4: rebalance", Test::rebalance);
        run("Part 4: rebalance, cost", Test::rebalanceCost);
        if (bonus) {
            run("Bonus: adding in order", Test::autoSorted);
            run("Bonus: random", Test::autoRandom);
        }

        System.out.println(failures == 0 ? "\nall tests passed" : "\n" + failures + " failed");
    }
}
