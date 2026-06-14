/**
 * Holding.java
 * Tracks quantity and average buy price of a single stock in a portfolio.
 */
public class Holding {

    private final String symbol;
    private int    quantity;
    private double totalInvested; // used to compute avg buy price

    public Holding(String symbol, int qty, double buyPrice) {
        this.symbol        = symbol;
        this.quantity      = qty;
        this.totalInvested = qty * buyPrice;
    }

    /** Add more shares (averaging down/up). */
    public void addShares(int qty, double price) {
        totalInvested += qty * price;
        quantity      += qty;
    }

    /**
     * Remove shares on sell. Returns false if not enough shares.
     */
    public boolean removeShares(int qty) {
        if (qty > quantity) return false;
        double avgPrice  = getAvgBuyPrice();
        totalInvested   -= qty * avgPrice;
        quantity        -= qty;
        return true;
    }

    public double getAvgBuyPrice()   { return quantity == 0 ? 0 : totalInvested / quantity; }
    public double getTotalInvested() { return totalInvested; }

    public double getPnL(double currentPrice) {
        return (currentPrice - getAvgBuyPrice()) * quantity;
    }

    public double getPnLPct(double currentPrice) {
        if (totalInvested == 0) return 0;
        return (getPnL(currentPrice) / totalInvested) * 100;
    }

    public double getCurrentValue(double currentPrice) {
        return currentPrice * quantity;
    }

    public String getSymbol()   { return symbol; }
    public int    getQuantity() { return quantity; }
    public boolean isEmpty()    { return quantity == 0; }
}