// TollLog.java — self-contained, runnable
// Run: javac TollLog.java && java TollLog

import java.util.*;
import java.util.function.Consumer;

public class TollLog {

    static class LogEntry {
        double timestamp;
        String licensePlate;
        String boothType;
        int location;
        String direction;

        // Part 1 — parser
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

        // ── Part 2 — countJourneys via per-plate state machine ──
        public int countJourneys() {
            Map<String, String> state = new HashMap<>();
            int journeys = 0;
            for (LogEntry e : entries) {
                String prev = state.get(e.licensePlate);
                switch (e.boothType) {
                    case "ENTRY":
                        state.put(e.licensePlate, "ENTRY");
                        break;
                    case "MAINROAD":
                        if ("ENTRY".equals(prev) || "MAINROAD".equals(prev))
                            state.put(e.licensePlate, "MAINROAD");
                        break;
                    case "EXIT":
                        if ("ENTRY".equals(prev) || "MAINROAD".equals(prev)) {
                            journeys++;
                            state.remove(e.licensePlate);  // CRITICAL — reset
                        }
                        break;
                }
            }
            return journeys;
        }

        // ── Part 3a — per-plate journey counts ──
        public Map<String, Integer> countJourneysByPlate() {
            Map<String, String> state = new HashMap<>();
            Map<String, Integer> counts = new HashMap<>();
            for (LogEntry e : entries) {
                String prev = state.get(e.licensePlate);
                switch (e.boothType) {
                    case "ENTRY":
                        state.put(e.licensePlate, "ENTRY");
                        break;
                    case "MAINROAD":
                        if ("ENTRY".equals(prev) || "MAINROAD".equals(prev))
                            state.put(e.licensePlate, "MAINROAD");
                        break;
                    case "EXIT":
                        if ("ENTRY".equals(prev) || "MAINROAD".equals(prev)) {
                            counts.merge(e.licensePlate, 1, Integer::sum);
                            state.remove(e.licensePlate);
                        }
                        break;
                }
            }
            return counts;
        }

        // ── Part 3b — average journey duration ──
        public double averageJourneyDuration() {
            Map<String, String> state = new HashMap<>();
            Map<String, Double> entryTs = new HashMap<>();
            double sumDurations = 0.0;
            int completed = 0;
            for (LogEntry e : entries) {
                String prev = state.get(e.licensePlate);
                switch (e.boothType) {
                    case "ENTRY":
                        state.put(e.licensePlate, "ENTRY");
                        entryTs.put(e.licensePlate, e.timestamp);
                        break;
                    case "MAINROAD":
                        if ("ENTRY".equals(prev) || "MAINROAD".equals(prev))
                            state.put(e.licensePlate, "MAINROAD");
                        break;
                    case "EXIT":
                        if ("ENTRY".equals(prev) || "MAINROAD".equals(prev)) {
                            sumDurations += e.timestamp - entryTs.get(e.licensePlate);
                            completed++;
                            state.remove(e.licensePlate);
                            entryTs.remove(e.licensePlate);
                        }
                        break;
                }
            }
            return completed == 0 ? 0.0 : sumDurations / completed;
        }

        // ── Part 3c — streaming Consumer ──
        public Consumer<LogEntry> streamingCounter(int[] counterRef) {
            Map<String, String> state = new HashMap<>();
            return e -> {
                String prev = state.get(e.licensePlate);
                switch (e.boothType) {
                    case "ENTRY":
                        state.put(e.licensePlate, "ENTRY");
                        break;
                    case "MAINROAD":
                        if ("ENTRY".equals(prev) || "MAINROAD".equals(prev))
                            state.put(e.licensePlate, "MAINROAD");
                        break;
                    case "EXIT":
                        if ("ENTRY".equals(prev) || "MAINROAD".equals(prev)) {
                            counterRef[0]++;
                            state.remove(e.licensePlate);
                        }
                        break;
                }
            };
        }
    }

    // ─── Tests inline ────────────────────────────────────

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

        // Part 1 — parser sanity checks on the first entry
        LogEntry first = log.entries.get(0);
        expect(90750.191, first.timestamp, "Part 1: timestamp parsed");
        expect("JOX304",  first.licensePlate, "Part 1: plate parsed");
        expect(250,       first.location, "Part 1: location parsed");
        expect("EAST",    first.direction, "Part 1: direction parsed");
        expect("ENTRY",   first.boothType, "Part 1: boothType parsed");

        // Part 2 — countJourneys
        int journeys = log.countJourneys();
        expect(3, journeys, "Part 2: 3 total journeys");

        // Part 3a — per-plate
        Map<String, Integer> per = log.countJourneysByPlate();
        expect(1, per.get("JOX304"), "Part 3a: JOX304 = 1 journey");
        expect(2, per.get("THX138"), "Part 3a: THX138 = 2 journeys");

        // Part 3b — average duration (JOX: 91874.493-90750.191 ≈ 1124.302
        //                            THX1: 91982.102-91082.101 ≈ 900.001
        //                            THX2: 92371.302-92301.302 = 70.000
        //                            avg ≈ (1124.302 + 900.001 + 70.000) / 3 ≈ 698.101)
        double avgDur = log.averageJourneyDuration();
        System.out.printf("Part 3b: averageJourneyDuration = %.3f (expect ~698.101)%n", avgDur);
        if (Math.abs(avgDur - 698.101) > 0.01)
            throw new AssertionError("avg duration off: " + avgDur);

        // Part 3c — streaming Consumer
        int[] counter = {0};
        Consumer<LogEntry> sc = new LogFile().streamingCounter(counter);
        for (LogEntry e : log.entries) sc.accept(e);
        expect(3, counter[0], "Part 3c: streaming counter reaches 3");

        System.out.println("\nAll Toll Log tests passed ✓");
    }

    private static void expect(Object expected, Object actual, String label) {
        if (!Objects.equals(expected, actual))
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        System.out.println("✓ " + label + " → " + actual);
    }
}
