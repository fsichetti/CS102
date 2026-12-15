import java.util.List;

/*  An undirected, unweighted graph. Its nodes are 0, 1, ..., n - 1, fixed when it is created.
 *  No edge from a node to itself, and at most one edge between two nodes.
 *  Every method may assume that the numbers it receives are nodes.
 *  Every representation implements this interface. Do not modify.
 */
public interface Graph {
    // the number of nodes
    int nodeCount();

    // the number of edges
    int edgeCount();

    // adds the edge u-v, if it is not in the graph yet; returns whether it was added
    // throws IllegalArgumentException if u == v
    boolean addEdge(int u, int v);

    // is there an edge u-v? false if u == v
    boolean hasEdge(int u, int v);

    // the neighbors of v, in any order; changing the list returned must not change the graph
    List<Integer> neighbors(int v);

    // the number of neighbors of v
    int degree(int v);
}
