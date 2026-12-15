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
            return key.compareTo(other.key);
        }

        public String toString() { return key + "=" + value; }
    }

    BST<Entry<K, V>> tree;

    public TreeMap() { this(false); }

    // with autoBalance true, the tree keeps itself balanced: bonus
    public TreeMap(boolean autoBalance) { tree = new BST<>(autoBalance); }

    // TODO Part 2
    public V put(K key, V value) {
        if (key == null || value == null) throw new IllegalArgumentException("null key or value");
        Entry<K, V> entry = tree.find(new Entry<>(key, null));
        if (entry != null) {
            V old = entry.value;
            entry.value = value;
            return old;
        }
        tree.add(new Entry<>(key, value));
        return null;
    }

    // TODO Part 2
    public V get(K key) {
        if (key == null) throw new IllegalArgumentException("null key");
        Entry<K, V> entry = tree.find(new Entry<>(key, null));
        return entry == null ? null : entry.value;
    }

    // TODO Part 2
    public boolean containsKey(K key) {
        if (key == null) throw new IllegalArgumentException("null key");
        return tree.contains(new Entry<>(key, null));
    }

    // TODO Part 2
    public V remove(K key) {
        if (key == null) throw new IllegalArgumentException("null key");
        Entry<K, V> entry = tree.find(new Entry<>(key, null));
        if (entry == null) return null;
        tree.remove(entry);
        return entry.value;
    }

    // TODO Part 2
    public int size() {
        return tree.size();
    }

    // TODO Part 2
    // all the keys, in increasing order
    public List<K> keys() {
        List<K> keys = new ArrayList<>();
        for (Entry<K, V> entry : tree.toList()) keys.add(entry.key);
        return keys;
    }

    // TODO Part 2
    // the smallest key; throws NoSuchElementException if the map is empty
    public K firstKey() {
        return tree.min().key;
    }

    // TODO Part 2
    // the largest key; throws NoSuchElementException if the map is empty
    public K lastKey() {
        return tree.max().key;
    }

    // TODO Part 3
    // the largest key <= key, or null if there is none
    public K floorKey(K key) {
        if (key == null) throw new IllegalArgumentException("null key");
        Entry<K, V> entry = tree.floor(new Entry<>(key, null));
        return entry == null ? null : entry.key;
    }

    // TODO Part 3
    // the smallest key >= key, or null if there is none
    public K ceilingKey(K key) {
        if (key == null) throw new IllegalArgumentException("null key");
        Entry<K, V> entry = tree.ceiling(new Entry<>(key, null));
        return entry == null ? null : entry.key;
    }

    // ==== given: do not modify ====

    public int height() { return tree.height(); }

    public void rebalance() { tree.rebalance(); }

    // the pairs, in increasing order of key: {a=1, b=2}
    public String toString() { return tree.toList().toString().replace('[', '{').replace(']', '}'); }
}
