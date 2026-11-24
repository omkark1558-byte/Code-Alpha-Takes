/** Thrown when a buy/sell request is invalid (low balance, not enough shares, bad quantity). */
public class TradeException extends RuntimeException {
    public TradeException(String message) {
        super(message);
    }
}
