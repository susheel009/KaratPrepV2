// StockPriceLadder.java — PROBLEM (attempt this; do not peek at solutions/)
// Phase 3 · Multipart · "Stock Price" (Past Interview — Citi Karat prep doc)
// Run: javac StockPriceLadder.java && java StockPriceLadder   → tests FAIL until you fix/implement.
//
// Statement: ../../02_question_bank.md  (search "Stock Price")
//
// Part 1: the failing test throws. Find & fix the bug in the production code (NOT the test).
// Part 2: implement getPriceChange().
// Part 3: implement Portfolio.getBiggestGainer().
// Part 4: implement getMaxDrawdown().

import java.util.*;
import java.util.stream.*;

class Stock {
    String symbol;
    String name;
    Stock(String symbol, String name) { this.symbol = symbol; this.name = name; }
}

class StockPrice {
    Stock stock;
    long timestamp;
    int price;
    StockPrice(Stock stock, long timestamp, int price) {
        this.stock = stock; this.timestamp = timestamp; this.price = price;
    }
}

class StockPriceList {
    Stock stock;
    List<StockPrice> priceList = new ArrayList<>();

    StockPriceList(StockPrice stockPrice) {
        this.stock = stockPrice.stock;
        // Part 1 BUG lives here.
    }

    void addPrice(StockPrice stockPrice) { priceList.add(stockPrice); }

    int getMaxPrice() {
        return priceList.stream().mapToInt(p -> p.price).max().getAsInt();
    }

    // Part 2 — TODO: latest-price minus earliest-price, BY TIMESTAMP (list is not ordered).
    int getPriceChange() {
        return 0;
    }

    // Part 4 — TODO: biggest peak-to-later-trough drop.
    int getMaxDrawdown() {
        return 0;
    }
}

class Portfolio {
    Map<String, StockPriceList> holdings = new HashMap<>();

    void add(StockPriceList spl) { holdings.put(spl.stock.symbol, spl); }

    // Part 3 — TODO: symbol with the highest getPriceChange() in the portfolio.
    String getBiggestGainer() {
        return null;
    }
}

public class StockPriceLadder {
    public static void main(String[] args) {
        Stock apple = new Stock("AAPL", "Apple Inc.");

        StockPriceList l1 = new StockPriceList(new StockPrice(apple, 1000L, 150));
        check(l1.getMaxPrice() == 150, "Part 1: getMaxPrice == 150 (got " + l1.getMaxPrice() + ")");

        StockPriceList l2 = new StockPriceList(new StockPrice(apple, 1000L, 150));
        l2.addPrice(new StockPrice(apple, 3000L, 100));
        l2.addPrice(new StockPrice(apple, 2000L, 200));
        check(l2.getPriceChange() == -50, "Part 2: getPriceChange == -50 (got " + l2.getPriceChange() + ")");

        Stock google = new Stock("GOOG", "Alphabet");
        StockPriceList apl = new StockPriceList(new StockPrice(apple, 1000L, 150));
        apl.addPrice(new StockPrice(apple, 2000L, 180));
        StockPriceList gpl = new StockPriceList(new StockPrice(google, 1000L, 100));
        gpl.addPrice(new StockPrice(google, 2000L, 110));
        Portfolio p = new Portfolio();
        p.add(apl); p.add(gpl);
        check("AAPL".equals(p.getBiggestGainer()), "Part 3: biggest gainer == AAPL (got " + p.getBiggestGainer() + ")");

        StockPriceList l4 = new StockPriceList(new StockPrice(apple, 1000L, 100));
        l4.addPrice(new StockPrice(apple, 2000L, 150));
        l4.addPrice(new StockPrice(apple, 3000L,  90));
        l4.addPrice(new StockPrice(apple, 4000L, 200));
        l4.addPrice(new StockPrice(apple, 5000L, 120));
        l4.addPrice(new StockPrice(apple, 6000L,  60));
        check(l4.getMaxDrawdown() == 140, "Part 4: getMaxDrawdown == 140 (got " + l4.getMaxDrawdown() + ")");

        System.out.println("\nAll Stock Price ladder tests passed ✓");
    }

    private static void check(boolean cond, String label) {
        if (!cond) throw new AssertionError("FAILED — " + label);
        System.out.println("✓ " + label);
    }
}
