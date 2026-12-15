import java.util.ArrayList;
import java.util.List;

/*  Bonus: an edge list. */
public class EdgeListGraph implements Graph {
    private final int n;                                     // the number of nodes
    private final List<int[]> edges = new ArrayList<>();     // every edge once, as {u, v}

    public EdgeListGraph(int n) {
        this.n = n;
    }

    public int nodeCount() {
        return n;
    }

    public int edgeCount() {
        return edges.size();
    }

    public boolean addEdge(int u, int v) {
        if (u == v) throw new IllegalArgumentException("no edge from a node to itself: " + u);
        if (hasEdge(u, v)) return false;
        edges.add(new int[] {u, v});
        return true;
    }

    public boolean hasEdge(int u, int v) {
        for (int[] e : edges)
            if ((e[0] == u && e[1] == v) || (e[0] == v && e[1] == u)) return true;
        return false;
    }

    public List<Integer> neighbors(int v) {
        List<Integer> result = new ArrayList<>();
        for (int[] e : edges) {
            if (e[0] == v) result.add(e[1]);
            else if (e[1] == v) result.add(e[0]);
        }
        return result;
    }

    public int degree(int v) {
        int count = 0;
        for (int[] e : edges) if (e[0] == v || e[1] == v) count++;
        return count;
    }
}
