import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/*  Parts 2 and 3: a map stored in a BST of entries, ordered by key. */
public class TreeMap<K extends Comparable<K>, V> implements SimpleMap<K, V> {

    // a key and its value
    static class Entry<K extends Comparable<K>, V> implements Comparable<Entry<K, V>> {
        K key;
        V value;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        // TODO Part 2
        // two entries compare as their keys: the values do not count
        public int compareTo(Entry<K, V> other) {
            throw new UnsupportedOperationException("Entry.compareTo");
        }

        public String toString() { return key + "=" + value; }
    }

    BST<Entry<K, V>> tree;

    public TreeMap() { this(false); }

    // with autoBalance true, the tree keeps itself balanced: bonus
    public TreeMap(boolean autoBalance) { tree = new BST<>(autoBalance); }

    // TODO Part 2
    public V put(K key, V value) {
        throw new UnsupportedOperationException("TreeMap.put");
    }

    // TODO Part 2
    public V get(K key) {
        throw new UnsupportedOperationException("TreeMap.get");
    }

    // TODO Part 2
    public boolean containsKey(K key) {
        throw new UnsupportedOperationException("TreeMap.containsKey");
    }

    // TODO Part 2
    public V remove(K key) {
        throw new UnsupportedOperationException("TreeMap.remove");
    }

    // TODO Part 2
    public int size() {
        throw new UnsupportedOperationException("TreeMap.size");
    }

    // TODO Part 2
    // all the keys, in increasing order
    public List<K> keys() {
        throw new UnsupportedOperationException("TreeMap.keys");
    }

    // TODO Part 2
    // the smallest key; throws NoSuchElementException if the map is empty
    public K firstKey() {
        throw new UnsupportedOperationException("TreeMap.firstKey");
    }

    // TODO Part 2
    // the largest key; throws NoSuchElementException if the map is empty
    public K lastKey() {
        throw new UnsupportedOperationException("TreeMap.lastKey");
    }

    // TODO Part 3
    // the largest key <= key, or null if there is none
    public K floorKey(K key) {
        throw new UnsupportedOperationException("TreeMap.floorKey");
    }

    // TODO Part 3
    // the smallest key >= key, or null if there is none
    public K ceilingKey(K key) {
        throw new UnsupportedOperationException("TreeMap.ceilingKey");
    }

    // ==== given: do not modify ====

    public int height() { return tree.height(); }

    public void rebalance() { tree.rebalance(); }

    // the pairs, in increasing order of key: {a=1, b=2}
    public String toString() { return tree.toList().toString().replace('[', '{').replace(']', '}'); }
}
