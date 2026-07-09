// ExceptionsAndControlFlow.java — runnable "predict the output" drills
// Run: javac ExceptionsAndControlFlow.java && java ExceptionsAndControlFlow
// Predict FIRST, then run. Answers: ../03_solutions.md
//
// Covers: finally overrides return, finally value snapshot, autoboxing NPE, printf/format
// mismatches, static-vs-instance init order, try-with-resources ctor throw, int overflow,
// parseInt whitespace, BigDecimal(double).

import java.io.*;
import java.math.BigDecimal;

public class ExceptionsAndControlFlow {

    public static void main(String[] args) {
        p("finally overrides return", finallyOverrides());
        p("finally value snapshot", finallySnapshot());
        autoboxNpe();
        printfTooFewArgs();
        formatTypeMismatch();
        System.out.print("init order => ");
        new AppConfig();                 // prints 1 2 3
        System.out.println();
        twrConstructorThrows();
        intOverflow();
        parseIntWhitespace();
        bigDecimalFromDouble();
    }

    static int finallyOverrides() {
        try { return 1; } catch (Exception e) { return 2; } finally { return 3; }  // → 3
    }

    static int finallySnapshot() {
        int x = 0;
        try { x = 1; return x; } finally { x = 2; }   // → 1 (return value snapshotted)
    }

    static Integer defaultMultiplier;   // null
    static void autoboxNpe() {
        try { int r = 5 * defaultMultiplier; p("5 * (null Integer)", r); }
        catch (Exception e) { p("5 * (null Integer) throws", e.getClass().getSimpleName()); }
    }

    static void printfTooFewArgs() {
        try { String.format("%s%s", "hi"); }   // two specifiers, one arg
        catch (Exception e) { p("format too few args throws", e.getClass().getSimpleName()); }
    }

    static void formatTypeMismatch() {
        try { String.format("Price: %d", "42"); }
        catch (Exception e) { p("String.format(%d, String) throws", e.getClass().getSimpleName()); }
    }

    static class AppConfig {
        static { System.out.print("1 "); }   // once, at class load
        { System.out.print("2 "); }           // every construction, before ctor body
        AppConfig() { System.out.print("3 "); }
    }

    static class FailingReader extends Reader {
        FailingReader() { throw new RuntimeException("boom"); }
        public int read(char[] b, int off, int len) { return -1; }
        public void close() { System.out.println("(close ran)"); }
    }
    static void twrConstructorThrows() {
        try (Reader r = new FailingReader()) { r.read(); }
        catch (Exception e) { p("try-with-resources ctor throws; close ran?", "no — " + e.getMessage()); }
    }

    static void intOverflow() {
        long millis = 1000 * 60 * 60 * 24 * 30;   // int arithmetic overflows before widening
        p("1000*60*60*24*30 (int math)", millis);
        long fixed = 1000L * 60 * 60 * 24 * 30;
        p("1000L*60*60*24*30", fixed);
    }

    static void parseIntWhitespace() {
        try { Integer.parseInt("  42  "); }
        catch (Exception e) { p("parseInt(\"  42  \") throws", e.getClass().getSimpleName()); }
    }

    static void bigDecimalFromDouble() {
        p("new BigDecimal(0.1)", new BigDecimal(0.1));
        p("new BigDecimal(\"0.1\")", new BigDecimal("0.1"));
        p("(0.1 double) .equals (\"0.1\")", new BigDecimal(0.1).equals(new BigDecimal("0.1")));
    }

    static void p(String label, Object val) { System.out.println(label + " => " + val); }
}
