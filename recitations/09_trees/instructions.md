# Binary Search Trees Lab

In this lab you write a BST class, use it to build a map ordered by its keys, as `java.util.TreeMap` is, and then deal with the weak point of a BST: its height.

1. A BST class.
2. A tree map, built on your BST.
3. `floor` and `ceiling`: searching for the nearest value.
4. Rebalancing a tree.
5. (bonus) Rebalancing automatically.

## The files

| | |
|---|---|
| `BTNode.java` | the node of a binary tree, as in lecture. Do not modify |
| `BST.java` | Parts 1, 3 and 4, and the bonus |
| `SimpleMap.java` | the interface of the map: what every method does. Do not modify |
| `TreeMap.java` | Parts 2 and 3 |
| `Words.java` | a program that uses your `TreeMap` |
| `Test.java` | the tests |

Compile and run everything from the top folder:

```
javac *.java
java Test
```

Everything compiles before you write anything: `Test` reports the methods you have not written yet.
The tests are grouped by part. A group that throws an exception, or runs for more than 5 seconds, fails, and `Test` moves on to the next group.
`java Test bonus` also tests the bonus.

## Part 1: the BST

`BST<T extends Comparable<T>>` holds values with no duplicates, compared with `compareTo`, in `BTNode`s. The `size` field counts them: keep it up to date. `size()` and `toString()` are given; `toString()` writes the tree as in lecture, `node(left, right)`:

```
add 55, 30, 78, 20, 42, 63, 97, 35, 58, 70, 72:
       55(30(20, 42(35, )), 78(63(58, 70(, 72)), 97))
```

Write:

| method | |
|---|---|
| `add(value)` | adds `value`, if it is not in the tree yet; returns whether it was added |
| `find(value)` | the value **in the tree** that is equal to `value` for `compareTo`, or `null` if there is none |
| `contains(value)` | whether `value` is in the tree |
| `remove(value)` | removes `value`, if it is in the tree; returns whether it was removed |
| `min()`, `max()` | the smallest and the largest value; they throw a `NoSuchElementException` if the tree is empty |
| `height()` | the height of the tree: `-1` if empty, `0` for a single node |
| `toList()` | the values in increasing order |

Recursive or iterative: your choice, method by method. Private helper methods are welcome.

- `find` returns a value equal to the one it receives. When can that be useful? Part 2 has an answer.
- What does each method cost, as a function of the height `H`? Which ones depend on the number of values `N` instead?

## Part 2: a tree map

`SimpleMap<K, V>` is the interface of a map, with `put`, `get`, `containsKey`, `remove`, `size` and `keys`. Read what every method does in `SimpleMap.java`.

`TreeMap<K extends Comparable<K>, V>` implements it with a `BST` of **entries**: an entry is a key and its value.
Two entries compare as their keys, and the values do not count: write `Entry.compareTo` first.
Then the tree keeps the entries in order of key, and to search for a key you search for an entry with that key and any value:

```java
Entry<K, V> entry = tree.find(new Entry<>(key, null));     // the entry of key, or null
```

In `TreeMap.java`, write:

- `compareTo` in `Entry`;
- `put`, `get`, `containsKey`, `remove`, `size`, `keys`, as `SimpleMap` describes. `keys()` returns the keys in increasing order. A `null` key or value throws an `IllegalArgumentException`;
- `firstKey()` and `lastKey()`: the smallest and the largest key. They throw a `NoSuchElementException` if the map is empty.

Each one takes a few lines, using the methods of your `BST`. If the key of `put` is already in the map, the value of its entry changes: does `put` need to remove anything?

Once your map passes the tests, run

```
java Words
```

It counts the words of the opening of *A Tale of Two Cities* with your `TreeMap`, and prints them in alphabetical order. `java Words file.txt` counts the words of a file instead.

- The keys of a `HashMap` need `equals` and `hashCode`. What do the keys of your `TreeMap` need? And the values?
- `Words` prints the height of the tree twice: when the words are added in the order of the text, and when they are added in alphabetical order. Why are they so different?
- `firstKey()` on a `HashMap`: what would it cost?

## Part 3: floor and ceiling

In `BST.java`, write:

- **`floor(value)`**: the largest value in the tree that is `<= value`, or `null` if there is none;
- **`ceiling(value)`**: the smallest value in the tree that is `>= value`, or `null` if there is none.

`value` does not have to be in the tree. In the BST of `42, 21, 64, 10, 32, 54, 75, 28, 37, 50, 59, 26`, added in this order:

```
floor(52)    50          ceiling(52)    54
floor(5)     null        ceiling(80)    null
floor(42)    42          ceiling(42)    42
```

Draw the tree first. Both cost `O(H)`: they follow a single path from the root down, as `contains` does. On the way down, which nodes are candidates for the answer?
The tests call them many times on a tree of 300,000 values.

In `TreeMap.java`, write **`floorKey(key)`** and **`ceilingKey(key)`**: the same, for the keys of the map. A `null` key throws an `IllegalArgumentException`.

- What would `floorKey` cost on a `HashMap`?
- `firstKey()` throws an exception on an empty map, while `floorKey` returns `null` when there is no answer. Before calling each of them, can the caller check that there is an answer?

## Part 4: rebalancing

**`rebalance()`** rebuilds the tree with the same values and the smallest possible height, in `O(N)` for `N` values.

`toList()` gives the values in increasing order. Which one should be the root, so that its two subtrees have the same number of values, or one more on one side? The root of each subtree is chosen the same way, from its part of the list.
Write it with a private recursive method that builds the tree of the values from position `lo` to position `hi` of the list.

`O(N)` means one `toList()`, and then constant work for each value. Two things would break it:

- copying parts of the list: `lo` and `hi` are enough to say which part a call works on;
- calling `add`: the values are already in order, so `rebalance()` never needs `compareTo`.

The tests count the calls to `compareTo` during `rebalance()`, and rebalance a tree of 300,000 values.

```
add 0, 1, 2, 3, 4, 5, 6 in order:     0(, 1(, 2(, 3(, 4(, 5(, 6))))))
rebalance():                          3(1(0, 2), 5(4, 6))
```

`TreeMap` has a `rebalance()` too, already written: it rebalances its tree.

- What is the height after `rebalance()`, with `N` values? Why can no BST with `N` values be shorter?
- Adding the values to an empty tree in a good order, the middle one first, also gives a balanced tree. What would that cost?
- After `rebalance()`, the program adds `N` more values, each larger than all the others. What is the height now?

## Bonus: rebalancing automatically

`new BST<>(true)` creates a tree that keeps itself balanced, and so does `new TreeMap<>(true)`.
With `autoBalance` true, `add` checks the depth of the new node: if it is more than `2 * log2(size + 1)`, where `size` already counts the new value, it calls `rebalance()`. The depth of the root is `0`, and `BST.log2` is given.

Then the height of the tree is never more than `2 * log2(size + 1)`, and `contains` costs `O(log N)`.

- Add `1, 2, 3, ...` in order to `new BST<>(true)`. Right after a rebalance with `N` values, about how many more adds does it take to rebalance again? What does an add cost, on average?
- `remove` never rebalances. Can removing values make the tree too tall?
- Rebuilding the whole tree is wasteful: only the subtree around the new node is out of balance. A **scapegoat tree** rebuilds only that subtree, and an add costs `O(log N)` on average. The trees of `java.util.TreeMap` (red-black trees) never rebuild anything: after every add and remove, they fix the height with a few local changes.

## What to submit

Upload the whole lab folder to Brightspace, with `BST.java` and `TreeMap.java` completed.
