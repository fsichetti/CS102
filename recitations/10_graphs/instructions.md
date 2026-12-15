# Graphs Lab

In this lab you build a graph of the airports of the world, with an edge between two airports when there is a direct flight between them. You write two representations of a graph behind one interface, then BFS and DFS once for both, and use them to plan trips.

1. Adjacency lists.
2. An adjacency matrix.
3. BFS: distances and shortest paths.
4. DFS: connected components.
5. Flights.
6. (bonus) An edge list, and components that are trees.

## The files

| | |
|---|---|
| `Graph.java` | the interface every representation implements. Do not modify |
| `ListGraph.java` | Part 1 |
| `MatrixGraph.java` | Part 2 |
| `Search.java` | Parts 3 and 4, and the bonus |
| `Flights.java` | Part 5: loads the data into a graph, and answers your queries |
| `EdgeListGraph.java` | bonus |
| `Test.java` | the tests |
| `data/airports.tsv`, `data/routes.tsv` | the airports, and the routes between them |

Compile and run everything from the folder containing `Test.java`:

```
javac *.java
java Test
java Flights
```

Everything compiles before you write anything: `Test` reports the methods you have not written yet.
The tests are grouped by part. A group that throws an exception, or runs for more than 5 seconds, fails, and `Test` moves on to the next group.
`java Test bonus` also tests the bonus.

## The data

The routes come from [OpenFlights](https://openflights.org/data), as of 2014: some have closed since, and some are missing.
They have been cleaned up: only direct routes, and only routes flown in both directions, so a route is an undirected edge. That leaves 3111 airports and 17942 routes.

Each airport has a code of three letters, as on a boarding pass: `JFK`, `LGA`, `EWR` for New York.
In the graph, the airports are the numbers `0` to `3110`, in the alphabetical order of their codes. `Flights` converts between the codes and the numbers for you.

## The `Graph` interface

A `Graph` is undirected and unweighted. Its nodes are the numbers `0` to `n - 1`, where `n` is fixed when the graph is created.
There is no edge from a node to itself, and at most one edge between two nodes.

| method | |
|---|---|
| `nodeCount()` | the number of nodes, `n` |
| `edgeCount()` | the number of edges, `m` |
| `addEdge(u, v)` | adds the edge `u-v`, if it is not in the graph yet; returns whether it was added |
| `hasEdge(u, v)` | whether there is an edge `u-v`; `false` if `u == v` |
| `neighbors(v)` | the neighbors of `v`, in any order |
| `degree(v)` | the number of neighbors of `v` |

`addEdge(u, v)` and `addEdge(v, u)` add the same edge, and `hasEdge(u, v)` and `hasEdge(v, u)` always agree.
`addEdge(v, v)` throws an `IllegalArgumentException`. Every method may assume that the numbers it receives are nodes.

The caller of `neighbors(v)` may change the list it receives, and that must not change the graph. Return a new list, or a read-only view of a list of the graph, which `Collections.unmodifiableList(list)` gives you in `O(1)`.

A graph of 5 nodes after `addEdge(0, 1)`, `addEdge(2, 0)`, `addEdge(1, 2)`, `addEdge(3, 2)`, in the three representations of this lab:

```
adjacency lists      adjacency matrix        edge list

                        0 1 2 3 4
0: [1, 2]            0  0 1 1 0 0            {0, 1}
1: [0, 2]            1  1 0 1 0 0            {2, 0}
2: [0, 1, 3]         2  1 1 0 1 0            {1, 2}
3: [2]               3  0 0 1 0 0            {3, 2}
4: []                4  0 0 0 0 0
```

In each class, the fields and the constructor are given: they fix the representation. Do not add fields. Write the six methods of the interface.

## Part 1: adjacency lists

In `ListGraph`, `adj.get(v)` is the list of the neighbors of `v`, in any order. The field `edges` counts the edges: keep it up to date.
Every edge `u-v` is in two lists: `v` is in the list of `u`, and `u` is in the list of `v`.

- There is no field for `n`. Where is it?
- What is the sum of the lengths of all the lists?
- `hasEdge(u, v)` can search the list of `u` or the list of `v`. Which one should it search?
- `neighbors(v)` can return a new list or a read-only view. What does each one cost?

## Part 2: an adjacency matrix

In `MatrixGraph`, `adj[u][v]` is `true` if there is an edge `u-v`. The field `edges` counts the edges.

- The matrix is symmetric: `adj[u][v] == adj[v][u]`. Could you store only half of it? What would `hasEdge` look like then?
- The flight graph has 3111 nodes and 17942 edges. How many cells does its matrix have? How many of them are `true`?
- Fill in the cost of each method, as a function of `n`, `m` and the degree `d` of the node:

| | `ListGraph` | `MatrixGraph` |
|---|---|---|
| `addEdge` | | |
| `hasEdge` | | |
| `neighbors` | | |
| `degree` | | |
| memory | | |

## Part 3: BFS

`Search` has static methods that work on any `Graph`, through the methods of the interface only. Write them once: the tests run them on a graph of their own, and then on each of your classes.

- **`distances(g, source)`**: an array with, for every node `v`, the length of a shortest path from `source` to `v`, or `-1` if there is no path. An `ArrayDeque` is a good `Queue`. The array of distances can also record which nodes have been reached: no separate `visited` array is needed.
- **`shortestPath(g, from, to)`**: the nodes of a shortest path from `from` to `to`, both included, or `null` if there is no path. Record the **parent** of every node, the node from which BFS reached it. Then rebuild the path backwards, from `to`, following the parents. `shortestPath(g, v, v)` is `[v]`.

With the edges `0-1`, `1-2`, `2-0`, `5-3`, `4-5` on 7 nodes:

```
distances(g, 4)          [-1, -1, -1, 2, 0, 1, -1]
shortestPath(g, 3, 4)    [3, 5, 4]
shortestPath(g, 0, 4)    null
```

- Why does BFS find shortest paths?
- `shortestPath` can stop before the queue is empty. When?
- What do your methods cost, with `ListGraph`? With `MatrixGraph`?

## Part 4: DFS

- **`components(g)`**: an array with, for every node, the number of its component. The components are numbered `0, 1, 2, ...` in the order of their smallest node, so the node `0` is always in component `0`. Go through the nodes in order, and start a DFS from each node that has no component yet. Use a recursive helper method.

On the same graph:

```
components(g)            [0, 0, 0, 1, 1, 1, 2]
```

- `components` could use BFS instead of DFS. What would change?
- How many components does a graph with `n` nodes and no edges have? Can a graph with `n` nodes and `n - 1` edges have more than one?

## Part 5: Flights

In `Flights`, write:

- **`mostDestinations(g)`**: the node with the most neighbors. If several nodes have the most, the one with the smallest number: in the flight graph, the airport whose code comes first in alphabetical order.
- **`farthest(g, from)`**: the nodes at the largest distance from `from`, in increasing order. Use `Search.distances`.

Then run `Flights`. It loads the data into a `ListGraph`, prints a summary of the graph, and then answers queries, one per line, until an empty line:

| query | |
|---|---|
| `JFK` | the airport `JFK`: its destinations, how many airports are 1, 2, 3, ... flights away, and the farthest ones |
| `JFK NOU` | an itinerary from `JFK` to `NOU` with the fewest flights |
| `rome` | the airports of the cities whose name contains `rome` |
| `extremes` | a BFS from every airport: the two airports farthest apart, and the most central airport |

`java Flights matrix` loads the data into a `MatrixGraph` instead. Every query works with both, since `Flights` only uses the methods of `Graph`.

- From `JFK`, how many airports can you reach with at most 2 flights? Which airport is the farthest?
- Find the airports of your home city. How many flights does it take to get there from New York?
- Some airports cannot be reached from `JFK` at all. Where are they?
- `JFK NOU` takes 2 flights. Is there only one itinerary with 2 flights? Which one does your `shortestPath` choose, and why that one?
- Run `extremes` with both. `ListGraph` takes about a second; `MatrixGraph` takes about a minute. Explain the difference: how many times does `extremes` run a BFS, and what does one BFS cost?
- On which kind of graph would `MatrixGraph` be the better choice?

## Bonus: an edge list, and trees

**An edge list.** In `EdgeListGraph`, `edges` holds every edge once, as an array `{u, v}`: the edge `0-2` is stored as `{0, 2}` or as `{2, 0}`, depending on how it was added. There is no counter: the number of edges is the size of the list.
`java Flights edges` uses it.

- Which methods look at every edge?
- Do not run `extremes` with `EdgeListGraph`. About how long would it take, compared with `MatrixGraph`?

**Trees.** A **tree** is a connected graph with no cycles: one with `k` nodes has `k - 1` edges. In `Search`, write **`isTree(g, component, c)`**: whether the component number `c` is a tree, where `component` is the array returned by `components(g)`.
Count the nodes of the component, and its edges: the sum of the degrees of its nodes counts every edge twice.
The summary of `Flights` then says which of the small components are trees.

- A connected graph with `k` nodes and `k - 1` edges has no cycle. Why?
- An airline network with one hub, and flights from the hub only, is a **star**. Is it a tree?

## What to submit

Upload the whole lab folder to Brightspace, with `ListGraph.java`, `MatrixGraph.java`, `Search.java` and `Flights.java` completed.
Include `EdgeListGraph.java` if you did the bonus.
