import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

/*  Parts 3 and 4, and the bonus: BFS and DFS, for any representation.
 *  Use only the methods of Graph: then every representation works.
 */
public class Search {

    // TODO Part 3, with BFS
    // the length of a shortest path from source to every node: dist[v], or -1 if there is no path
    public static int[] distances(Graph g, int source) {
        throw new UnsupportedOperationException("Search.distances");
    }

    // TODO Part 3, with BFS
    // a shortest path from `from` to `to`, both included, or null if there is no path
    public static List<Integer> shortestPath(Graph g, int from, int to) {
        throw new UnsupportedOperationException("Search.shortestPath");
    }

    // TODO Part 4, with DFS
    // component[v], for every node v: the components are numbered 0, 1, 2, ...
    // in the order of their smallest node, so component[0] is 0
    public static int[] components(Graph g) {
        throw new UnsupportedOperationException("Search.components");
    }

    // TODO bonus
    // is the component number c a tree? component is the array returned by components(g)
    public static boolean isTree(Graph g, int[] component, int c) {
        throw new UnsupportedOperationException("Search.isTree");
    }
}
