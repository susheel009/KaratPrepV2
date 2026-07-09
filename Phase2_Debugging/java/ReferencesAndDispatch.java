// ReferencesAndDispatch.java — runnable "predict the output" drills
// Run: javac ReferencesAndDispatch.java && java ReferencesAndDispatch
// Predict FIRST, then run. Answers: ../03_solutions.md
//
// Covers: pass-by-value (reassign vs mutate), static field/method dispatch by declared type,
// String immutability (discarded return values), Thread.run() vs start().

public class ReferencesAndDispatch {

    public static void main(String[] args) throws InterruptedException {
        passByValue();
        staticDispatch();
        stringImmutability();
        runVsStart();
    }

    static class Node { String name; }
    static void reassign(Node n) { n = new Node(); n.name = "Karat"; }  // local copy only
    static void mutate(Node n) { n.name = "Karat"; }                    // affects caller

    static void passByValue() {
        Node a = new Node(); a.name = "Citi";
        reassign(a);
        p("after reassign(a)", a.name);   // still "Citi"
        Node b = new Node(); b.name = "Citi";
        mutate(b);
        p("after mutate(b)", b.name);     // "Karat"
    }

    static class Base { static String tag = "base"; static String getTag() { return tag; } }
    static class Sub extends Base { static String tag = "sub"; static String getTag() { return tag; } }

    static void staticDispatch() {
        Base b = new Sub();
        p("b.tag (static field, declared type)", b.tag);       // base
        p("b.getTag() (static method, declared type)", b.getTag());  // base
    }

    static void stringImmutability() {
        String s = "citi bank";
        s.toUpperCase();            // return value discarded
        s.replace("bank", "group"); // return value discarded
        p("String after discarded ops", s);   // unchanged
    }

    static void runVsStart() throws InterruptedException {
        Runnable task = () -> System.out.println("runVsStart => running in: " + Thread.currentThread().getName());
        Thread t = new Thread(task);
        t.run();   // synchronous on the CALLING thread — prints "main"
        Thread t2 = new Thread(task);
        t2.start(); t2.join();   // real new thread
    }

    static void p(String label, Object val) { System.out.println(label + " => " + val); }
}
