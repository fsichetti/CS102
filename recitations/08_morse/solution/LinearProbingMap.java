/*  Part 2: a map from strings to strings, with linear probing. */
public class LinearProbingMap implements StringMap {
    private String[] keys;      // keys[i] == null: cell i is empty
    private String[] values;
    private int size;

    public LinearProbingMap() { this(8); }

    public LinearProbingMap(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("capacity " + capacity);
        keys = new String[capacity];
        values = new String[capacity];
    }

    public int size() { return size; }

    public int capacity() { return keys.length; }

    // the cell of key if key is there, otherwise the empty cell where the search stops
    private int probe(String key) {
        int i = Math.floorMod(key.hashCode(), keys.length);     // hashCode() may be negative
        while (keys[i] != null && !keys[i].equals(key))
            i = (i + 1) % keys.length;
        return i;
    }

    public String get(String key) { return values[probe(key)]; }

    public boolean containsKey(String key) { return get(key) != null; }

    public String put(String key, String value) {
        if (key == null || value == null) throw new IllegalArgumentException("null key or value");
        int i = probe(key);
        String old = values[i];
        if (keys[i] == null) {          // new key
            keys[i] = key;
            size++;
        }
        values[i] = value;
        if (size > keys.length / 2.0) rehash();
        return old;
    }

    private void rehash() {
        String[] oldKeys = keys;
        String[] oldValues = values;
        keys = new String[2 * oldKeys.length];
        values = new String[2 * oldKeys.length];
        size = 0;
        for (int i = 0; i < oldKeys.length; i++)
            if (oldKeys[i] != null) put(oldKeys[i], oldValues[i]);
    }

    public String cells() {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < keys.length; i++) {
            if (i > 0) s.append(' ');
            s.append(keys[i] == null ? "_" : keys[i]);
        }
        return s.toString();
    }
}
