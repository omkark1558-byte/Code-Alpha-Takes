import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * FAQ knowledge base. Loaded from a plain text file (faq.txt):
 *
 *   [intent_name]
 *   topic: Short title (optional, shown in suggestions)
 *   keywords: word, another word, a phrase
 *   answer: Reply text (use \n for a new line; repeat 'answer:' for random variants)
 */
public class KnowledgeBase {
    private final List<Intent> intents = new ArrayList<>();

    public List<Intent> getIntents() { return Collections.unmodifiableList(intents); }

    public Intent findByName(String name) {
        for (Intent i : intents) if (i.getName().equals(name)) return i;
        return null;
    }

    public static KnowledgeBase load(Path file) throws IOException {
        KnowledgeBase kb = new KnowledgeBase();
        Intent current = null;
        for (String raw : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            if (line.startsWith("[") && line.endsWith("]")) {
                current = new Intent(line.substring(1, line.length() - 1).trim());
                kb.intents.add(current);
            } else if (current != null) {
                int idx = line.indexOf(':');
                if (idx < 0) continue;
                String key = line.substring(0, idx).trim().toLowerCase();
                String value = line.substring(idx + 1).trim();
                switch (key) {
                    case "topic": current.setTopic(value); break;
                    case "keywords":
                        for (String k : value.split(",")) current.addKeyword(k);
                        break;
                    case "answer": current.addAnswer(value); break;
                    default: break;
                }
            }
        }
        if (kb.intents.isEmpty()) throw new IOException("No intents found in " + file);
        return kb;
    }

    /** Minimal built-in data, used only if faq.txt cannot be read. */
    public static KnowledgeBase defaults() {
        KnowledgeBase kb = new KnowledgeBase();
        Intent g = new Intent("greeting");
        for (String k : new String[]{"hi", "hello", "hey"}) g.addKeyword(k);
        g.addAnswer("Hello {name}! How can I help you?");
        Intent b = new Intent("goodbye");
        for (String k : new String[]{"bye", "goodbye", "exit"}) b.addKeyword(k);
        b.addAnswer("Goodbye! Have a great day.");
        Intent h = new Intent("help");
        h.addKeyword("help");
        h.addAnswer("Faq file not found, so I only know greetings and goodbyes right now.");
        kb.intents.add(g);
        kb.intents.add(b);
        kb.intents.add(h);
        return kb;
    }
}
