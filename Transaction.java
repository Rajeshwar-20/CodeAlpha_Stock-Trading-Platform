import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Transaction.java
 * Immutable record of a single BUY or SELL operation.
 */
public class Transaction {

    public enum Type { BUY, SELL }

    private final String    symbol;
    private final Type      type;
    private final int       quantity;
    private final double    pricePerShare;
    private final double    totalValue;
    private final String    timestamp;

    public Transaction(String symbol, Type type, int quantity, double pricePerShare) {
        this.symbol        = symbol;
        this.type          = type;
        this.quantity      = quantity;
        this.pricePerShare = pricePerShare;
        this.totalValue    = quantity * pricePerShare;
        this.timestamp     = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
    }

    public String getSymbol()         { return symbol; }
    public Type   getType()           { return type; }
    public int    getQuantity()       { return quantity; }
    public double getPricePerShare()  { return pricePerShare; }
    public double getTotalValue()     { return totalValue; }
    public String getTimestamp()      { return timestamp; }

    @Override
    public String toString() {
        return String.format("[%s] %s %s | Qty: %d | @₹%.2f | Total: ₹%.2f",
                timestamp, type, symbol, quantity, pricePerShare, totalValue);
    }
}