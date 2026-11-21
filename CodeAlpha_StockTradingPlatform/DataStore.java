import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/** Saves/loads market prices, balance, holdings and transactions as CSV files. */
public class DataStore {
    private final Path dir;

    public DataStore(String directory) {
        this.dir = Paths.get(directory);
    }

    public void save(Market market, TradingAccount account) throws IOException {
        Files.createDirectories(dir);

        List<String> m = new ArrayList<>();
        m.add("symbol,name,price,previousPrice");
        for (Stock s : market.getStocks()) {
            m.add(s.getSymbol() + "," + s.getName() + "," + s.getPrice() + "," + s.getPreviousPrice());
        }
        write("market.csv", m);

        List<String> a = new ArrayList<>();
        a.add("cashBalance");
        a.add(String.valueOf(account.getCashBalance()));
        write("account.csv", a);

        List<String> p = new ArrayList<>();
        p.add("symbol,quantity,avgBuyPrice");
        for (PortfolioItem i : account.getHoldings()) {
            p.add(i.getSymbol() + "," + i.getQuantity() + "," + i.getAvgBuyPrice());
        }
        write("portfolio.csv", p);

        List<String> t = new ArrayList<>();
        t.add("type,symbol,quantity,price,timestamp");
        for (Transaction tx : account.getHistory()) t.add(tx.toCsv());
        write("transactions.csv", t);
    }

    /** @return true if saved data existed and was loaded. */
    public boolean load(Market market, TradingAccount account) throws IOException {
        Path accountFile = dir.resolve("account.csv");
        if (!Files.exists(accountFile)) return false;

        Path marketFile = dir.resolve("market.csv");
        if (Files.exists(marketFile)) {
            for (String line : dataLines(marketFile)) {
                String[] p = line.split(",");
                market.restorePrice(p[0], Double.parseDouble(p[2]), Double.parseDouble(p[3]));
            }
        }

        double cash = Double.parseDouble(dataLines(accountFile).get(0).trim());

        List<PortfolioItem> items = new ArrayList<>();
        Path portfolioFile = dir.resolve("portfolio.csv");
        if (Files.exists(portfolioFile)) {
            for (String line : dataLines(portfolioFile)) {
                String[] p = line.split(",");
                items.add(new PortfolioItem(p[0], Integer.parseInt(p[1]), Double.parseDouble(p[2])));
            }
        }

        List<Transaction> txs = new ArrayList<>();
        Path txFile = dir.resolve("transactions.csv");
        if (Files.exists(txFile)) {
            for (String line : dataLines(txFile)) txs.add(Transaction.fromCsv(line));
        }

        account.restoreState(cash, items, txs);
        return true;
    }

    private void write(String file, List<String> lines) throws IOException {
        Files.write(dir.resolve(file), lines, StandardCharsets.UTF_8);
    }

    /** Reads a CSV file and skips the header row and blank lines. */
    private List<String> dataLines(Path file) throws IOException {
        List<String> all = Files.readAllLines(file, StandardCharsets.UTF_8);
        List<String> out = new ArrayList<>();
        for (int i = 1; i < all.size(); i++) {
            String l = all.get(i).trim();
            if (!l.isEmpty()) out.add(l);
        }
        return out;
    }
}
