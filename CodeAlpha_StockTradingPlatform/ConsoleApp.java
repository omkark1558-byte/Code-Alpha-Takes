import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ConsoleApp {
    private final Market market;
    private final TradingAccount account;
    private final DataStore store;
    private final Scanner sc;

    public ConsoleApp(Market market, TradingAccount account, DataStore store, Scanner sc) {
        this.market = market;
        this.account = account;
        this.store = store;
        this.sc = sc;
    }

    public void run() {
        System.out.println("\n=========== STOCK TRADING PLATFORM (Console) ===========");
        try {
            boolean running = true;
            while (running) {
                System.out.printf("%nCash Balance: Rs. %,.2f%n", account.getCashBalance());
                System.out.println("1. View market prices");
                System.out.println("2. Refresh (simulate) prices");
                System.out.println("3. Buy stock");
                System.out.println("4. Sell stock");
                System.out.println("5. View portfolio");
                System.out.println("6. Transaction history");
                System.out.println("7. Save & exit");
                int choice = readInt("Choose an option (1-7): ", 1, 7);
                switch (choice) {
                    case 1: showMarket(); break;
                    case 2: market.simulatePriceUpdate(); save(); System.out.println("Prices updated."); showMarket(); break;
                    case 3: trade(true); break;
                    case 4: trade(false); break;
                    case 5: showPortfolio(); break;
                    case 6: showHistory(); break;
                    default: running = false;
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput ended.");
        }
        save();
        System.out.println("Data saved. Goodbye!");
    }

    private void showMarket() {
        System.out.println("\n---------------------- MARKET ----------------------");
        System.out.printf("%-10s %-27s %12s %9s%n", "Symbol", "Company", "Price (Rs.)", "Change");
        for (Stock s : market.getStocks()) {
            System.out.printf("%-10s %-27s %,12.2f %+8.2f%%%n",
                    s.getSymbol(), s.getName(), s.getPrice(), s.getChangePercent());
        }
    }

    private void trade(boolean buy) {
        showMarket();
        Stock stock = readStock();
        System.out.printf("%s current price: Rs. %,.2f%n", stock.getSymbol(), stock.getPrice());
        int qty = readInt("Quantity: ", 1, 1_000_000);
        try {
            Transaction t = buy ? account.buyStock(stock, qty) : account.sellStock(stock, qty);
            System.out.printf("%s successful: %d x %s @ Rs. %,.2f = Rs. %,.2f%n",
                    buy ? "BUY" : "SELL", t.getQuantity(), t.getSymbol(), t.getPrice(), t.getTotal());
            save();
        } catch (TradeException e) {
            System.out.println("Trade failed: " + e.getMessage());
        }
    }

    private void showPortfolio() {
        System.out.println("\n------------------------ PORTFOLIO ------------------------");
        if (account.getHoldings().isEmpty()) {
            System.out.println("You do not own any stocks yet.");
        } else {
            System.out.printf("%-10s %5s %11s %11s %13s %12s%n",
                    "Symbol", "Qty", "Avg Buy", "LTP", "Value", "P/L");
            for (PortfolioItem i : account.getHoldings()) {
                double ltp = market.getStock(i.getSymbol()).getPrice();
                double value = ltp * i.getQuantity();
                double pl = value - i.getInvestedAmount();
                System.out.printf("%-10s %5d %,11.2f %,11.2f %,13.2f %+,12.2f%n",
                        i.getSymbol(), i.getQuantity(), i.getAvgBuyPrice(), ltp, value, pl);
            }
        }
        System.out.println("-----------------------------------------------------------");
        System.out.printf("Cash Balance    : Rs. %,.2f%n", account.getCashBalance());
        System.out.printf("Holdings Value  : Rs. %,.2f%n", account.getHoldingsValue(market));
        System.out.printf("Total Value     : Rs. %,.2f%n", account.getTotalValue(market));
        System.out.printf("Profit / Loss   : Rs. %+,.2f%n", account.getProfitLoss(market));
    }

    private void showHistory() {
        List<Transaction> list = account.getHistory();
        System.out.println("\n-------------------- TRANSACTION HISTORY --------------------");
        if (list.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        System.out.printf("%-20s %-5s %-10s %5s %11s %13s%n", "Time", "Type", "Symbol", "Qty", "Price", "Total");
        for (Transaction t : list) {
            System.out.printf("%-20s %-5s %-10s %5d %,11.2f %,13.2f%n", t.getFormattedTime(),
                    t.getType(), t.getSymbol(), t.getQuantity(), t.getPrice(), t.getTotal());
        }
    }

    private void save() {
        try {
            store.save(market, account);
        } catch (java.io.IOException e) {
            System.out.println("Warning: could not save data: " + e.getMessage());
        }
    }

    // ----- input helpers -----

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(line);
                if (v >= min && v <= max) return v;
                System.out.println("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private Stock readStock() {
        while (true) {
            System.out.print("Enter stock symbol: ");
            String sym = sc.nextLine().trim().toUpperCase();
            if (market.hasStock(sym)) return market.getStock(sym);
            System.out.println("Unknown symbol. Try again.");
        }
    }
}
