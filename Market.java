import java.util.*;
import java.util.stream.Collectors;

/**
 * Market.java
 * Manages the simulated stock exchange — all listed stocks, price ticks.
 */
public class Market {

    private final Map<String, Stock> stocks = new LinkedHashMap<>();

    public Market() {
        // Pre-load 12 realistic Indian-style stocks across sectors
        add("RELIND",  "Reliance Industries",     "Energy",       2850.00);
        add("TECHSOL", "TechSol Infosystems",      "Technology",   3420.50);
        add("BANKPRO", "BankPro Financial",        "Banking",       780.25);
        add("PHARMAX", "PharmaX Healthcare",       "Pharma",        645.75);
        add("AUTOCAP", "AutoCap Motors",           "Automobile",    540.00);
        add("STEELCO", "SteelCo Industries",       "Metal",         128.40);
        add("GRIDPOW", "GridPower Energy",         "Power",         210.60);
        add("FMCGBIG", "FMCG BigBrand Ltd",        "FMCG",          490.20);
        add("REALTOP", "RealTop Infrastructure",   "Realty",         87.30);
        add("ITGIANT", "IT Giant Corp",            "Technology",   1760.00);
        add("GOLDMIN", "GoldMin Resources",        "Mining",        310.50);
        add("AEROJET", "AeroJet Aviation",         "Aviation",      425.00);
    }

    private void add(String sym, String name, String sector, double price) {
        stocks.put(sym, new Stock(sym, name, sector, price));
    }

    /** Simulate one market tick — all prices move. */
    public void tick() {
        stocks.values().forEach(Stock::simulatePriceTick);
    }

    /** Simulate N ticks to warm up the price history. */
    public void warmUp(int ticks) {
        for (int i = 0; i < ticks; i++) tick();
    }

    public Stock getStock(String symbol)           { return stocks.get(symbol.toUpperCase()); }
    public Map<String, Stock> getAllStocks()        { return Collections.unmodifiableMap(stocks); }
    public boolean exists(String symbol)           { return stocks.containsKey(symbol.toUpperCase()); }

    /** Top gainers of the session. */
    public List<Stock> getTopGainers(int n) {
        return stocks.values().stream()
                .sorted(Comparator.comparingDouble(Stock::getDayChangePct).reversed())
                .limit(n).collect(Collectors.toList());
    }

    /** Top losers of the session. */
    public List<Stock> getTopLosers(int n) {
        return stocks.values().stream()
                .sorted(Comparator.comparingDouble(Stock::getDayChangePct))
                .limit(n).collect(Collectors.toList());
    }

    /** Most traded by volume. */
    public List<Stock> getMostActive(int n) {
        return stocks.values().stream()
                .sorted(Comparator.comparingLong(Stock::getVolume).reversed())
                .limit(n).collect(Collectors.toList());
    }
}