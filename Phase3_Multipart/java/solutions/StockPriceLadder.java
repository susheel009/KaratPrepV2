// StockPriceLadder.java — SOLUTION
// Phase 3 · Multipart · "Stock Price" (Past Interview — Citi Karat prep doc)
// Run: javac StockPriceLadder.java && java StockPriceLadder
//
// Problem statement: ../../02_question_bank.md  (search "Stock Price")
// Full walkthrough:  ../../03_solutions.md      (search "Stock Price")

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
        this.priceList.add(stockPrice);              // Part 1 FIX: add the initial price
    }

    void addPrice(StockPrice stockPrice) { priceList.add(stockPrice); }

    int getMaxPrice() {
        return priceList.stream().mapToInt(p -> p.price).max().getAsInt();
    }

    // Part 2 — earliest/latest BY TIMESTAMP (entries are NOT insertion-ordered)
    int getPriceChange() {
        StockPrice earliest = priceList.stream()
            .min(Comparator.comparingLong(p -> p.timestamp)).get();
        StockPrice latest = priceList.stream()
            .max(Comparator.comparingLong(p -> p.timestamp)).get();
        return latest.price - earliest.price;
    }

    // Part 4 — max drawdown: biggest peak-to-later-trough drop (chronological scan, running max)
    int getMaxDrawdown() {
        List<StockPrice> sorted = priceList.stream()
            .sorted(Comparator.comparingLong(p -> p.timestamp))
            .collect(Collectors.toList());
        int runningMax = Integer.MIN_VALUE, maxDrawdown = 0;
        for (StockPrice p : sorted) {
            runningMax = Math.max(runningMax, p.price);
            maxDrawdown = Math.max(maxDrawdown, runningMax - p.price);
        }
        return maxDrawdown;
    }
}

// Part 3 — cross-class container that holds many StockPriceLists
class Portfolio {
    Map<String, StockPriceList> holdings = new HashMap<>();

    void add(StockPriceList spl) { holdings.put(spl.stock.symbol, spl); }

    String getBiggestGainer() {
        return holdings.entrySet().stream()
            .max(Comparator.comparingInt(e -> e.getValue().getPriceChange()))  // reuse Part 2
            .get().getKey();
    }
}

public class StockPriceLadder {
    public static void main(String[] args) {
        Stock apple = new Stock("AAPL", "Apple Inc.");

        // Part 1 — constructor must add the initial price
        StockPriceList l1 = new StockPriceList(new StockPrice(apple, 1000L, 150));
        check(l1.getMaxPrice() == 150, "Part 1: getMaxPrice == 150 (got " + l1.getMaxPrice() + ")");

        // Part 2 — prices added OUT of chronological order
        StockPriceList l2 = new StockPriceList(new StockPrice(apple, 1000L, 150));
        l2.addPrice(new StockPrice(apple, 3000L, 100));
        l2.addPrice(new StockPrice(apple, 2000L, 200));
        check(l2.getPriceChange() == -50, "Part 2: getPriceChange == -50 (got " + l2.getPriceChange() + ")");

        // Part 3 — biggest gainer across a portfolio
        Stock google = new Stock("GOOG", "Alphabet");
        StockPriceList apl = new StockPriceList(new StockPrice(apple, 1000L, 150));
        apl.addPrice(new StockPrice(apple, 2000L, 180));   // AAPL +30
        StockPriceList gpl = new StockPriceList(new StockPrice(google, 1000L, 100));
        gpl.addPrice(new StockPrice(google, 2000L, 110));  // GOOG +10
        Portfolio p = new Portfolio();
        p.add(apl); p.add(gpl);
        check(p.getBiggestGainer().equals("AAPL"), "Part 3: biggest gainer == AAPL (got " + p.getBiggestGainer() + ")");

        // Part 4 — max drawdown over 100,150,90,200,120,60 → 200→60 = 140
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
