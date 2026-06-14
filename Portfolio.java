import java.util.*;
import java.util.stream.Collectors;

/**
 * Portfolio.java
 * User's investment portfolio — balance, holdings, P&L, transaction log.
 */
public class Portfolio {

    private final String name;
    private double cashBalance;
    private double startingBalance;
    private final Map<String, Holding>     holdings     = new LinkedHashMap<>();
    private final List<Transaction>        transactions = new ArrayList<>();

    public Portfolio(String name, double initialBalance) {
        this.name            = name;
        this.cashBalance     = initialBalance;
        this.startingBalance = initialBalance;
    }

    // ─── Trading Operations ────────────────────────────────────────────────────

    /**
     * Buy shares of a stock.
     * @return error message, or null on success
     */
    public String buy(Stock stock, int quantity) {
        if (quantity <= 0) return "Quantity must be positive.";
        double cost = stock.getCurrentPrice() * quantity;
        if (cost > cashBalance)
            return String.format("Insufficient funds. Need ₹%.2f, have ₹%.2f.", cost, cashBalance);

        cashBalance -= cost;
        holdings.merge(
            stock.getSymbol(),
            new Holding(stock.getSymbol(), quantity, stock.getCurrentPrice()),
            (existing, newOne) -> { existing.addShares(quantity, stock.getCurrentPrice()); return existing; }
        );
        stock.addVolume(quantity);
        transactions.add(new Transaction(stock.getSymbol(), Transaction.Type.BUY, quantity, stock.getCurrentPrice()));
        return null; // success
    }

    /**
     * Sell shares of a stock.
     * @return error message, or null on success
     */
    public String sell(Stock stock, int quantity) {
        if (quantity <= 0) return "Quantity must be positive.";
        Holding h = holdings.get(stock.getSymbol());
        if (h == null || h.getQuantity() < quantity)
            return "Not enough shares to sell.";

        cashBalance += stock.getCurrentPrice() * quantity;
        h.removeShares(quantity);
        if (h.isEmpty()) holdings.remove(stock.getSymbol());
        stock.addVolume(quantity);
        transactions.add(new Transaction(stock.getSymbol(), Transaction.Type.SELL, quantity, stock.getCurrentPrice()));
        return null;
    }

    // ─── Analytics ─────────────────────────────────────────────────────────────

    /** Total market value of all current holdings. */
    public double getHoldingsValue(Map<String, Stock> market) {
        return holdings.values().stream()
                .mapToDouble(h -> {
                    Stock s = market.get(h.getSymbol());
                    return s != null ? h.getCurrentValue(s.getCurrentPrice()) : 0;
                }).sum();
    }

    /** Net portfolio value = cash + holdings market value. */
    public double getTotalValue(Map<String, Stock> market) {
        return cashBalance + getHoldingsValue(market);
    }

    /** Overall P&L since start. */
    public double getOverallPnL(Map<String, Stock> market) {
        return getTotalValue(market) - startingBalance;
    }

    public double getOverallPnLPct(Map<String, Stock> market) {
        return (getOverallPnL(market) / startingBalance) * 100;
    }

    // ─── Getters ───────────────────────────────────────────────────────────────
    public String                 getName()         { return name; }
    public double                 getCashBalance()  { return cashBalance; }
    public double                 getStartBalance() { return startingBalance; }
    public Map<String, Holding>   getHoldings()     { return Collections.unmodifiableMap(holdings); }
    public List<Transaction>      getTransactions() { return Collections.unmodifiableList(transactions); }
    public Holding                getHolding(String sym) { return holdings.get(sym.toUpperCase()); }
}