import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/*  Parts 1, 3 and 4, and the bonus: a binary search tree, as in lecture.
 *  No duplicates; values are compared with compareTo, and are never null.
 */
public class BST<T extends Comparable<T>> {
    BTNode<T> root;
    private int size;
    private final boolean autoBalance;

    public BST() { this(false); }

    // with autoBalance true, add keeps the tree balanced: bonus
    public BST(boolean autoBalance) { this.autoBalance = autoBalance; }

    // the number of values
    public int size() { return size; }

    // ==== Part 1 ====

    // TODO Part 1
    // adds value, if it is not in the tree yet; returns whether it was added
    // bonus: with autoBalance true, rebalances the tree when the new node is too deep
    public boolean add(T value) {
        throw new UnsupportedOperationException("BST.add");
    }

    // TODO Part 1
    // the value in the tree that is equal to value for compareTo, or null if there is none
    public T find(T value) {
        throw new UnsupportedOperationException("BST.find");
    }

    // TODO Part 1
    // is value in the tree?
    public boolean contains(T value) {
        throw new UnsupportedOperationException("BST.contains");
    }

    // TODO Part 1
    // removes value, if it is in the tree; returns whether it was removed
    // a node with two children takes the value of its inorder predecessor, as in lecture
    public boolean remove(T value) {
        throw new UnsupportedOperationException("BST.remove");
    }

    // TODO Part 1
    // the smallest value; throws NoSuchElementException if the tree is empty
    public T min() {
        throw new UnsupportedOperationException("BST.min");
    }

    // TODO Part 1
    // the largest value; throws NoSuchElementException if the tree is empty
    public T max() {
        throw new UnsupportedOperationException("BST.max");
    }

    // TODO Part 1
    // the height of the tree: -1 if empty, 0 for a single node
    public int height() {
        throw new UnsupportedOperationException("BST.height");
    }

    // TODO Part 1
    // the values in increasing order
    public List<T> toList() {
        throw new UnsupportedOperationException("BST.toList");
    }

    // ==== Part 3 ====

    // TODO Part 3
    // the largest value in the tree that is <= value, or null if there is none; O(H)
    public T floor(T value) {
        throw new UnsupportedOperationException("BST.floor");
    }

    // TODO Part 3
    // the smallest value in the tree that is >= value, or null if there is none; O(H)
    public T ceiling(T value) {
        throw new UnsupportedOperationException("BST.ceiling");
    }

    // ==== Part 4 ====

    // TODO Part 4
    // rebuilds the tree with the same values, with the smallest possible height, in O(N)
    public void rebalance() {
        throw new UnsupportedOperationException("BST.rebalance");
    }

    // ==== given: do not modify ====

    // the logarithm of n in base 2
    static double log2(int n) { return Math.log(n) / Math.log(2); }

    // the tree written as node(left, right): "50(30(, 40), 70)"
    public String toString() { return shape(root); }

    private static <E> String shape(BTNode<E> node) {
        if (node == null) return "";
        if (node.left == null && node.right == null) return "" + node.data;
        return node.data + "(" + shape(node.left) + ", " + shape(node.right) + ")";
    }
}
