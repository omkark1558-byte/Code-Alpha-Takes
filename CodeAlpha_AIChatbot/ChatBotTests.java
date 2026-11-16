import java.nio.file.Paths;

/** Simple test runner (no libraries). Run:  java ChatBotTests */
public class ChatBotTests {
    private static int passed = 0, failed = 0;

    public static void main(String[] args) throws Exception {
        ChatBot bot = new ChatBot(KnowledgeBase.load(Paths.get("faq.txt")));

        // Greetings
        check(bot, "Hello", "greeting");
        check(bot, "hi", "greeting");
        check(bot, "Good morning!", "greeting");
        check(bot, "HEY!!!", "greeting");
        check(bot, "How are you?", "how_are_you");

        // FAQs
        check(bot, "What internships do you offer?", "internship_info");
        check(bot, "tell me the internship duration", "internship_info");
        check(bot, "What are the tasks?", "tasks");
        check(bot, "How do I submit my work?", "submission");
        check(bot, "how to push code to github", "submission");
        check(bot, "What is OOP?", "oop");
        check(bot, "tell me about java", "java");
        check(bot, "what time is it", "datetime");
        check(bot, "tell me a joke", "joke");
        check(bot, "who are you", "identity");
        check(bot, "help", "help");
        check(bot, "thanks a lot", "thanks");
        check(bot, "bye", "goodbye");

        // Typos
        check(bot, "helo", "greeting");
        check(bot, "intership details", "internship_info");
        check(bot, "how to submision", "submission");
        check(bot, "say something funy", "joke");

        // Memory
        check(bot, "my name is aman", "name_set");
        check(bot, "what is my name", "name_get");

        // Unknown / edge cases
        check(bot, "asdfgh qwerty", "fallback");
        check(bot, "what is the weather on mars", "fallback");
        check(bot, "", "empty");
        check(bot, "   ", "empty");
        check(bot, "?!?!", "empty");

        System.out.println("\nPassed: " + passed + "   Failed: " + failed);
        if (failed > 0) System.exit(1);
    }

    private static void check(ChatBot bot, String input, String expected) {
        String actual = bot.respond(input).getIntent();
        boolean ok = actual.equals(expected);
        if (ok) passed++; else failed++;
        System.out.printf("%s  \"%s\" -> %s%s%n", ok ? "PASS" : "FAIL", input, actual,
                ok ? "" : " (expected " + expected + ")");
    }
}
