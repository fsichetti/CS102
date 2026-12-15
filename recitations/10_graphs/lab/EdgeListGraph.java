import java.util.ArrayList;
import java.util.List;

/*  Bonus: an edge list. */
public class EdgeListGraph implements Graph {
    private final int n;                                     // the number of nodes
    private final List<int[]> edges = new ArrayList<>();     // every edge once, as {u, v}

    public EdgeListGraph(int n) {
        this.n = n;
    }

    // TODO bonus
    public int nodeCount() {
        throw new UnsupportedOperationException("EdgeListGraph.nodeCount");
    }

    // TODO bonus
    public int edgeCount() {
        throw new UnsupportedOperationException("EdgeListGraph.edgeCount");
    }

    // TODO bonus
    public boolean addEdge(int u, int v) {
        throw new UnsupportedOperationException("EdgeListGraph.addEdge");
    }

    // TODO bonus
    public boolean hasEdge(int u, int v) {
        throw new UnsupportedOperationException("EdgeListGraph.hasEdge");
    }

    // TODO bonus
    public List<Integer> neighbors(int v) {
        throw new UnsupportedOperationException("EdgeListGraph.neighbors");
    }

    // TODO bonus
    public int degree(int v) {
        throw new UnsupportedOperationException("EdgeListGraph.degree");
    }
}
