import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

public class Market {
    private final Map<String, Stock> stocks = new LinkedHashMap<>();
    private final Random random = new Random();

    public Market() {
        add(new Stock("TCS", "Tata Consultancy Services", 3900.00));
        add(new Stock("INFY", "Infosys Ltd", 1500.00));
        add(new Stock("HDFC", "HDFC Bank", 1650.00));
        add(new Stock("RELIANCE", "Reliance Industries", 2900.00));
        add(new Stock("WIPRO", "Wipro Ltd", 480.00));
        add(new Stock("ITC", "ITC Ltd", 430.00));
        add(new Stock("SBIN", "State Bank of India", 780.00));
    }

    private void add(Stock s) {
        stocks.put(s.getSymbol(), s);
    }

    public Collection<Stock> getStocks() { return stocks.values(); }

    public Stock getStock(String symbol) {
        return stocks.get(symbol == null ? null : symbol.toUpperCase());
    }

    public boolean hasStock(String symbol) {
        return getStock(symbol) != null;
    }

    /** Randomly moves every price by up to +/-3%. */
    public void simulatePriceUpdate() {
        for (Stock s : stocks.values()) {
            double pct = (random.nextDouble() * 6.0 - 3.0) / 100.0;
            double newPrice = Math.round(Math.max(1.0, s.getPrice() * (1 + pct)) * 100.0) / 100.0;
            s.setPrice(newPrice);
        }
    }

    public void restorePrice(String symbol, double price, double previous) {
        Stock s = getStock(symbol);
        if (s != null) s.restorePrice(price, previous);
    }
}
