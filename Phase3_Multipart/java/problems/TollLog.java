// TollLog.java — PROBLEM (attempt this; do not peek at solutions/)
// Phase 3 · Multipart · "Highway Toll Log" (Past Interview — Citi Karat workbook)
// Run: javac TollLog.java && java TollLog   → tests FAIL until you implement.
//
// Statement: ../../02_question_bank.md  (search "Toll Log")
//
// Part 1: read the provided LogEntry(String) parser; be ready to name its failure modes.
// Part 2: implement countJourneys()  (ENTRY -> 0+ MAINROAD -> EXIT per plate).
// Part 3: implement the follow-ups (per-plate counts, average duration, streaming Consumer).

import java.util.*;
import java.util.function.Consumer;

public class TollLog {

    static class LogEntry {
        double timestamp;
        String licensePlate;
        String boothType;
        int location;
        String direction;

        // Part 1 — provided parser. Understand it; list its failure modes.
        public LogEntry(String logLine) {
            String[] tok = logLine.split(" ");
            this.timestamp = Double.parseDouble(tok[0]);
            this.licensePlate = tok[1];
            String locTok = tok[2];
            this.location = Integer.parseInt(locTok.substring(0, locTok.length() - 1));
            char dir = locTok.charAt(locTok.length() - 1);
            if (dir == 'E')      this.direction = "EAST";
            else if (dir == 'W') this.direction = "WEST";
            else throw new IllegalArgumentException("Bad direction: " + dir);
            this.boothType = tok[3];
        }
    }

    static class LogFile {
        List<LogEntry> entries = new ArrayList<>();
        public void addEntry(LogEntry e) { entries.add(e); }

        // Part 2 — TODO: count valid complete journeys across all plates; ignore orphan EXITs.
        public int countJourneys() { return 0; }

        // Part 3a — TODO
        public Map<String, Integer> countJourneysByPlate() { return new HashMap<>(); }

        // Part 3b — TODO
        public double averageJourneyDuration() { return 0.0; }

        // Part 3c — TODO: return a Consumer that increments counterRef[0] on each completed journey.
        public Consumer<LogEntry> streamingCounter(int[] counterRef) { return e -> { }; }
    }

    public static void main(String[] args) {
        String[] sampleLog = {
            "90750.191 JOX304 250E ENTRY",
            "91081.684 JOX304 260E MAINROAD",
            "91082.101 THX138 110E ENTRY",
            "91483.251 JOX304 270E MAINROAD",
            "91873.920 THX138 120E MAINROAD",
            "91874.493 JOX304 280E EXIT",
            "91982.102 THX138 290E EXIT",
            "92301.302 THX138 300E ENTRY",
            "92371.302 THX138 310E EXIT"
        };

        LogFile log = new LogFile();
        for (String line : sampleLog) log.addEntry(new LogEntry(line));

        // Part 1 — parser sanity (provided; should pass)
        LogEntry first = log.entries.get(0);
        expect(90750.191, first.timestamp, "Part 1: timestamp parsed");
        expect("JOX304",  first.licensePlate, "Part 1: plate parsed");
        expect(250,       first.location, "Part 1: location parsed");
        expect("EAST",    first.direction, "Part 1: direction parsed");

        // Part 2
        expect(3, log.countJourneys(), "Part 2: 3 total journeys");

        // Part 3
        Map<String, Integer> per = log.countJourneysByPlate();
        expect(1, per.get("JOX304"), "Part 3a: JOX304 = 1 journey");
        expect(2, per.get("THX138"), "Part 3a: THX138 = 2 journeys");

        int[] counter = {0};
        Consumer<LogEntry> sc = new LogFile().streamingCounter(counter);
        for (LogEntry e : log.entries) sc.accept(e);
        expect(3, counter[0], "Part 3c: streaming counter reaches 3");

        System.out.println("\nAll Toll Log tests passed ✓");
    }

    private static void expect(Object expected, Object actual, String label) {
        if (!Objects.equals(expected, actual)) throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        System.out.println("✓ " + label + " → " + actual);
    }
}
