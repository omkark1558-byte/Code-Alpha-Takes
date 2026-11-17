import java.io.IOException;
import java.nio.file.Paths;
import java.util.Scanner;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point.
 *   java Main          -> asks which mode to start
 *   java Main console  -> console chat
 *   java Main gui      -> Swing chat window
 */
public class Main {
    public static void main(String[] args) {
        KnowledgeBase kb;
        try {
            kb = KnowledgeBase.load(Paths.get("faq.txt"));
        } catch (IOException e) {
            System.out.println("Could not read faq.txt (" + e.getMessage() + "). Using minimal built-in data.");
            System.out.println("Tip: run the program from the project folder that contains faq.txt.");
            kb = KnowledgeBase.defaults();
        }
        ChatBot bot = new ChatBot(kb);

        Scanner sc = new Scanner(System.in);
        String mode = args.length > 0 ? args[0].toLowerCase() : "";
        if (!mode.equals("console") && !mode.equals("gui")) {
            System.out.println("Select mode:  1. Console   2. GUI (Swing)");
            System.out.print("Choice: ");
            mode = sc.hasNextLine() && sc.nextLine().trim().equals("2") ? "gui" : "console";
        }

        if (mode.equals("gui")) {
            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
                } catch (Exception ignored) { }
                new GuiApp(bot).setVisible(true);
            });
        } else {
            new ConsoleApp(bot, sc).run();
        }
    }
}
