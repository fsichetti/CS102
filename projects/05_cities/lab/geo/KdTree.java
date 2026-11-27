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
    private int size;                   // the constructor sets it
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
        // TODO Part 1: see the instructions for the exact rule; byAxis, below, is given for sorting.
    }

    // Given: compares nodes by their coordinate number axis.
    private Comparator<Node> byAxis(int axis) {
        return new Comparator<Node>() {
            @Override
            public int compare(Node a, Node b) { return Double.compare(a.point.coord(axis), b.point.coord(axis)); }
        };
    }

    // The height of the tree: -1 if it is empty, 0 if it has a single node.
    public int height() {
        // TODO Part 1
        return 0;
    }

    // ---------------------------------------------------------------------------------------------
    // Part 2

    // The values of every point at distance <= r from q, in any order.
    // IllegalArgumentException if r < 0.
    public List<V> withinDistance(Point3d q, double r) {
        // TODO Part 2: set visited to 0 first; add 1 to it for every node the search looks at.
        return new ArrayList<>();
    }

    // ---------------------------------------------------------------------------------------------
    // Part 3

    // The value of the point closest to q, null if the tree is empty. If several points are at the
    // same, smallest distance, the value of any of them.
    public V nearest(Point3d q) {
        // TODO Part 3: set visited to 0 first; add 1 to it for every node the search looks at.
        return null;
    }

    // The values of the n points closest to q, closest first: all of them, if the tree has fewer
    // than n. Points at the same distance from q are in any order.
    // IllegalArgumentException if n < 0.
    public List<V> kNearest(Point3d q, int n) {
        // TODO Part 3: set visited to 0 first; add 1 to it for every node the search looks at.
        // Keep the closest nodes found so far in a TreeSet<Node>, ordered by byDistanceTo(q), below.
        return new ArrayList<>();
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
