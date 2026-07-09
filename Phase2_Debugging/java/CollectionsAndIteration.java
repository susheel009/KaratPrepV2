// CollectionsAndIteration.java — runnable "predict the output" drills
// Run: javac CollectionsAndIteration.java && java CollectionsAndIteration
// Predict FIRST, then run. Answers: ../03_solutions.md
//
// Covers: shared static list, ConcurrentModificationException, List.of immutability,
// HashMap null key, Arrays.asList(int[]), iterator misuse, consumed stream, split regex,
// TreeMap mutable key, TreeSet comparator-vs-equals.

import java.util.*;

public class CollectionsAndIteration {

    public static void main(String[] args) {
        sharedStaticList();
        concurrentModification();
        immutableListOf();
        hashMapNullKey();
        asListPrimitive();
        iteratorRemoveNoNext();
        reuseConsumedStream();
        splitOnDot();
        treeMapMutableKey();
        treeSetComparator();
    }

    static final List<Integer> LL = new ArrayList<>();
    static List<Integer> getValue(int a) { LL.add(a); return LL; }

    static void sharedStaticList() {
        p("static list 1", getValue(10));
        p("static list 2", getValue(11));
        p("static list 3", getValue(12));
    }

    static void concurrentModification() {
        List<Integer> nums = new ArrayList<>(List.of(1, 2, 3, 4));
        try {
            for (Integer n : nums) if (n % 2 == 0) nums.remove(n);
            p("remove-in-for-each", nums);
        } catch (Exception e) { p("remove-in-for-each throws", e.getClass().getSimpleName()); }
    }

    static void immutableListOf() {
        try { List.of(1, 2, 3).add(4); }
        catch (Exception e) { p("List.of(...).add throws", e.getClass().getSimpleName()); }
    }

    static void hashMapNullKey() {
        Map<String, Integer> m = new HashMap<>();
        m.put(null, 1);
        m.put(null, 2);
        p("HashMap null key size", m.size());
        p("HashMap null key get", m.get(null));
    }

    static void asListPrimitive() {
        int[] arr = {1, 2, 3};
        List<int[]> list = Arrays.asList(arr);   // ONE element: the whole int[]
        p("Arrays.asList(int[]).size", list.size());
    }

    static void iteratorRemoveNoNext() {
        Iterator<Integer> it = new ArrayList<>(List.of(1, 2, 3)).iterator();
        try { it.remove(); }
        catch (Exception e) { p("Iterator.remove before next throws", e.getClass().getSimpleName()); }
    }

    static void reuseConsumedStream() {
        var s = java.util.stream.Stream.of(1, 2, 3);
        s.forEach(x -> {});
        try { s.count(); }
        catch (Exception e) { p("reuse consumed stream throws", e.getClass().getSimpleName()); }
    }

    static void splitOnDot() {
        p("\"a.b.c\".split(\".\").length", "a.b.c".split(".").length);       // 0 — dot is regex
        p("\"a.b.c\".split(\"\\\\.\").length", "a.b.c".split("\\.").length);  // 3
    }

    static class Key { int id; Key(int id) { this.id = id; } }

    static void treeMapMutableKey() {
        Map<Key, String> m = new TreeMap<>(Comparator.comparingInt(k -> k.id));
        Key k = new Key(1);
        m.put(k, "one");
        k.id = 999;   // mutate key after insertion
        p("TreeMap get(id=1) after mutating key", m.get(new Key(1)));
    }

    static class Person { String name; int age; Person(String n, int a) { name = n; age = a; } }

    static void treeSetComparator() {
        TreeSet<Person> ts = new TreeSet<>(Comparator.comparingInt(pp -> pp.age));
        ts.add(new Person("Alice", 30));
        p("TreeSet.contains(Alice,40) [comparator by age]", ts.contains(new Person("Alice", 40)));
    }

    static void p(String label, Object val) { System.out.println(label + " => " + val); }
}
