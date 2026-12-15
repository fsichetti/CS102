/*  Bonus: a map from strings to strings, with quadratic probing. */
public class QuadraticProbingMap implements StringMap {
    private String[] keys;      // keys[i] == null: cell i is empty
    private String[] values;
    private int size;

    public QuadraticProbingMap() { this(7); }

    public QuadraticProbingMap(int capacity) {
        if (!isPrime(capacity)) throw new IllegalArgumentException("capacity " + capacity + " is not prime");
        keys = new String[capacity];
        values = new String[capacity];
    }

    private static boolean isPrime(int n) {
        if (n < 2) return false;
        for (int d = 2; (long) d * d <= n; d++)
            if (n % d == 0) return false;
        return true;
    }

    public int size() { return size; }

    public int capacity() { return keys.length; }

    // M prime and at most half full: one of the first (M + 1) / 2 cells tried is empty
    private int probe(String key) {
        int home = Math.floorMod(key.hashCode(), keys.length);
        int i = home;
        for (long j = 1; keys[i] != null && !keys[i].equals(key); j++)
            i = (int) ((home + j * j) % keys.length);   // long: j * j overflows an int for large M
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
        int capacity = 2 * keys.length;
        while (!isPrime(capacity)) capacity++;
        String[] oldKeys = keys;
        String[] oldValues = values;
        keys = new String[capacity];
        values = new String[capacity];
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
