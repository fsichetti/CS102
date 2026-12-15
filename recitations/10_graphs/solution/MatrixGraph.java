import java.util.ArrayList;
import java.util.List;

/*  Part 2: an adjacency matrix. */
public class MatrixGraph implements Graph {
    private final boolean[][] adj;     // adj[u][v]: is there an edge u-v?
    private int edges;                 // the number of edges

    public MatrixGraph(int n) {
        adj = new boolean[n][n];
    }

    public int nodeCount() {
        return adj.length;
    }

    public int edgeCount() {
        return edges;
    }

    public boolean addEdge(int u, int v) {
        if (u == v) throw new IllegalArgumentException("no edge from a node to itself: " + u);
        if (adj[u][v]) return false;
        adj[u][v] = true;
        adj[v][u] = true;
        edges++;
        return true;
    }

    public boolean hasEdge(int u, int v) {
        return adj[u][v];
    }

    public List<Integer> neighbors(int v) {
        List<Integer> result = new ArrayList<>();
        for (int u = 0; u < adj.length; u++) if (adj[v][u]) result.add(u);
        return result;
    }

    public int degree(int v) {
        int count = 0;
        for (int u = 0; u < adj.length; u++) if (adj[v][u]) count++;
        return count;
    }
}
