/** A reply from the bot plus which intent produced it (useful for testing). */
public class BotReply {
    private final String text;
    private final String intent;
    private final double score;

    public BotReply(String text, String intent, double score) {
        this.text = text;
        this.intent = intent;
        this.score = score;
    }

    public String getText() { return text; }
    public String getIntent() { return intent; }
    public double getScore() { return score; }
}
