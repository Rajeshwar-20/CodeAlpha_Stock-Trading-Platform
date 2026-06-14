import java.util.ArrayList;
import java.util.List;

/**
 * Stock.java
 * Represents a single stock with live price simulation and history.
 */
public class Stock {

    private final String symbol;
    private final String companyName;
    private final String sector;
    private double currentPrice;
    private double openPrice;
    private double dayHigh;
    private double dayLow;
    private long   volume;
    private final List<Double> priceHistory = new ArrayList<>();

    private static final java.util.Random RNG = new java.util.Random();

    public Stock(String symbol, String companyName, String sector, double initialPrice) {
        this.symbol      = symbol.toUpperCase();
        this.companyName = companyName;
        this.sector      = sector;
        this.currentPrice = initialPrice;
        this.openPrice    = initialPrice;
        this.dayHigh      = initialPrice;
        this.dayLow       = initialPrice;
        this.volume       = 0;
        priceHistory.add(initialPrice);
    }

    /**
     * Simulates realistic market price movement using a bounded random walk.
     * Volatility is ±3% per tick with a slight mean-reversion tendency.
     */
    public void simulatePriceTick() {
        double volatility = 0.03;
        double change = (RNG.nextGaussian() * volatility);
        // slight mean reversion toward open price
        double meanReversion = (openPrice - currentPrice) / openPrice * 0.005;
        currentPrice = Math.max(0.01, currentPrice * (1 + change + meanReversion));
        currentPrice = Math.round(currentPrice * 100.0) / 100.0;

        if (currentPrice > dayHigh) dayHigh = currentPrice;
        if (currentPrice < dayLow)  dayLow  = currentPrice;
        priceHistory.add(currentPrice);
        if (priceHistory.size() > 30) priceHistory.remove(0); // keep last 30 ticks
    }

    public void addVolume(long qty) { this.volume += qty; }

    // ─── Computed ──────────────────────────────────────────────────────────────
    public double getDayChange()        { return currentPrice - openPrice; }
    public double getDayChangePct()     { return openPrice == 0 ? 0.0 : (getDayChange() / openPrice) * 100.0; }
    public String getTrend()            { return getDayChange() >= 0 ? "▲" : "▼"; }
    public List<Double> getPriceHistory() { return java.util.Collections.unmodifiableList(priceHistory); }

    // ─── Getters ───────────────────────────────────────────────────────────────
    public String getSymbol()       { return symbol; }
    public String getCompanyName()  { return companyName; }
    public String getSector()       { return sector; }
    public double getCurrentPrice() { return currentPrice; }
    public double getOpenPrice()    { return openPrice; }
    public double getDayHigh()      { return dayHigh; }
    public double getDayLow()       { return dayLow; }
    public long   getVolume()       { return volume; }
}