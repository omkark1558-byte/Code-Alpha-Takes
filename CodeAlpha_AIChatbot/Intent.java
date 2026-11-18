import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/** One topic the bot understands: keywords that trigger it and the answers it can give. */
public class Intent {
    private final String name;
    private String topic = "";
    private final List<String> keywords = new ArrayList<>();
    private final List<String> answers = new ArrayList<>();

    public Intent(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public String getTopic() { return topic; }
    public List<String> getAnswers() { return Collections.unmodifiableList(answers); }

    public void setTopic(String topic) { this.topic = topic.trim(); }

    public void addKeyword(String raw) {
        String k = TextNormalizer.normalizeAndStem(raw);
        if (!k.isEmpty()) keywords.add(k);
    }

    public void addAnswer(String answer) {
        if (!answer.trim().isEmpty()) answers.add(answer.trim().replace("\\n", "\n"));
    }

    /**
     * Exact word/phrase match = 2 points per word. A close (typo) match on a single
     * word = 1.5 points.
     */
    public double score(Set<String> tokens, String paddedText) {
        double score = 0;
        for (String kw : keywords) {
            if (paddedText.contains(" " + kw + " ")) {
                score += 2.0 * (kw.split(" ").length);
                continue;
            }
            if (!kw.contains(" ")) {
                for (String t : tokens) {
                    if (TextNormalizer.isSimilar(t, kw)) {
                        score += 1.5;
                        break;
                    }
                }
            }
        }
        return score;
    }
}
