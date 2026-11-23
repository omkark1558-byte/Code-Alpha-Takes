public class PortfolioItem {
    private final String symbol;
    private int quantity;
    private double avgBuyPrice;

    public PortfolioItem(String symbol, int quantity, double avgBuyPrice) {
        this.symbol = symbol;
        this.quantity = quantity;
        this.avgBuyPrice = avgBuyPrice;
    }

    public String getSymbol() { return symbol; }
    public int getQuantity() { return quantity; }
    public double getAvgBuyPrice() { return avgBuyPrice; }
    public double getInvestedAmount() { return quantity * avgBuyPrice; }

    /** Adds shares and recalculates the weighted average buy price. */
    public void addShares(int qty, double price) {
        double totalCost = avgBuyPrice * quantity + price * qty;
        quantity += qty;
        avgBuyPrice = totalCost / quantity;
    }

    public void removeShares(int qty) {
        quantity -= qty;
    }
}
