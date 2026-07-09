// GymMembership.java — self-contained, runnable
// Run: javac GymMembership.java && java GymMembership

import java.time.Instant;
import java.util.*;

public class GymMembership {

    enum MembershipStatus { BRONZE, SILVER, GOLD }

    static class Member {
        int memberId;
        String name;
        MembershipStatus membershipStatus;

        Member(int id, String name, MembershipStatus s) {
            this.memberId = id;
            this.name = name;
            this.membershipStatus = s;
        }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Member)) return false;
            Member m = (Member) o;
            return memberId == m.memberId
                && Objects.equals(name, m.name)
                && membershipStatus == m.membershipStatus;
        }
        @Override public int hashCode() { return Objects.hash(memberId, name, membershipStatus); }
    }

    static class WorkoutSession {
        int memberId;
        Instant startTime;
        int durationMinutes;

        WorkoutSession(int memberId, Instant startTime, int durationMinutes) {
            this.memberId = memberId;
            this.startTime = startTime;
            this.durationMinutes = durationMinutes;
        }
    }

    static class Membership {
        List<Member> members = new ArrayList<>();
        private final Map<Integer, List<WorkoutSession>> sessionsByMember = new HashMap<>();

        void addMember(Member m) { members.add(m); }

        void updateMembership(int id, MembershipStatus s) {
            for (Member m : members) {
                if (m.memberId == id) { m.membershipStatus = s; return; }
            }
        }

        // ── Part 1 — FIXED (was buggy: only GOLD counted + no empty guard) ──
        Map<String, Object> getMembershipStatistics() {
            Map<String, Object> stats = new HashMap<>();
            long totalPaid = members.stream()
                .filter(m -> m.membershipStatus == MembershipStatus.GOLD
                          || m.membershipStatus == MembershipStatus.SILVER)
                .count();
            int total = members.size();
            double conversionRate = total == 0
                ? 0.0
                : (double) totalPaid / total * 100.0;
            stats.put("totalMembers", total);
            stats.put("totalPaid", totalPaid);
            stats.put("conversionRate", conversionRate);
            return stats;
        }

        // ── Part 2 — record + retrieve sessions ──
        public void recordWorkout(WorkoutSession s) {
            sessionsByMember
                .computeIfAbsent(s.memberId, k -> new ArrayList<>())
                .add(s);
        }

        public List<WorkoutSession> getMemberSessions(int memberId) {
            return sessionsByMember.getOrDefault(memberId, List.of());
        }

        // ── Part 3 — average session minutes ──
        public double getAverageSessionMinutes(int memberId) {
            List<WorkoutSession> list = getMemberSessions(memberId);
            if (list.isEmpty()) return 0.0;
            return list.stream()
                .mapToInt(s -> s.durationMinutes)
                .average()
                .orElse(0.0);
        }
    }

    // ─── Tests inline ────────────────────────────────────

    public static void main(String[] args) {
        Membership m = new Membership();
        m.addMember(new Member(1, "Alice", MembershipStatus.GOLD));
        m.addMember(new Member(2, "Bob",   MembershipStatus.SILVER));
        m.addMember(new Member(3, "Carol", MembershipStatus.SILVER));
        m.addMember(new Member(4, "Dave",  MembershipStatus.BRONZE));
        m.addMember(new Member(5, "Eve",   MembershipStatus.BRONZE));

        // Part 1 — statistics
        Map<String, Object> stats = m.getMembershipStatistics();
        expect(5, stats.get("totalMembers"), "Part 1: totalMembers");
        expect(3L, stats.get("totalPaid"),    "Part 1: totalPaid (GOLD+SILVER)");
        expect(60.0, stats.get("conversionRate"), "Part 1: conversionRate");

        // Empty gym — divide-by-zero guard
        Membership empty = new Membership();
        Map<String, Object> emptyStats = empty.getMembershipStatistics();
        expect(0.0, emptyStats.get("conversionRate"), "Part 1: empty gym conversionRate = 0.0");

        // Part 2 — record sessions
        Instant now = Instant.now();
        m.recordWorkout(new WorkoutSession(1, now, 30));
        m.recordWorkout(new WorkoutSession(1, now.plusSeconds(3600), 45));
        m.recordWorkout(new WorkoutSession(2, now, 60));

        List<WorkoutSession> aliceSessions = m.getMemberSessions(1);
        expect(2, aliceSessions.size(), "Part 2: Alice has 2 sessions");
        List<WorkoutSession> ghostSessions = m.getMemberSessions(999);
        expect(0, ghostSessions.size(), "Part 2: missing member returns empty list (not null)");

        // Part 3 — average
        double aliceAvg = m.getAverageSessionMinutes(1);
        expect(37.5, aliceAvg, "Part 3: Alice avg = (30+45)/2 = 37.5");
        double ghostAvg = m.getAverageSessionMinutes(999);
        expect(0.0, ghostAvg, "Part 3: missing member avg = 0.0");

        System.out.println("\nAll Gym Membership tests passed ✓");
    }

    private static void expect(Object expected, Object actual, String label) {
        if (!Objects.equals(expected, actual))
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        System.out.println("✓ " + label + " → " + actual);
    }
}
