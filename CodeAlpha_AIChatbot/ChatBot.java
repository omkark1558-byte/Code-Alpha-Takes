import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Rule-based chatbot: normalizes text, scores every intent and picks the best match. */
public class ChatBot {
    public static final String BOT_NAME = "CodeBot";
    private static final double THRESHOLD = 1.5;
    private static final Pattern NAME_SET =
            Pattern.compile("(?i)\\b(?:my name is|call me)\\s+(\\p{L}+)");

    private final KnowledgeBase kb;
    private final Random random = new Random();
    private String userName = null;

    public ChatBot(KnowledgeBase kb) {
        this.kb = kb;
    }

    public String getWelcomeMessage() {
        return "Hi! I'm " + BOT_NAME + ". Ask me about the internship, tasks, Java or OOP.\n"
                + "Type 'help' to see everything I can answer.";
    }

    public List<Intent> getTopicIntents() {
        List<Intent> list = new ArrayList<>();
        for (Intent i : kb.getIntents()) if (!i.getTopic().isEmpty()) list.add(i);
        return list;
    }

    public BotReply respond(String input) {
        String norm = TextNormalizer.normalize(input);
        if (norm.isEmpty()) {
            return new BotReply("Please type a message so I can help you.", "empty", 0);
        }

        Matcher m = NAME_SET.matcher(input);
        if (m.find()) {
            String n = m.group(1);
            userName = n.substring(0, 1).toUpperCase() + n.substring(1).toLowerCase();
            return new BotReply("Nice to meet you, " + userName + "! How can I help you?", "name_set", 2);
        }
        if (norm.contains("my name") && (norm.contains("what") || norm.contains("know") || norm.contains("remember"))) {
            String text = userName == null
                    ? "You haven't told me your name yet. Say 'my name is ...' and I'll remember it."
                    : "Your name is " + userName + ".";
            return new BotReply(text, "name_get", 2);
        }

        List<String> tokenList = TextNormalizer.tokens(input);
        Set<String> tokens = new HashSet<>(tokenList);
        String padded = " " + String.join(" ", tokenList) + " ";

        Intent best = null;
        double bestScore = 0;
        for (Intent intent : kb.getIntents()) {
            double s = intent.score(tokens, padded);
            if (s > bestScore) {
                bestScore = s;
                best = intent;
            }
        }
        if (best != null && bestScore >= THRESHOLD) {
            BotReply r = respondToIntent(best);
            return new BotReply(r.getText(), r.getIntent(), bestScore);
        }
        return new BotReply(fallbackText(), "fallback", bestScore);
    }

    /** Answer an intent directly (used by the GUI topic buttons). */
    public BotReply respondToIntent(Intent intent) {
        List<String> answers = intent.getAnswers();
        if (answers.isEmpty()) return new BotReply(fallbackText(), "fallback", 0);
        String template = answers.get(random.nextInt(answers.size()));
        return new BotReply(render(template), intent.getName(), 0);
    }

    private String fallbackText() {
        return "Sorry, I didn't quite understand that.\nI can help with:\n" + topicList()
                + "\nTry rephrasing, or type 'help'.";
    }

    private String topicList() {
        StringBuilder sb = new StringBuilder();
        for (Intent i : getTopicIntents()) sb.append("- ").append(i.getTopic()).append('\n');
        return sb.toString().trim();
    }

    private String render(String template) {
        return template
                .replace("{name}", userName == null ? "there" : userName)
                .replace("{time}", LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a")))
                .replace("{date}", LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")))
                .replace("{topics}", topicList());
    }
}
