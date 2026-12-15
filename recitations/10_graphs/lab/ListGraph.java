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

    // TODO Part 1
    public int nodeCount() {
        throw new UnsupportedOperationException("ListGraph.nodeCount");
    }

    // TODO Part 1
    public int edgeCount() {
        throw new UnsupportedOperationException("ListGraph.edgeCount");
    }

    // TODO Part 1
    public boolean addEdge(int u, int v) {
        throw new UnsupportedOperationException("ListGraph.addEdge");
    }

    // TODO Part 1
    public boolean hasEdge(int u, int v) {
        throw new UnsupportedOperationException("ListGraph.hasEdge");
    }

    // TODO Part 1
    public List<Integer> neighbors(int v) {
        throw new UnsupportedOperationException("ListGraph.neighbors");
    }

    // TODO Part 1
    public int degree(int v) {
        throw new UnsupportedOperationException("ListGraph.degree");
    }
}
