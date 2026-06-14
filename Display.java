import java.util.List;
import java.util.Map;

/**
 * Display.java
 * All formatted terminal output for the trading platform.
 */
public class Display {

    // ANSI
    static final String RESET  = "\u001B[0m";
    static final String BOLD   = "\u001B[1m";
    static final String CYAN   = "\u001B[36m";
    static final String GREEN  = "\u001B[32m";
    static final String RED    = "\u001B[31m";
    static final String YELLOW = "\u001B[33m";
    static final String BLUE   = "\u001B[34m";
    static final String PURPLE = "\u001B[35m";
    static final String WHITE  = "\u001B[37m";

    // ─── Banner ────────────────────────────────────────────────────────────────
    public static void banner() {
        System.out.println(CYAN + BOLD);
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║      STOCK TRADING PLATFORM  v1.0                          ║");
        System.out.println("║      Simulated Market | Virtual Portfolio | Live P&L       ║");
        System.out.println("║      Developed by Rajeshwar                                ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println(RESET);
    }

    // ─── Menu ──────────────────────────────────────────────────────────────────
    public static void menu() {
        System.out.println(BLUE + BOLD + "\n┌─────────────── TRADING MENU ─────────────────┐" + RESET);
        System.out.println(BLUE + "│  MARKET                                      │" + RESET);
        System.out.println("│   1. Live Market Board (All Stocks)          │");
        System.out.println("│   2. View Stock Details + Price Chart        │");
        System.out.println("│   3. Market Movers (Gainers / Losers)        │");
        System.out.println(BLUE + "│  TRADING                                     │" + RESET);
        System.out.println("│   4. Buy Shares                              │");
        System.out.println("│   5. Sell Shares                             │");
        System.out.println(BLUE + "│  PORTFOLIO                                   │" + RESET);
        System.out.println("│   6. My Portfolio Overview                   │");
        System.out.println("│   7. Holdings Detail                         │");
        System.out.println("│   8. Transaction History                     │");
        System.out.println(BLUE + "│  TOOLS                                       │" + RESET);
        System.out.println("│   9. Refresh Market Prices (Simulate Tick)   │");
        System.out.println("│   0. Exit                                    │");
        System.out.println(BLUE + "└──────────────────────────────────────────────┘" + RESET);
        System.out.print(BOLD + "  Choice: " + RESET);
    }

    // ─── Market Board ──────────────────────────────────────────────────────────
    public static void marketBoard(Market market) {
        System.out.println(YELLOW + BOLD);
        System.out.println("╔══════╦════════════════════════╦═══════════╦══════════╦═════════╦═════════╦══════════╗");
        System.out.printf( "║ %-4s ║ %-22s ║ %-9s ║ %-8s ║ %-7s ║ %-7s ║ %-8s ║%n",
                "SYM", "COMPANY", "PRICE(₹)", "CHANGE", "HIGH", "LOW", "VOLUME");
        System.out.println("╠══════╬════════════════════════╬═══════════╬══════════╬═════════╬═════════╬══════════╣");
        System.out.print(RESET);

        for (Stock s : market.getAllStocks().values()) {
            String color = s.getDayChange() >= 0 ? GREEN : RED;
            System.out.printf("║ %-6s║ %-22s║ %s%-9.2f%s║ %s%-7.2f%s ║ %-7.2f ║ %-7.2f ║ %-8d ║%n",
                    s.getSymbol(),
                    truncate(s.getCompanyName(), 22),
                    BOLD, s.getCurrentPrice(), RESET,
                    color, s.getDayChange(), RESET,
                    s.getDayHigh(), s.getDayLow(), s.getVolume());
        }
        System.out.println(YELLOW + "╚══════╩════════════════════════╩═══════════╩══════════╩═════════╩═════════╩══════════╝" + RESET);
    }

    // ─── Stock Detail Card ─────────────────────────────────────────────────────
    public static void stockDetail(Stock s) {
        String color = s.getDayChange() >= 0 ? GREEN : RED;
        System.out.println(CYAN + BOLD + "\n┌──── Stock Detail ─────────────────────────────────────┐" + RESET);
        System.out.printf("│  %-14s : %s  [%s]%n", "Symbol", s.getSymbol(), s.getSector());
        System.out.printf("│  %-14s : %s%n", "Company", s.getCompanyName());
        System.out.printf("│  %-14s : ₹%.2f%n", "Current Price", s.getCurrentPrice());
        System.out.printf("│  %-14s : ₹%.2f%n", "Open Price", s.getOpenPrice());
        System.out.printf("│  %-14s : %s₹%.2f  (%s%.2f%%)%s%n",
                "Day Change", color, s.getDayChange(), s.getTrend(), s.getDayChangePct(), RESET);
        System.out.printf("│  %-14s : ₹%.2f%n", "Day High", s.getDayHigh());
        System.out.printf("│  %-14s : ₹%.2f%n", "Day Low", s.getDayLow());
        System.out.printf("│  %-14s : %d shares%n", "Volume", s.getVolume());

        // ASCII Mini Sparkline
        System.out.println("│");
        System.out.println("│  Price Sparkline (last 30 ticks):");
        System.out.print("│  ");
        printSparkline(s.getPriceHistory());
        System.out.println(CYAN + "\n└───────────────────────────────────────────────────────┘" + RESET);
    }

    // ─── Portfolio Overview ────────────────────────────────────────────────────
    public static void portfolioOverview(Portfolio p, Map<String, Stock> market) {
        double holdingsVal = p.getHoldingsValue(market);
        double totalVal    = p.getTotalValue(market);
        double pnl         = p.getOverallPnL(market);
        double pnlPct      = p.getOverallPnLPct(market);
        String pColor      = pnl >= 0 ? GREEN : RED;

        System.out.println(PURPLE + BOLD + "\n╔═══════════════ PORTFOLIO OVERVIEW ═════════════════╗" + RESET);
        System.out.printf("  %-22s : ₹%.2f%n", "Starting Capital", p.getStartBalance());
        System.out.printf("  %-22s : ₹%.2f%n", "Cash Balance", p.getCashBalance());
        System.out.printf("  %-22s : ₹%.2f%n", "Holdings Value", holdingsVal);
        System.out.printf("  %-22s : " + BOLD + "₹%.2f%n" + RESET, "Total Portfolio Value", totalVal);
        System.out.printf("  %-22s : %s%s₹%.2f  (%.2f%%)%s%n",
                "Overall P&L", pColor, BOLD, pnl, pnlPct, RESET);
        System.out.printf("  %-22s : %d%n", "Open Positions", p.getHoldings().size());
        System.out.printf("  %-22s : %d%n", "Total Transactions", p.getTransactions().size());
        System.out.println(PURPLE + "╚═════════════════════════════════════════════════════╝" + RESET);
    }

    // ─── Holdings Table ────────────────────────────────────────────────────────
    public static void holdingsTable(Portfolio p, Map<String, Stock> market) {
        if (p.getHoldings().isEmpty()) {
            info("No holdings. Start by buying some stocks!");
            return;
        }
        System.out.println(YELLOW + BOLD);
        System.out.println("╔════════╦══════╦══════════╦══════════╦══════════╦══════════╦═══════════╗");
        System.out.printf( "║ %-6s ║ %-4s ║ %-8s ║ %-8s ║ %-8s ║ %-8s ║ %-9s ║%n",
                "SYMBOL", "QTY", "AVG BUY", "CUR PRICE", "INVESTED", "CUR VAL", "P&L");
        System.out.println("╠════════╬══════╬══════════╬══════════╬══════════╬══════════╬═══════════╣");
        System.out.print(RESET);

        for (Holding h : p.getHoldings().values()) {
            Stock s    = market.get(h.getSymbol());
            if (s == null) continue;
            double pnl = h.getPnL(s.getCurrentPrice());
            String c   = pnl >= 0 ? GREEN : RED;
            System.out.printf("║ %-6s ║ %-4d ║ %-8.2f ║ %-8.2f ║ %-8.2f ║ %-8.2f ║ %s%-8.2f%s ║%n",
                    h.getSymbol(), h.getQuantity(), h.getAvgBuyPrice(),
                    s.getCurrentPrice(), h.getTotalInvested(),
                    h.getCurrentValue(s.getCurrentPrice()),
                    c, pnl, RESET);
        }
        System.out.println(YELLOW + "╚════════╩══════╩══════════╩══════════╩══════════╩══════════╩═══════════╝" + RESET);
    }

    // ─── Transaction History ───────────────────────────────────────────────────
    public static void transactionHistory(Portfolio p) {
        List<Transaction> txns = p.getTransactions();
        if (txns.isEmpty()) { info("No transactions yet."); return; }
        System.out.println(CYAN + BOLD + "\n╔═══ Transaction History ═══════════════════════════════════════════╗" + RESET);
        txns.forEach(t -> {
            String c = t.getType() == Transaction.Type.BUY ? GREEN : RED;
            System.out.printf("  %s%-4s%s  %-6s  Qty:%-4d  @₹%-9.2f  Total: ₹%.2f   [%s]%n",
                    c + BOLD, t.getType(), RESET,
                    t.getSymbol(), t.getQuantity(),
                    t.getPricePerShare(), t.getTotalValue(), t.getTimestamp());
        });
        System.out.println(CYAN + "╚═══════════════════════════════════════════════════════════════════╝" + RESET);
    }

    // ─── Market Movers ─────────────────────────────────────────────────────────
    public static void marketMovers(Market market) {
        System.out.println(GREEN + BOLD + "\n  🚀 Top 3 Gainers" + RESET);
        market.getTopGainers(3).forEach(s ->
            System.out.printf("   %-8s %-24s  %s▲ +%.2f%%  ₹%.2f%s%n",
                    s.getSymbol(), s.getCompanyName(), GREEN, s.getDayChangePct(), s.getCurrentPrice(), RESET));

        System.out.println(RED + BOLD + "\n  📉 Top 3 Losers" + RESET);
        market.getTopLosers(3).forEach(s ->
            System.out.printf("   %-8s %-24s  %s▼ %.2f%%  ₹%.2f%s%n",
                    s.getSymbol(), s.getCompanyName(), RED, s.getDayChangePct(), s.getCurrentPrice(), RESET));

        System.out.println(YELLOW + BOLD + "\n  🔥 Most Active" + RESET);
        market.getMostActive(3).forEach(s ->
            System.out.printf("   %-8s %-24s  Vol: %d%n",
                    s.getSymbol(), s.getCompanyName(), s.getVolume()));
    }

    // ─── Sparkline ─────────────────────────────────────────────────────────────
    private static void printSparkline(java.util.List<Double> prices) {
        if (prices.size() < 2) { System.out.println("  [not enough data]"); return; }
        String[] bars = {"▁","▂","▃","▄","▅","▆","▇","█"};
        double min = prices.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        double max = prices.stream().mapToDouble(Double::doubleValue).max().orElse(1);
        double range = max - min == 0 ? 1 : max - min;
        StringBuilder sb = new StringBuilder();
        for (double p : prices) {
            int idx = (int) Math.min(7, (p - min) / range * 7);
            double prev = prices.get(Math.max(0, prices.indexOf(p) - 1));
            sb.append(p >= prev ? GREEN : RED).append(bars[idx]).append(RESET);
        }
        System.out.println(sb);
    }

    // ─── Helpers ───────────────────────────────────────────────────────────────
    public static void success(String msg) { System.out.println(GREEN + BOLD + "  ✔ " + msg + RESET); }
    public static void error(String msg)   { System.out.println(RED   + BOLD + "  ✖ " + msg + RESET); }
    public static void info(String msg)    { System.out.println(BLUE  +        "  ℹ " + msg + RESET); }

    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 2) + "..";
    }


}