/*  A node of a binary tree, as in lecture. Do not modify
 *  A tree is given by its root: null is the empty tree.
 */
public class BTNode<E> {
    E data;
    BTNode<E> left, right;

    BTNode(E data) { this(data, null, null); }

    BTNode(E data, BTNode<E> left, BTNode<E> right) {
        this.data = data;
        this.left = left;
        this.right = right;
    }
}
