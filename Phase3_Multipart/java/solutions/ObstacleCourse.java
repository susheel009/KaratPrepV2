// ObstacleCourse.java — self-contained, runnable
// Run: javac ObstacleCourse.java && java ObstacleCourse
// Or paste into IntelliJ Scratch and click Run.

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class ObstacleCourse {

    // ─── Domain classes ──────────────────────────────────

    static class Course {
        final String title;
        final int obstacleCount;

        Course(String title, int obstacleCount) {
            this.title = title;
            this.obstacleCount = obstacleCount;
        }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Course)) return false;
            Course c = (Course) o;
            return obstacleCount == c.obstacleCount && Objects.equals(title, c.title);
        }
        @Override public int hashCode() { return Objects.hash(title, obstacleCount); }
    }

    static class Run {
        final Course course;
        boolean complete;
        List<Integer> obstacleTimes = new ArrayList<>();

        Run(Course course) { this.course = course; }

        void addObstacleTime(int t) {
            if (complete) throw new IllegalStateException("Run complete");
            obstacleTimes.add(t);
            if (obstacleTimes.size() == course.obstacleCount) complete = true;
        }

        int getRunTime() {
            return obstacleTimes.stream().mapToInt(Integer::intValue).sum();
        }
    }

    static class RunCollection {
        final Course course;
        List<Run> runs = new ArrayList<>();

        RunCollection(Course course) { this.course = course; }

        int getNumRuns() { return runs.size(); }

        void addRun(Run r) {
            if (!r.course.equals(course))
                throw new IllegalArgumentException("Wrong course");
            runs.add(r);
        }

        // ── Part 1 — FIXED (was buggy: no filter for complete) ──
        int personalBest() {
            return runs.stream()
                .filter(r -> r.complete)                     // (a) exclude incomplete
                .mapToInt(Run::getRunTime)                   // (b) Run → int
                .min()                                       // (c) OptionalInt
                .orElse(Integer.MAX_VALUE);                  // (d) sentinel if empty
        }

        // ── Part 2 — bestOfBests ──
        int bestOfBests() {
            int total = 0;
            for (int i = 0; i < course.obstacleCount; i++) {
                int minTime = Integer.MAX_VALUE;             // reset per index
                for (Run r : runs) {
                    if (i < r.obstacleTimes.size()
                        && r.obstacleTimes.get(i) < minTime) {
                        minTime = r.obstacleTimes.get(i);
                    }
                }
                total += minTime;
            }
            return total;
        }

        // ── Part 3 — Monte Carlo chanceOfPersonalBest ──
        double chanceOfPersonalBest(Run inProgress) {
            final int TRIALS = 10_000;
            final int pb = personalBest();
            final int done = inProgress.obstacleTimes.size();
            final int total = course.obstacleCount;
            final int base = inProgress.getRunTime();

            // Precompute pool ONCE: per obstacle index, an int[] of observed times
            List<int[]> pool = new ArrayList<>();
            for (int i = 0; i < total; i++) {
                List<Integer> pi = new ArrayList<>();
                for (Run r : runs) {
                    if (i < r.obstacleTimes.size()) pi.add(r.obstacleTimes.get(i));
                }
                int[] arr = new int[pi.size()];
                for (int k = 0; k < arr.length; k++) arr[k] = pi.get(k);
                pool.add(arr);
            }

            var rand = ThreadLocalRandom.current();
            int hits = 0;
            for (int t = 0; t < TRIALS; t++) {
                int simTime = base;
                for (int i = done; i < total; i++) {
                    int[] arr = pool.get(i);
                    simTime += arr[rand.nextInt(arr.length)];
                }
                if (simTime <= pb) hits++;
            }
            return (double) hits / TRIALS;
        }
    }

    // ─── Tests inline ────────────────────────────────────

    public static void main(String[] args) {
        Course course = new Course("Ninja 4-obstacle", 4);
        RunCollection coll = new RunCollection(course);

        // Sample data — matches the workbook
        Run r1 = new Run(course); addAll(r1, 3, 4, 5, 6);   // 18, complete
        Run r2 = new Run(course); addAll(r2, 4, 4, 4, 5);   // 17, complete (PB)
        Run r3 = new Run(course); addAll(r3, 4, 5, 4, 6);   // 19, complete
        Run r4 = new Run(course); addAll(r4, 5, 5, 3);      // 13, INCOMPLETE
        coll.addRun(r1); coll.addRun(r2); coll.addRun(r3); coll.addRun(r4);

        // Part 1 — personalBest
        int pb = coll.personalBest();
        expect(17, pb, "Part 1: personalBest excludes incomplete runs");

        // Part 2 — bestOfBests
        int bob = coll.bestOfBests();
        expect(15, bob, "Part 2: per-index min across all runs, summed");

        // Part 3 — chanceOfPersonalBest (probabilistic — check reasonable range)
        Run inProgress = new Run(course);
        inProgress.addObstacleTime(4);   // done=1, base=4
        double chance = coll.chanceOfPersonalBest(inProgress);
        System.out.printf("Part 3: chanceOfPersonalBest = %.3f (expect 0..1)%n", chance);
        if (chance < 0.0 || chance > 1.0) throw new AssertionError("out of range");

        System.out.println("\nAll Obstacle Course tests passed ✓");
    }

    private static void addAll(Run r, int... times) {
        for (int t : times) r.addObstacleTime(t);
    }

    private static void expect(int expected, int actual, String label) {
        if (expected != actual)
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        System.out.println("✓ " + label + " → " + actual);
    }
}
