import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TradingAccount {
    public static final double STARTING_BALANCE = 100000.0;

    private double cashBalance;
    private final Map<String, PortfolioItem> portfolio = new LinkedHashMap<>();
    private final List<Transaction> history = new ArrayList<>();

    public TradingAccount(double startingBalance) {
        this.cashBalance = startingBalance;
    }

    public double getCashBalance() { return cashBalance; }
    public Collection<PortfolioItem> getHoldings() { return Collections.unmodifiableCollection(portfolio.values()); }
    public List<Transaction> getHistory() { return Collections.unmodifiableList(history); }

    public Transaction buyStock(Stock stock, int quantity) {
        if (quantity <= 0) throw new TradeException("Quantity must be greater than zero.");
        double cost = stock.getPrice() * quantity;
        if (cost > cashBalance) {
            throw new TradeException(String.format(
                    "Insufficient balance. Required: Rs. %,.2f, available: Rs. %,.2f", cost, cashBalance));
        }
        cashBalance -= cost;
        PortfolioItem item = portfolio.get(stock.getSymbol());
        if (item == null) {
            item = new PortfolioItem(stock.getSymbol(), 0, 0);
            portfolio.put(stock.getSymbol(), item);
        }
        item.addShares(quantity, stock.getPrice());
        Transaction t = new Transaction(Transaction.Type.BUY, stock.getSymbol(), quantity,
                stock.getPrice(), LocalDateTime.now());
        history.add(t);
        return t;
    }

    public Transaction sellStock(Stock stock, int quantity) {
        if (quantity <= 0) throw new TradeException("Quantity must be greater than zero.");
        PortfolioItem item = portfolio.get(stock.getSymbol());
        int owned = (item == null) ? 0 : item.getQuantity();
        if (quantity > owned) {
            throw new TradeException("Not enough shares. You own " + owned + " share(s) of "
                    + stock.getSymbol() + ".");
        }
        cashBalance += stock.getPrice() * quantity;
        item.removeShares(quantity);
        if (item.getQuantity() == 0) portfolio.remove(stock.getSymbol());
        Transaction t = new Transaction(Transaction.Type.SELL, stock.getSymbol(), quantity,
                stock.getPrice(), LocalDateTime.now());
        history.add(t);
        return t;
    }

    // ----- Valuation -----

    public double getHoldingsValue(Market market) {
        double total = 0;
        for (PortfolioItem item : portfolio.values()) {
            total += item.getQuantity() * market.getStock(item.getSymbol()).getPrice();
        }
        return total;
    }

    public double getInvestedAmount() {
        double total = 0;
        for (PortfolioItem item : portfolio.values()) total += item.getInvestedAmount();
        return total;
    }

    public double getProfitLoss(Market market) {
        return getHoldingsValue(market) - getInvestedAmount();
    }

    public double getTotalValue(Market market) {
        return cashBalance + getHoldingsValue(market);
    }

    /** Used by DataStore when loading saved data. */
    public void restoreState(double cash, List<PortfolioItem> items, List<Transaction> transactions) {
        this.cashBalance = cash;
        portfolio.clear();
        for (PortfolioItem i : items) portfolio.put(i.getSymbol(), i);
        history.clear();
        history.addAll(transactions);
    }
}
