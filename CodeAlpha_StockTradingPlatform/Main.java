import java.io.IOException;
import java.util.Scanner;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point.
 *   java Main          -> asks which mode to start
 *   java Main console  -> console mode
 *   java Main gui      -> Swing GUI mode
 */
public class Main {
    public static void main(String[] args) {
        Market market = new Market();
        TradingAccount account = new TradingAccount(TradingAccount.STARTING_BALANCE);
        DataStore store = new DataStore("data");

        try {
            if (store.load(market, account)) {
                System.out.println("Previous data loaded from the 'data' folder.");
            }
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not load saved data (starting fresh): " + e.getMessage());
        }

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
                new GuiApp(market, account, store).setVisible(true);
            });
        } else {
            new ConsoleApp(market, account, store, sc).run();
        }
    }
}
