// ObstacleCourse.java — PROBLEM (attempt this; do not peek at solutions/)
// Phase 3 · Multipart · "Obstacle Course" (Past Interview — Citi Karat workbook)
// Run: javac ObstacleCourse.java && java ObstacleCourse   → tests FAIL until you fix/implement.
//
// Statement: ../../02_question_bank.md  (search "Obstacle Course")
//
// Part 1: personalBest() returns the wrong value. Fix the production code.
// Part 2: implement bestOfBests().
// Part 3: implement chanceOfPersonalBest() (Monte Carlo, 10 000 trials).

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class ObstacleCourse {

    static class Course {
        final String title;
        final int obstacleCount;
        Course(String title, int obstacleCount) { this.title = title; this.obstacleCount = obstacleCount; }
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
        int getRunTime() { return obstacleTimes.stream().mapToInt(Integer::intValue).sum(); }
    }

    static class RunCollection {
        final Course course;
        List<Run> runs = new ArrayList<>();
        RunCollection(Course course) { this.course = course; }
        int getNumRuns() { return runs.size(); }
        void addRun(Run r) {
            if (!r.course.equals(course)) throw new IllegalArgumentException("Wrong course");
            runs.add(r);
        }

        // Part 1 — BUG: returns 13 (an incomplete run) instead of 17.
        int personalBest() {
            return runs.stream()
                .mapToInt(Run::getRunTime)
                .min()
                .orElse(Integer.MAX_VALUE);
        }

        // Part 2 — TODO: for each obstacle index, min time across all runs that reached it; sum.
        int bestOfBests() {
            return 0;
        }

        // Part 3 — TODO: Monte-Carlo probability the in-progress run beats personalBest().
        double chanceOfPersonalBest(Run inProgress) {
            return 0.0;
        }
    }

    public static void main(String[] args) {
        Course course = new Course("Ninja 4-obstacle", 4);
        RunCollection coll = new RunCollection(course);
        Run r1 = new Run(course); addAll(r1, 3, 4, 5, 6);   // 18, complete
        Run r2 = new Run(course); addAll(r2, 4, 4, 4, 5);   // 17, complete (PB)
        Run r3 = new Run(course); addAll(r3, 4, 5, 4, 6);   // 19, complete
        Run r4 = new Run(course); addAll(r4, 5, 5, 3);      // 13, INCOMPLETE
        coll.addRun(r1); coll.addRun(r2); coll.addRun(r3); coll.addRun(r4);

        expect(17, coll.personalBest(), "Part 1: personalBest excludes incomplete runs");
        expect(15, coll.bestOfBests(),  "Part 2: per-index min across all runs, summed");

        Run inProgress = new Run(course);
        inProgress.addObstacleTime(4);
        double chance = coll.chanceOfPersonalBest(inProgress);
        if (chance < 0.0 || chance > 1.0) throw new AssertionError("Part 3: chance out of range");

        System.out.println("\nAll Obstacle Course tests passed ✓");
    }

    private static void addAll(Run r, int... times) { for (int t : times) r.addObstacleTime(t); }

    private static void expect(int expected, int actual, String label) {
        if (expected != actual) throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        System.out.println("✓ " + label + " → " + actual);
    }
}
