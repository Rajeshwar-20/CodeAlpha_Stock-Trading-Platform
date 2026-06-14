import java.util.Scanner;

public class Main {

    private static final Scanner   sc        = new Scanner(System.in);
    private static final Market    market    = new Market();
    private static final Portfolio portfolio = new Portfolio("My Portfolio", 100_000.00);

    public static void main(String[] args) {
        Display.banner();
        market.warmUp(15); // simulate 15 price ticks so history is populated
        Display.info("Market warmed up. Starting balance: ₹1,00,000.00");
        Display.info("12 stocks listed across Energy, Tech, Banking, Pharma and more.\n");

        boolean running = true;
        while (running) {
            Display.menu();
            String choice = sc.nextLine().trim();
            System.out.println();

            switch (choice) {
                case "1" -> Display.marketBoard(market);
                case "2" -> viewStockDetail();
                case "3" -> Display.marketMovers(market);
                case "4" -> buyShares();
                case "5" -> sellShares();
                case "6" -> Display.portfolioOverview(portfolio, market.getAllStocks());
                case "7" -> Display.holdingsTable(portfolio, market.getAllStocks());
                case "8" -> Display.transactionHistory(portfolio);
                case "9" -> { market.tick(); Display.success("Market refreshed — prices updated!"); }
                case "0" -> {
                    running = false;
                    Display.portfolioOverview(portfolio, market.getAllStocks());
                    System.out.println(Display.CYAN + Display.BOLD +
                            "\n  Thank you for trading! Goodbye.\n" + Display.RESET);
                }
                default  -> Display.error("Invalid option. Enter 0–9.");
            }
        }
        sc.close();
    }

    // ─── Option Handlers ───────────────────────────────────────────────────────

    private static void viewStockDetail() {
        System.out.print("  Enter stock symbol (e.g. TECHSOL): ");
        String sym = sc.nextLine().trim().toUpperCase();
        Stock s = market.getStock(sym);
        if (s == null) Display.error("Stock not found. Type '1' to see all symbols.");
        else           Display.stockDetail(s);
    }

    private static void buyShares() {
        System.out.println(Display.BOLD + "  ── Buy Shares ──" + Display.RESET);
        Display.info("Cash available: ₹" + String.format("%.2f", portfolio.getCashBalance()));
        System.out.print("  Stock symbol: ");
        String sym = sc.nextLine().trim().toUpperCase();
        Stock s = market.getStock(sym);
        if (s == null) { Display.error("Stock not found."); return; }

        System.out.printf("  Current price: ₹%.2f%n", s.getCurrentPrice());
        System.out.print("  Quantity to buy: ");
        try {
            int qty = Integer.parseInt(sc.nextLine().trim());
            double cost = s.getCurrentPrice() * qty;
            System.out.printf("  Total cost: ₹%.2f — Confirm? (yes/no): ", cost);
            if (!sc.nextLine().trim().equalsIgnoreCase("yes")) {
                Display.info("Purchase cancelled."); return;
            }
            String err = portfolio.buy(s, qty);
            if (err != null) Display.error(err);
            else Display.success("Bought " + qty + " shares of " + sym + " @ ₹" + String.format("%.2f", s.getCurrentPrice()));
        } catch (NumberFormatException e) {
            Display.error("Invalid quantity.");
        }
    }

    private static void sellShares() {
        System.out.println(Display.BOLD + "  ── Sell Shares ──" + Display.RESET);
        if (portfolio.getHoldings().isEmpty()) { Display.info("No holdings to sell."); return; }

        // Show current holdings first
        Display.holdingsTable(portfolio, market.getAllStocks());
        System.out.print("  Stock symbol to sell: ");
        String sym = sc.nextLine().trim().toUpperCase();
        Stock s = market.getStock(sym);
        if (s == null) { Display.error("Stock not found."); return; }

        Holding h = portfolio.getHolding(sym);
        if (h == null) { Display.error("You don't own this stock."); return; }

        System.out.printf("  You own %d shares @ avg ₹%.2f | Current: ₹%.2f%n",
                h.getQuantity(), h.getAvgBuyPrice(), s.getCurrentPrice());
        System.out.print("  Quantity to sell: ");
        try {
            int qty = Integer.parseInt(sc.nextLine().trim());
            double proceeds = s.getCurrentPrice() * qty;
            System.out.printf("  Total proceeds: ₹%.2f — Confirm? (yes/no): ", proceeds);
            if (!sc.nextLine().trim().equalsIgnoreCase("yes")) {
                Display.info("Sale cancelled."); return;
            }
            String err = portfolio.sell(s, qty);
            if (err != null) Display.error(err);
            else Display.success("Sold " + qty + " shares of " + sym + " @ ₹" + String.format("%.2f", s.getCurrentPrice()));
        } catch (NumberFormatException e) {
            Display.error("Invalid quantity.");
        }
    }
}