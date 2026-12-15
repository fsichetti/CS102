import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*  Part 1: adjacency lists. */
public class ListGraph implements Graph {
    private final List<List<Integer>> adj;     // adj.get(v): the neighbors of v
    private int edges;                         // the number of edges

    public ListGraph(int n) {
        adj = new ArrayList<>(n);
        for (int v = 0; v < n; v++) adj.add(new ArrayList<>());
    }

    public int nodeCount() {
        return adj.size();
    }

    public int edgeCount() {
        return edges;
    }

    public boolean addEdge(int u, int v) {
        if (u == v) throw new IllegalArgumentException("no edge from a node to itself: " + u);
        if (hasEdge(u, v)) return false;
        adj.get(u).add(v);
        adj.get(v).add(u);
        edges++;
        return true;
    }

    public boolean hasEdge(int u, int v) {
        // search the shorter list
        return degree(u) <= degree(v) ? adj.get(u).contains(v) : adj.get(v).contains(u);
    }

    public List<Integer> neighbors(int v) {
        return Collections.unmodifiableList(adj.get(v));
    }

    public int degree(int v) {
        return adj.get(v).size();
    }
}
