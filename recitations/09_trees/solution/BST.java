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
        if (root == null) {
            root = new BTNode<>(value);
            size++;
            return true;
        }
        BTNode<T> node = root;
        int depth = 0;                      // of the new node, for the bonus
        while (true) {
            int c = value.compareTo(node.data);
            if (c == 0) return false;
            depth++;
            if (c < 0) {
                if (node.left == null) {
                    node.left = new BTNode<>(value);
                    break;
                }
                node = node.left;
            } else {
                if (node.right == null) {
                    node.right = new BTNode<>(value);
                    break;
                }
                node = node.right;
            }
        }
        size++;
        if (autoBalance && depth > 2 * log2(size + 1)) rebalance();
        return true;
    }

    // TODO Part 1
    // the value in the tree that is equal to value for compareTo, or null if there is none
    public T find(T value) {
        BTNode<T> node = root;
        while (node != null) {
            int c = value.compareTo(node.data);
            if (c == 0) return node.data;
            node = c < 0 ? node.left : node.right;
        }
        return null;
    }

    // TODO Part 1
    // is value in the tree?
    public boolean contains(T value) {
        return find(value) != null;
    }

    // TODO Part 1
    // removes value, if it is in the tree; returns whether it was removed
    // a node with two children takes the value of its inorder predecessor, as in lecture
    public boolean remove(T value) {
        int before = size;
        root = remove(root, value);
        return size < before;
    }

    // returns the root of the subtree, after removing value from it
    private BTNode<T> remove(BTNode<T> node, T value) {
        if (node == null) return null;
        int c = value.compareTo(node.data);
        if (c < 0) node.left = remove(node.left, value);
        else if (c > 0) node.right = remove(node.right, value);
        else {
            if (node.left == null) { size--; return node.right; }
            if (node.right == null) { size--; return node.left; }
            BTNode<T> pred = node.left;                     // largest value in the left subtree
            while (pred.right != null) pred = pred.right;
            node.data = pred.data;
            node.left = remove(node.left, pred.data);       // size-- happens in this call
        }
        return node;
    }

    // TODO Part 1
    // the smallest value; throws NoSuchElementException if the tree is empty
    public T min() {
        if (root == null) throw new NoSuchElementException("empty tree");
        BTNode<T> node = root;
        while (node.left != null) node = node.left;
        return node.data;
    }

    // TODO Part 1
    // the largest value; throws NoSuchElementException if the tree is empty
    public T max() {
        if (root == null) throw new NoSuchElementException("empty tree");
        BTNode<T> node = root;
        while (node.right != null) node = node.right;
        return node.data;
    }

    // TODO Part 1
    // the height of the tree: -1 if empty, 0 for a single node
    public int height() {
        return height(root);
    }

    private int height(BTNode<T> node) {
        if (node == null) return -1;
        return 1 + Math.max(height(node.left), height(node.right));
    }

    // TODO Part 1
    // the values in increasing order
    public List<T> toList() {
        List<T> out = new ArrayList<>();
        toList(root, out);
        return out;
    }

    private void toList(BTNode<T> node, List<T> out) {
        if (node == null) return;
        toList(node.left, out);
        out.add(node.data);
        toList(node.right, out);
    }

    // ==== Part 3 ====

    // TODO Part 3
    // the largest value in the tree that is <= value, or null if there is none; O(H)
    public T floor(T value) {
        T best = null;
        BTNode<T> node = root;
        while (node != null) {
            int c = value.compareTo(node.data);
            if (c == 0) return node.data;
            if (c < 0) node = node.left;
            else {
                best = node.data;          // smaller than value: the best so far, look for a larger one
                node = node.right;
            }
        }
        return best;
    }

    // TODO Part 3
    // the smallest value in the tree that is >= value, or null if there is none; O(H)
    public T ceiling(T value) {
        T best = null;
        BTNode<T> node = root;
        while (node != null) {
            int c = value.compareTo(node.data);
            if (c == 0) return node.data;
            if (c > 0) node = node.right;
            else {
                best = node.data;
                node = node.left;
            }
        }
        return best;
    }

    // ==== Part 4 ====

    // TODO Part 4
    // rebuilds the tree with the same values, with the smallest possible height, in O(N)
    public void rebalance() {
        List<T> values = toList();
        root = build(values, 0, values.size() - 1);
    }

    // a balanced tree with the values from lo to hi; the middle one is the root
    private BTNode<T> build(List<T> values, int lo, int hi) {
        if (lo > hi) return null;
        int mid = (lo + hi) / 2;
        return new BTNode<>(values.get(mid), build(values, lo, mid - 1), build(values, mid + 1, hi));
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
