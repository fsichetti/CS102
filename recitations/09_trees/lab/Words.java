import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/*  Counts the words of a text with your TreeMap, and prints them in alphabetical order.
 *      java Words              the opening of A Tale of Two Cities, by Charles Dickens
 *      java Words file.txt     the words of a file
 */
public class Words {
    static final String DICKENS = """
        It was the best of times, it was the worst of times, it was the age of wisdom,
        it was the age of foolishness, it was the epoch of belief, it was the epoch of incredulity,
        it was the season of Light, it was the season of Darkness, it was the spring of hope,
        it was the winter of despair, we had everything before us, we had nothing before us,
        we were all going direct to Heaven, we were all going direct the other way.
        """;

    public static void main(String[] args) throws IOException {
        String text = args.length == 0 ? DICKENS : Files.readString(Path.of(args[0]));

        TreeMap<String, Integer> counts = new TreeMap<>();
        for (String word : text.toLowerCase().split("[^a-z']+")) {
            if (word.isEmpty()) continue;
            Integer n = counts.get(word);
            counts.put(word, n == null ? 1 : n + 1);
        }
        System.out.println(counts);
        System.out.println(counts.size() + " words, from " + counts.firstKey() + " to " + counts.lastKey());
        System.out.println("height of the tree: " + counts.height());

        // the same words, added in alphabetical order
        TreeMap<String, Integer> sorted = new TreeMap<>();
        for (String word : counts.keys()) sorted.put(word, counts.get(word));
        System.out.println("added in alphabetical order, height: " + sorted.height());
        sorted.rebalance();
        System.out.println("after rebalance, height: " + sorted.height());
    }
}
