import java.util.NoSuchElementException;
import java.util.Scanner;

public class ConsoleApp {
    private final ChatBot bot;
    private final Scanner sc;

    public ConsoleApp(ChatBot bot, Scanner sc) {
        this.bot = bot;
        this.sc = sc;
    }

    public void run() {
        System.out.println("==============================================");
        System.out.println("   " + ChatBot.BOT_NAME + " - AI Chatbot (Console)");
        System.out.println("   Type 'exit' to quit.");
        System.out.println("==============================================");
        System.out.println(ChatBot.BOT_NAME + ": " + bot.getWelcomeMessage());
        try {
            while (true) {
                System.out.print("\nYou: ");
                String input = sc.nextLine().trim();
                if (input.equalsIgnoreCase("exit") || input.equalsIgnoreCase("quit")) {
                    System.out.println(ChatBot.BOT_NAME + ": Goodbye! Good luck with your internship tasks.");
                    break;
                }
                System.out.println(ChatBot.BOT_NAME + ": " + bot.respond(input).getText());
            }
        } catch (NoSuchElementException e) {
            System.out.println("\n" + ChatBot.BOT_NAME + ": Goodbye!");
        }
    }
}
