import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    public enum Type { BUY, SELL }

    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final Type type;
    private final String symbol;
    private final int quantity;
    private final double price;
    private final LocalDateTime timestamp;

    public Transaction(Type type, String symbol, int quantity, double price, LocalDateTime timestamp) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.timestamp = timestamp;
    }

    public Type getType() { return type; }
    public String getSymbol() { return symbol; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public double getTotal() { return quantity * price; }
    public String getFormattedTime() { return timestamp.format(DISPLAY); }

    public String toCsv() {
        return type + "," + symbol + "," + quantity + "," + price + "," + timestamp;
    }

    public static Transaction fromCsv(String line) {
        String[] p = line.split(",");
        return new Transaction(Type.valueOf(p[0]), p[1], Integer.parseInt(p[2]),
                Double.parseDouble(p[3]), LocalDateTime.parse(p[4]));
    }
}
