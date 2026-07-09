// EqualityAndBoxing.java — runnable "predict the output" drills
// Run: javac EqualityAndBoxing.java && java EqualityAndBoxing
// Predict each line's output FIRST, then run to check. Answers: ../03_solutions.md
//
// Covers: Integer/Long cache, String pool + constant folding, hashCode/equals in HashMap,
// overloaded-vs-overridden equals in List.contains.

import java.util.*;

public class EqualityAndBoxing {

    public static void main(String[] args) {
        integerCache();
        longCache();
        stringPool();
        constantFolding();
        missingHashCode();
        overloadedEquals();
    }

    // Integer autoboxing cache is -128..127
    static void integerCache() {
        Integer a = 127, b = 127, c = 128, d = 128;
        p("Integer 127==127", a == b);   // ?
        p("Integer 128==128", c == d);   // ?
        p("Integer 128.equals", c.equals(d));
    }

    static void longCache() {
        Long a = 127L, b = 127L, c = 128L, d = 128L;
        p("Long 127==127", a == b);
        p("Long 128==128", c == d);
    }

    static void stringPool() {
        String a = "hello", b = "hello", c = new String("hello");
        p("\"hello\"==\"hello\"", a == b);
        p("\"hello\"==new String", a == c);
        p("a.equals(c)", a.equals(c));
        p("a==c.intern()", a == c.intern());
    }

    // "a"+"b" is folded at compile time and interned; "a"+var is a runtime concat
    static void constantFolding() {
        String s1 = "a" + "b";     // folded → "ab" in pool
        String s2 = "ab";
        String x = "a";
        String s3 = x + "b";        // runtime StringBuilder → new object
        p("(\"a\"+\"b\")==\"ab\"", s1 == s2);
        p("(x+\"b\")==\"ab\"", s3 == s2);
    }

    static class AccountKey {
        int id;
        AccountKey(int id) { this.id = id; }
        @Override public boolean equals(Object o) {
            return o instanceof AccountKey && ((AccountKey) o).id == id;
        }
        // NOTE: hashCode() intentionally NOT overridden
    }

    static void missingHashCode() {
        Map<AccountKey, Integer> m = new HashMap<>();
        m.put(new AccountKey(1), 100);
        p("map.get(new AccountKey(1)) [no hashCode]", m.get(new AccountKey(1)));  // ?
    }

    static class Trade {
        int tradeId;
        Trade(int tradeId) { this.tradeId = tradeId; }
        // Overload, NOT override — parameter is Trade, not Object
        public boolean equals(Trade other) { return this.tradeId == other.tradeId; }
    }

    static void overloadedEquals() {
        List<Trade> trades = new ArrayList<>();
        trades.add(new Trade(123));
        p("list.contains(new Trade(123)) [overloaded equals]", trades.contains(new Trade(123)));  // ?
    }

    static void p(String label, Object val) { System.out.println(label + " => " + val); }
}
