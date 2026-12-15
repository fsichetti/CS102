import java.util.ArrayList;
import java.util.List;

/*  Part 2: an adjacency matrix. */
public class MatrixGraph implements Graph {
    private final boolean[][] adj;     // adj[u][v]: is there an edge u-v?
    private int edges;                 // the number of edges

    public MatrixGraph(int n) {
        adj = new boolean[n][n];
    }

    // TODO Part 2
    public int nodeCount() {
        throw new UnsupportedOperationException("MatrixGraph.nodeCount");
    }

    // TODO Part 2
    public int edgeCount() {
        throw new UnsupportedOperationException("MatrixGraph.edgeCount");
    }

    // TODO Part 2
    public boolean addEdge(int u, int v) {
        throw new UnsupportedOperationException("MatrixGraph.addEdge");
    }

    // TODO Part 2
    public boolean hasEdge(int u, int v) {
        throw new UnsupportedOperationException("MatrixGraph.hasEdge");
    }

    // TODO Part 2
    public List<Integer> neighbors(int v) {
        throw new UnsupportedOperationException("MatrixGraph.neighbors");
    }

    // TODO Part 2
    public int degree(int v) {
        throw new UnsupportedOperationException("MatrixGraph.degree");
    }
}
