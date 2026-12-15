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

    // Part 3, with BFS
    // the length of a shortest path from source to every node: dist[v], or -1 if there is no path
    public static int[] distances(Graph g, int source) {
        int[] dist = new int[g.nodeCount()];
        Arrays.fill(dist, -1);
        dist[source] = 0;
        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(source);
        while (!queue.isEmpty()) {
            int v = queue.remove();
            for (int u : g.neighbors(v)) {
                if (dist[u] == -1) {
                    dist[u] = dist[v] + 1;
                    queue.add(u);
                }
            }
        }
        return dist;
    }

    // Part 3, with BFS
    // a shortest path from `from` to `to`, both included, or null if there is no path
    public static List<Integer> shortestPath(Graph g, int from, int to) {
        int[] parent = new int[g.nodeCount()];      // parent[v]: the node from which BFS reached v, -1 if not reached
        Arrays.fill(parent, -1);
        parent[from] = from;
        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(from);
        while (!queue.isEmpty() && parent[to] == -1) {
            int v = queue.remove();
            for (int u : g.neighbors(v)) {
                if (parent[u] == -1) {
                    parent[u] = v;
                    queue.add(u);
                }
            }
        }
        if (parent[to] == -1) return null;
        List<Integer> path = new ArrayList<>();
        for (int v = to; v != from; v = parent[v]) path.add(v);
        path.add(from);
        Collections.reverse(path);
        return path;
    }

    // Part 4, with DFS
    // component[v], for every node v: the components are numbered 0, 1, 2, ...
    // in the order of their smallest node, so component[0] is 0
    public static int[] components(Graph g) {
        int[] component = new int[g.nodeCount()];
        Arrays.fill(component, -1);
        int count = 0;
        for (int v = 0; v < g.nodeCount(); v++) {
            if (component[v] == -1) {
                dfs(g, v, count, component);
                count++;
            }
        }
        return component;
    }

    // gives the number id to every node reachable from v that has no component yet
    private static void dfs(Graph g, int v, int id, int[] component) {
        component[v] = id;
        for (int u : g.neighbors(v)) {
            if (component[u] == -1) dfs(g, u, id, component);
        }
    }

    // Bonus
    // is the component number c a tree? component is the array returned by components(g)
    public static boolean isTree(Graph g, int[] component, int c) {
        int nodes = 0, degrees = 0;
        for (int v = 0; v < g.nodeCount(); v++) {
            if (component[v] == c) {
                nodes++;
                degrees += g.degree(v);
            }
        }
        return degrees / 2 == nodes - 1;     // every edge counted twice, once from each end
    }
}
