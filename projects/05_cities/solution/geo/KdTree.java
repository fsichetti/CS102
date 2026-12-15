package geo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

// Parts 1 to 3: a k-d tree, mapping points in 3 dimensions to values. Built once, balanced, from
// all its points; the same point may appear several times, with different values.
//
// The ordering property: a node at depth d compares points by their coordinate number d % 3, its
// axis: x at depth 0, y at depth 1, z at depth 2, x again at depth 3, and so on. Every point in its left subtree has a coordinate on that axis <= the node's; every point
// in its right subtree has one >= the node's.
public class KdTree<V> {

    // Given: a node. id tells apart nodes with the same point: no two nodes have the same id.
    private class Node {
        final Point3d point;
        final V value;
        final int id;
        Node left, right;

        Node(Point3d point, V value) {
            this.point = point;
            this.value = value;
            this.id = nextId++;
        }
    }

    private Node root;
    private int size;
    private int nextId;                 // the id of the next node created
    private long visited;               // the nodes visited by the last query

    // Given
    public int size() { return size; }

    // Given: the number of nodes visited by the last call of withinDistance, nearest or kNearest.
    public long visited() { return visited; }

    // ---------------------------------------------------------------------------------------------
    // Part 1

    // A balanced tree, of height floor(log2(N)): points.get(i) is mapped to values.get(i).
    // Does not modify points nor values. IllegalArgumentException if the two lists have different sizes.
    public KdTree(List<Point3d> points, List<V> values) {
        if (points.size() != values.size()) throw new IllegalArgumentException("different numbers of points and values");
        List<Node> nodes = new ArrayList<>();
        for (int i = 0; i < points.size(); i++) nodes.add(new Node(points.get(i), values.get(i)));
        size = nodes.size();
        root = build(nodes, 0, nodes.size(), 0);
    }

    // a balanced tree, at depth depth, of the nodes from position lo (included) to hi (excluded)
    private Node build(List<Node> nodes, int lo, int hi, int depth) {
        if (lo >= hi) return null;
        nodes.subList(lo, hi).sort(byAxis(depth % 3));
        int mid = (lo + hi) / 2;
        Node node = nodes.get(mid);
        node.left = build(nodes, lo, mid, depth + 1);
        node.right = build(nodes, mid + 1, hi, depth + 1);
        return node;
    }

    // Given: compares nodes by their coordinate number axis.
    private Comparator<Node> byAxis(int axis) {
        return new Comparator<Node>() {
            @Override
            public int compare(Node a, Node b) { return Double.compare(a.point.coord(axis), b.point.coord(axis)); }
        };
    }

    // The height of the tree: -1 if it is empty, 0 if it has a single node.
    public int height() { return height(root); }

    private int height(Node node) {
        if (node == null) return -1;
        return 1 + Math.max(height(node.left), height(node.right));
    }

    // ---------------------------------------------------------------------------------------------
    // Part 2

    // The values of every point at distance <= r from q, in any order.
    // IllegalArgumentException if r < 0.
    public List<V> withinDistance(Point3d q, double r) {
        if (r < 0) throw new IllegalArgumentException("negative distance: " + r);
        visited = 0;
        List<V> out = new ArrayList<>();
        within(root, 0, q, r, out);
        return out;
    }

    private void within(Node node, int depth, Point3d q, double r, List<V> out) {
        if (node == null) return;
        visited++;
        if (node.point.distance(q) <= r) out.add(node.value);
        int axis = depth % 3;
        double diff = q.coord(axis) - node.point.coord(axis);
        if (diff <= r) within(node.left, depth + 1, q, r, out);     // left: coordinates <= the node's
        if (-diff <= r) within(node.right, depth + 1, q, r, out);   // right: coordinates >= the node's
    }

    // ---------------------------------------------------------------------------------------------
    // Part 3

    private Node best;                  // the closest node found so far by nearest
    private double bestDistance;        // its distance from the query

    // The value of the point closest to q, null if the tree is empty. If several points are at the
    // same, smallest distance, the value of any of them.
    public V nearest(Point3d q) {
        visited = 0;
        best = null;
        bestDistance = Double.POSITIVE_INFINITY;
        nearest(root, 0, q);
        return best == null ? null : best.value;
    }

    private void nearest(Node node, int depth, Point3d q) {
        if (node == null) return;
        visited++;
        double d = node.point.distance(q);
        if (d < bestDistance) {
            best = node;
            bestDistance = d;
        }
        int axis = depth % 3;
        double diff = q.coord(axis) - node.point.coord(axis);
        Node near = diff < 0 ? node.left : node.right;
        Node far = diff < 0 ? node.right : node.left;
        nearest(near, depth + 1, q);
        if (Math.abs(diff) < bestDistance) nearest(far, depth + 1, q);    // could the far side be closer?
    }

    // The values of the n points closest to q, closest first: all of them, if the tree has fewer
    // than n. Points at the same distance from q are in any order.
    // IllegalArgumentException if n < 0.
    public List<V> kNearest(Point3d q, int n) {
        if (n < 0) throw new IllegalArgumentException("negative n: " + n);
        visited = 0;
        TreeSet<Node> closest = new TreeSet<>(byDistanceTo(q));
        if (n > 0) kNearest(root, 0, q, n, closest);
        List<V> out = new ArrayList<>();
        for (Node node : closest) out.add(node.value);
        return out;
    }

    private void kNearest(Node node, int depth, Point3d q, int n, TreeSet<Node> closest) {
        if (node == null) return;
        visited++;
        closest.add(node);
        if (closest.size() > n) closest.pollLast();             // keep only the n closest
        int axis = depth % 3;
        double diff = q.coord(axis) - node.point.coord(axis);
        Node near = diff < 0 ? node.left : node.right;
        Node far = diff < 0 ? node.right : node.left;
        kNearest(near, depth + 1, q, n, closest);
        if (closest.size() < n || Math.abs(diff) < closest.last().point.distance(q))
            kNearest(far, depth + 1, q, n, closest);
    }

    // Given: compares nodes by their distance from q; nodes at the same distance, by id.
    private Comparator<Node> byDistanceTo(Point3d q) {
        return new Comparator<Node>() {
            @Override
            public int compare(Node a, Node b) {
                int c = Double.compare(a.point.distance(q), b.point.distance(q));
                return c != 0 ? c : Integer.compare(a.id, b.id);
            }
        };
    }

    // ---------------------------------------------------------------------------------------------

    // Given: the tree written as node(left, right), with the value of each node.
    @Override
    public String toString() { return shape(root); }

    private String shape(Node node) {
        if (node == null) return "";
        if (node.left == null && node.right == null) return "" + node.value;
        return node.value + "(" + shape(node.left) + ", " + shape(node.right) + ")";
    }
}
