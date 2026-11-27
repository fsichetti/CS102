# Nearest City

In this assignment you write a **k-d tree**, a data structure for points in k dimensions, 3 in this case, and use it to efficiently answer distance queries on a global city dataset.

A k-d tree is a BST that compares a different coordinate at each level. Searching it combines two ideas. Like the range query on a BST, a search skips the subtrees that cannot contain an answer. Like backtracking, the nearest-neighbor search tries the most promising subtree first, and comes back to the other one only if it could still hold something closer than the best point found so far.

The scaffold compiles as given, but tests fail until you fill in the `TODO`s.
You should submit the whole lab folder, so it's easier to test on our end.

## Checklist

For each item, the test section in brackets checks that functionality. Everything is in `geo/KdTree.java`.

**Part 1: building the tree** [`build`]

- [ ] The constructor: a balanced tree, built from all the points at once.
- [ ] `height()`.

**Part 2: range search** [`within`]

- [ ] `withinDistance(q, r)`: every point at distance `<= r` from `q`.

**Part 3: nearest neighbors** [`nearest`]

- [ ] `nearest(q)`: the point closest to `q`.
- [ ] `kNearest(q, n)`: the `n` points closest to `q`, closest first.

## Rules

- The tree is made of `Node`s. The only other collections allowed in `KdTree` are the `List` of nodes used by the constructor, the `List`s returned by `withinDistance` and `kNearest`, and the `TreeSet` used by `kNearest`.
- `withinDistance`, `nearest` and `kNearest` search the tree: they never look at every node unless they have to. Each one sets `visited` to 0 when it starts, and adds 1 to it for every node it looks at. The tests check that `visited` stays small.
- The constructor follows the rule given below exactly: the tests check the shape of the tree, written by the given `toString()`. It does not modify the two lists it receives.
- The constructor throws `IllegalArgumentException` when the two lists have different sizes, `withinDistance` when `r < 0`, and `kNearest` when `n < 0`.
- You may add private methods and fields. Don't change anything else in the given files.

## Files

| File | Status |
|---|---|
| `geo/Point3d.java` | given, complete: a point in 3 dimensions, and the distance between two points |
| `geo/City.java` | given, complete: a city, as a point in 3 dimensions; distances on the Earth |
| `geo/KdTree.java` | Parts 1 to 3 |
| `Cities.java` | given, complete: the REPL |
| `Tests.java` | given, complete |
| `data/cities.tsv` | 34,248 cities with more than 15,000 inhabitants: name, country, population, latitude, longitude[^1] |

[^1]: From GeoNames (www.geonames.org), under the Creative Commons Attribution 4.0 license. GeoNames lists some neighborhoods of large cities as cities of their own: `Brooklyn Heights` and `Times Square` are cities in this file.

Test each part as soon as you finish it, running only its section. Compile and run from the `lab` folder, compiling again after every change:

```
javac Tests.java Cities.java
java Cities                       the REPL
java Tests build                  after Part 1
java Tests within                 after Part 2
java Tests nearest                after Part 3
java Tests                        everything, before submitting
```

A test running longer than 5 seconds fails, and the rest of its section is skipped. Most tests use small trees of points with `z = 0`, which you can draw on paper; some compare your answers with brute force, on random points; the others use the cities.

## The REPL

The REPL builds the tree of the cities when it starts.

```
34248 cities: tree of height 15, built in 125 ms
> city rome
Rome, Italy (2,318,895), 41.8919, 12.5113
Rome, United States (36,323), 34.2570, -85.1647
Rome, United States (32,573), 43.2129, -75.4557
> nearest 40.6942 -73.9866
Brooklyn Heights, United States (20,256), 40.6954, -73.9938, 0.6 km, 26 nodes visited
> near rome 5
5 cities, population 86,251, 35 nodes visited
      0.8 km  Esquilino, Italy (21,263), 41.8993, 12.5139
      2.0 km  Casal Bertone, Italy (16,273), 41.8982, 12.5341
      4.9 km  Vatican City, Vatican (829), 41.9027, 12.4541
      6.1 km  Casal de' Pazzi, Italy (27,206), 41.9288, 12.5658
      9.9 km  Giardinetti-Tor Vergata, Italy (20,680), 41.8531, 12.6185
> around new york city 15
73 cities, population 20,130,645, 164 nodes visited
      0.0 km  New York City, United States (8,804,190), 40.7143, -74.0060
      0.7 km  Financial District, United States (60,976), 40.7079, -74.0086
      0.9 km  Chinatown, United States (90,000), 40.7165, -73.9963
  ...
> nearest -16.8 -179.95
Labasa, Fiji (27,949), -16.4332, 179.3645, 83.7 km, 22 nodes visited
> bench
34248 cities, tree of height 15. Microseconds per query, nodes visited per query:
                       tree      brute    nodes visited
nearest                 3.0     1352.7             35.5
within 100 km           5.9     1784.5            129.7
```

Commands: `city <name>`; `nearest <lat> <lon>`; `near <name> [n]`, the `n` cities nearest to a city (5 if `n` is omitted); `around <name> <km>`, the cities within `km` of a city; `within <lat> <lon> <km>`, the same around a latitude and longitude; `stats`; `bench`, your tree against brute force; `help`; `quit`. A `<name>` shared by several cities stands for the most populous of them.

`bench` times 10,000 queries with your tree, and 500 by brute force, computing the distance to every city. Its times change from one run to the next: compare the columns with each other, not with the numbers above.

# Reference

## Points and distances

A `Point3d` has three coordinates, `x`, `y` and `z`; `coord(0)`, `coord(1)` and `coord(2)` give the same three, which is what the tree needs to pick a coordinate by its depth. `distance(other)` is the usual straight-line distance: the square root of the sum of the squared differences of the coordinates.

Cities are placed in 3 dimensions. Latitude and longitude, used directly as `x` and `y`, would put two places on either side of the 180th meridian 360 degrees apart, although they can be a few kilometers from each other. From the point at latitude -16.8, longitude -179.95, in the Pacific Ocean, the nearest city is Labasa, Fiji, 84 km away, at longitude 179.36. Latitude and longitude as `x` and `y` would choose Mata-Utu, in Wallis and Futuna, 563 km away, just because its longitude, -176.17, is closer to -179.95.

So `City.toPoint` places every city on a sphere of the size of the Earth, centered at `(0, 0, 0)`, with coordinates in km. In 3 dimensions there is no seam: longitudes 180 and -180 give the same point, and two places on either side of the 180th meridian get nearby points. Nothing in `KdTree` needs to know about latitude and longitude. The straight-line distance between two cities goes through the Earth, but it grows with their distance along the surface: the closest city in one sense is the closest in the other. `City.chordKm` and `City.surfaceKm` convert between the two, and the REPL uses them to print kilometers along the surface.

## k-d trees

A **k-d tree** stores points with `k` coordinates; here `k = 3`. Each node has an **axis**, the coordinate it compares: the root compares `x`, its children `y`, their children `z`, the next level `x` again, and so on; a node at depth `d` compares coordinate `d % 3`. Then, for every node, with axis `a`:

- every point in its left subtree has `coord(a) <=` the node's;
- every point in its right subtree has `coord(a) >=` the node's.

With a single coordinate, this would be a binary search tree. For points with `z = 0`, as in the example below, the first two levels can be drawn on paper: the root splits the plane with a vertical line through its point, so that points to its left go left and the others right; its children split their half with a horizontal line through their point. Draw it: the picture shows why the searches below work.

`KdTree<V>` is also a map: every point comes with a value, a `City` in the REPL. The same point can appear more than once, with different values. Points are compared on one coordinate at a time, never with `equals`.

The tree is built once, from all its points, and never changes afterward: there is no `add` and no `remove`.

The example of the tests has 6 points with `z = 0`: A (2, 3), B (5, 4), C (9, 6), D (4, 7), E (8, 1), F (7, 2), giving only `x` and `y`. Built as in Part 1, its tree is below, with the axis of each level on the right. Check the ordering property: the points left of F have `x <= 7`, those right of it `x >= 7`; below B, A has `y <= 4` and D has `y >= 4`.

```
              F (7,2)              x
             /       \
        B (5,4)     C (9,6)        y
        /    \        /
    A (2,3) D (4,7) E (8,1)        x
```

`toString()` is given, and writes this tree as `F(B(A, D), C(E, ))`.

## Part 1: building the tree

**The constructor**, `KdTree(points, values)`, builds a tree of the smallest possible height, `floor(log2 N)`, as `rebalance` in lab 09 did from a sorted list. The difference: each level sorts by its own axis.

1. Create one `Node` per point, with its value, in a `List<Node>`. Set `size`.
2. A private recursive method builds a balanced tree out of the nodes from position `lo` (included) to `hi` (excluded) of the list, at depth `depth`, and returns its root:
   - if there are no nodes, `lo >= hi`, the tree is empty;
   - otherwise, sort the nodes from `lo` to `hi` by their coordinate on the axis of this depth: `nodes.subList(lo, hi).sort(byAxis(depth % 3))`. `subList` is a view of that part of the list, not a copy, so this sorts those positions of `nodes` in place. `byAxis` is given;
   - the root is the node in the middle, at position `mid = (lo + hi) / 2`. Its left subtree is built from positions `lo` to `mid`, its right subtree from `mid + 1` to `hi`, both at depth `depth + 1`.
3. The root of the whole tree is the one built from all the positions, at depth 0.

After sorting, every node before `mid` has a coordinate `<=` the root's, and every node after it `>=`: the ordering property holds. When several nodes have equal coordinates, they can end up on both sides: that is why the property says `<=` and `>=`, not `<` and `>`.

**`height()`**: `-1` for an empty tree, `0` for a single node. The tree of the cities has height 15.

## Part 2: range search

`withinDistance(q, r)` returns the values of every point at distance `<= r` from `q`. It works as a range query on a BST: skip a subtree when none of its points can be in range.

At a node with axis `a`, let `diff = q.coord(a) - node's coord(a)`. The distance between two points is at least the difference of any one of their coordinates. Every point of the left subtree has a coordinate on axis `a` that is `<=` the node's, so its distance from `q` is at least `diff`. If `diff > r`, none of them is within `r`: skip the left subtree. In the same way, if `-diff > r`, skip the right subtree. Otherwise, visit them. In any case, check the node itself.

In the example, `withinDistance((6, 3, 0), 2.5)` is B and F, in any order. In the REPL, `around rome 30` calls `withinDistance(rome.point, City.chordKm(30))`.

## Part 3: nearest neighbors

**`nearest(q)`** is a search with **branch and bound**: backtracking, where the search skips a subtree as soon as it is sure that the subtree cannot hold anything better than the best answer found so far. Keep the closest node found so far, and its distance from `q`, in two private fields. At each node, with axis `a` and `diff` as above:

1. if the node is closer to `q` than the best so far, it becomes the best;
2. visit the **near side** first, the subtree on the side of `q`: left if `diff < 0`, right otherwise;
3. then the **far side**, but only if `Math.abs(diff)` is smaller than the best distance found so far: every point of the far side is at least `Math.abs(diff)` away from `q`, so otherwise none of them can be closer.

The near side first is what makes the search fast: it usually finds a close point early, and then most far sides are skipped. The answer would be the same in any order. In the example, `nearest((9, 2, 0))` is E.

**`kNearest(q, n)`** is the same search, keeping the `n` closest nodes found so far instead of one. They go in a `TreeSet<Node>`, a balanced BST, ordered by distance from `q` with the given `byDistanceTo(q)`:

- after adding a node, if the set has more than `n` nodes, remove the farthest, `pollLast()`;
- skip the far side only once the set has `n` nodes, and `Math.abs(diff)` is at least the distance of the farthest of them, `last()`;
- at the end, return the values of the set, in its order, closest first. If `n` is 0, return an empty list.

The set changes at every node, and the search needs both its largest element and, at the end, all its elements in order: a BST does both. `byDistanceTo` breaks ties by `id`, a number unique to each node: a `TreeSet` treats two elements that compare as equal as the same element, and would drop one of two nodes at the same distance.

In the example, `kNearest((5, 6, 0), 3)` is D, B, C.

## Questions to think about (optional, not submitted)

1. On the tree of the cities, of height 15, `nearest` visits about 35 nodes per query. Now try the point `(0, 0, 0)`, the center of the Earth: how many nodes does `nearest` visit, and why? Is `nearest` always `O(log N)`?
2. The constructor sorts at every level. What does it cost, for `N` points? Each level only needs the median, not a full sort: how could the partition step of quicksort help?
3. With a single coordinate, a k-d tree is a BST. What would `withinDistance` and `nearest` become? Which methods of lab 09 do they correspond to?
4. In `nearest`, suppose the far side is always visited first. Is the answer still correct? What happens to `visited`?
5. In `kNearest`, suppose `byDistanceTo` compared distances only, without ids. Give a small example where `kNearest` returns fewer than `n` values, although the tree has more than `n` points.
6. Why is the straight-line distance through the Earth enough to find the city that is nearest along the surface? What property of the conversion between the two does this rely on?
7. Suppose new cities had to be added after the tree is built. A new point could go down the tree as in a BST, comparing on the axis of each level, and become a leaf. What would happen to the height after many additions, for example of cities sorted by latitude? What could be done about it, and at what cost?
8. Suppose a city had to be removed. In a BST, `remove` replaces a node with two children by the smallest value of its right subtree. In a k-d tree, the replacement must be the point with the smallest coordinate on the node's axis, in its right subtree. Why is that point harder to find than in a BST?
