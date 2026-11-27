import java.util.List;

/*  A map from keys to values: what every method does. Do not modify
 *  Keys and values are never null: put, get, containsKey and remove
 *  throw IllegalArgumentException if given a null key or value.
 */
public interface SimpleMap<K, V> {
    // maps key to value; returns the old value of key, or null if key was not in the map
    V put(K key, V value);

    // the value of key, or null if key is not in the map
    V get(K key);

    // is key in the map?
    boolean containsKey(K key);

    // removes key and its value; returns the value, or null if key was not in the map
    V remove(K key);

    // the number of keys
    int size();

    // all the keys
    List<K> keys();
}
