/*  Part 1: the Morse code tree.
 *
 *  Every node is reached from the root by a code: a dot goes left, a dash goes right.
 *  A node holds the letter of its code, or null if no letter has that code.
 *  The root is the empty code: it never holds a letter.
 */
public class MorseTree {
    static class Node {
        Character letter;       // null: no letter has this code
        Node left, right;       // left: one more dot, right: one more dash
    }

    Node root = new Node();

    // TODO Part 1
    // adds letter with the given code, creating the missing nodes along the way
    // throws IllegalArgumentException if code is empty, contains a symbol other than '.' and '-',
    // or is already the code of a letter
    public void insert(char letter, String code) {
        if (code.isEmpty()) throw new IllegalArgumentException("empty code");
        Node node = root;
        for (int i = 0; i < code.length(); i++) {
            char symbol = code.charAt(i);
            if (symbol == '.') {
                if (node.left == null) node.left = new Node();
                node = node.left;
            } else if (symbol == '-') {
                if (node.right == null) node.right = new Node();
                node = node.right;
            } else {
                throw new IllegalArgumentException("not a Morse symbol: " + symbol);
            }
        }
        if (node.letter != null) throw new IllegalArgumentException(code + " is already " + node.letter);
        node.letter = letter;
    }

    // TODO Part 1
    // the letter with the given code
    // throws IllegalArgumentException if code contains a symbol other than '.' and '-',
    // or if no letter has that code
    public char decode(String code) {
        Node node = root;
        for (int i = 0; i < code.length() && node != null; i++)
            node = child(node, code.charAt(i));
        if (node == null || node.letter == null) throw new IllegalArgumentException("no letter has code " + code);
        return node.letter;
    }

    private static Node child(Node node, char symbol) {
        if (symbol == '.') return node.left;
        if (symbol == '-') return node.right;
        throw new IllegalArgumentException("not a Morse symbol: " + symbol);
    }

    // every node except the root, one per line: its code, then its letter. Do not modify
    public String toString() {
        StringBuilder s = new StringBuilder();
        print(root, "", s);
        return s.toString();
    }

    private void print(Node node, String code, StringBuilder s) {
        if (node == null) return;
        if (node != root) s.append(node.letter == null ? code : String.format("%-7s %s", code, node.letter)).append('\n');
        print(node.left, code + ".", s);
        print(node.right, code + "-", s);
    }
}
