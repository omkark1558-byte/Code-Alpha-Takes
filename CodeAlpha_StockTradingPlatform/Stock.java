public class Stock {
    private final String symbol;
    private final String name;
    private double price;
    private double previousPrice;

    public Stock(String symbol, String name, double price) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
        this.previousPrice = price;
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public double getPreviousPrice() { return previousPrice; }

    public void setPrice(double newPrice) {
        this.previousPrice = this.price;
        this.price = newPrice;
    }

    /** Used when loading saved data. */
    public void restorePrice(double price, double previousPrice) {
        this.price = price;
        this.previousPrice = previousPrice;
    }

    public double getChangePercent() {
        if (previousPrice == 0) return 0;
        return (price - previousPrice) / previousPrice * 100.0;
    }
}
