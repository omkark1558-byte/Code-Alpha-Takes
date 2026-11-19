import java.util.ArrayList;
import java.util.List;

/** Cleans user text: lowercase, no punctuation, single spaces, light stemming. */
public final class TextNormalizer {
    private TextNormalizer() { }

    public static String normalize(String text) {
        if (text == null) return "";
        return text.toLowerCase()
                .replaceAll("[^\\p{L}\\p{N}\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    /** Very small stemmer: removes a plural 's' (internships -> internship). */
    public static String stem(String word) {
        if (word.length() > 3 && word.endsWith("s") && !word.endsWith("ss")) {
            return word.substring(0, word.length() - 1);
        }
        return word;
    }

    public static List<String> tokens(String text) {
        List<String> out = new ArrayList<>();
        String n = normalize(text);
        if (n.isEmpty()) return out;
        for (String w : n.split(" ")) out.add(stem(w));
        return out;
    }

    /** Normalized + stemmed text as one string (words separated by single spaces). */
    public static String normalizeAndStem(String text) {
        return String.join(" ", tokens(text));
    }

    /** Typo tolerance: true if the words are close enough to be the same word. */
    public static boolean isSimilar(String token, String keyword) {
        if (token.length() < 4 || keyword.length() < 5) return false;
        if (token.charAt(0) != keyword.charAt(0)) return false;
        int allowed = keyword.length() >= 8 ? 2 : 1;
        return editDistance(token, keyword) <= allowed;
    }

    public static int editDistance(String a, String b) {
        int[] prev = new int[b.length() + 1];
        int[] cur = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            cur[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] t = prev; prev = cur; cur = t;
        }
        return prev[b.length()];
    }
}
