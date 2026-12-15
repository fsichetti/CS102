package search;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Index {

    private static final Set<String> STOPWORDS = Set.of(
            "a", "an", "and", "are", "as", "at", "be", "been", "but", "by", "can", "for", "from",
            "had", "has", "have", "he", "her", "him", "his", "how", "i", "in", "into", "is", "it",
            "its", "just", "more", "most", "no", "nor", "not", "of", "on", "only", "or", "other",
            "over", "own", "s", "same", "she", "since", "so", "some", "such", "t", "than", "that",
            "the", "their", "then", "there", "these", "they", "this", "to", "too", "under", "until",
            "very", "was", "we", "were", "what", "when", "where", "which", "who", "why", "will",
            "with", "you");

    private final Map<String, Set<Integer>> postings = new HashMap<>();
    private final Map<Integer, Map<String, Integer>> termFrequency = new HashMap<>();
    private final Map<String, Integer> idByName = new HashMap<>();
    private final Map<Integer, String> nameById = new HashMap<>();
    private int nextId;

    public Index(List<String> documents) {
        for (String document : documents) add(document);
    }

    public Index(List<String> names, List<String> documents) {
        for (int i = 0; i < documents.size(); i++) add(names.get(i), documents.get(i));
    }

    public int add(String document) {
        int doc = nextId++;
        Map<String, Integer> counts = new HashMap<>();
        for (String w : Corpus.words(document)) {
            postings.computeIfAbsent(w, k -> new HashSet<>()).add(doc);
            counts.merge(w, 1, Integer::sum);
        }
        termFrequency.put(doc, counts);
        return doc;
    }

    public int add(String name, String document) {
        int doc = add(document);
        idByName.put(name, doc);
        nameById.put(doc, name);
        return doc;
    }

    public int idOf(String name) {
        Integer doc = idByName.get(name);
        if (doc == null) throw new IllegalArgumentException("no such document: " + name);
        return doc;
    }

    public void remove(int doc) {
        Map<String, Integer> counts = termFrequency.remove(doc);
        if (counts == null) throw new IllegalArgumentException("no such document: " + doc);
        for (String w : counts.keySet()) {
            Set<Integer> docs = postings.get(w);
            docs.remove(doc);
            if (docs.isEmpty()) postings.remove(w);
        }
        String name = nameById.remove(doc);
        if (name != null) {
            Integer current = idByName.get(name);
            if (current != null && current == doc) idByName.remove(name);
        }
    }

    public int size() { return termFrequency.size(); }

    public Set<Integer> documentsWith(String word) {
        return new HashSet<>(postings.getOrDefault(word, Set.of()));
    }

    public int frequency(int doc, String word) {
        return termFrequency.getOrDefault(doc, Map.of()).getOrDefault(word, 0);
    }

    public List<Map.Entry<String, Integer>> topWords(int n) {
        List<Map.Entry<String, Integer>> all = new ArrayList<>();
        for (Map.Entry<String, Set<Integer>> e : postings.entrySet()) {
            if (!STOPWORDS.contains(e.getKey())) all.add(Map.entry(e.getKey(), e.getValue().size()));
        }
        return sortByCountDescending(all, n);
    }

    public List<Map.Entry<String, Integer>> topWordsIn(int doc, int n) {
        List<Map.Entry<String, Integer>> all = new ArrayList<>();
        for (Map.Entry<String, Integer> e : termFrequency.getOrDefault(doc, Map.of()).entrySet()) {
            if (!STOPWORDS.contains(e.getKey())) all.add(Map.entry(e.getKey(), e.getValue()));
        }
        return sortByCountDescending(all, n);
    }

    private static List<Map.Entry<String, Integer>> sortByCountDescending(
            List<Map.Entry<String, Integer>> all, int n) {
        all.sort((a, b) -> {
            int ca = a.getValue(), cb = b.getValue();
            return ca != cb ? cb - ca : a.getKey().compareTo(b.getKey());
        });
        return all.subList(0, Math.min(n, all.size()));
    }

    public Set<Integer> and(List<Set<Integer>> sets) {
        if (sets.isEmpty()) throw new IllegalArgumentException("and needs at least one set");
        Set<Integer> result = new HashSet<>(sets.get(0));
        for (int i = 1; i < sets.size(); i++) result.retainAll(sets.get(i));
        return result;
    }

    public Set<Integer> or(List<Set<Integer>> sets) {
        if (sets.isEmpty()) throw new IllegalArgumentException("or needs at least one set");
        Set<Integer> result = new HashSet<>();
        for (Set<Integer> s : sets) result.addAll(s);
        return result;
    }

    public Set<Integer> not(Set<Integer> a) {
        Set<Integer> result = new HashSet<>(termFrequency.keySet());
        result.removeAll(a);
        return result;
    }
}
