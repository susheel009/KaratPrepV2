// GymMembership.java — PROBLEM (attempt this; do not peek at solutions/)
// Phase 3 · Multipart · "Gym Membership" (Past Interview — Citi Karat workbook)
// Run: javac GymMembership.java && java GymMembership   → tests FAIL until you fix/implement.
//
// Statement: ../../02_question_bank.md  (search "Gym Membership")
//
// Part 1: getMembershipStatistics() reports the wrong paid count. Fix the production code.
// Part 2: implement recordWorkout() + getMemberSessions().
// Part 3: implement getAverageSessionMinutes().

import java.time.Instant;
import java.util.*;

public class GymMembership {

    enum MembershipStatus { BRONZE, SILVER, GOLD }

    static class Member {
        int memberId;
        String name;
        MembershipStatus membershipStatus;
        Member(int id, String name, MembershipStatus s) { this.memberId = id; this.name = name; this.membershipStatus = s; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Member)) return false;
            Member m = (Member) o;
            return memberId == m.memberId && Objects.equals(name, m.name) && membershipStatus == m.membershipStatus;
        }
        @Override public int hashCode() { return Objects.hash(memberId, name, membershipStatus); }
    }

    static class WorkoutSession {
        int memberId;
        Instant startTime;
        int durationMinutes;
        WorkoutSession(int memberId, Instant startTime, int durationMinutes) {
            this.memberId = memberId; this.startTime = startTime; this.durationMinutes = durationMinutes;
        }
    }

    static class Membership {
        List<Member> members = new ArrayList<>();

        void addMember(Member m) { members.add(m); }

        void updateMembership(int id, MembershipStatus s) {
            for (Member m : members) if (m.memberId == id) { m.membershipStatus = s; return; }
        }

        // Part 1 — BUG: paid = GOLD only (should be GOLD or SILVER); no empty-gym guard.
        Map<String, Object> getMembershipStatistics() {
            Map<String, Object> stats = new HashMap<>();
            long totalPaid = members.stream()
                .filter(m -> m.membershipStatus == MembershipStatus.GOLD)
                .count();
            double conversionRate = (double) totalPaid / members.size() * 100;
            stats.put("totalMembers", members.size());
            stats.put("totalPaid", totalPaid);
            stats.put("conversionRate", conversionRate);
            return stats;
        }

        // Part 2 — TODO: record a session; return a member's sessions (never null).
        public void recordWorkout(WorkoutSession s) { /* TODO */ }
        public List<WorkoutSession> getMemberSessions(int memberId) { return List.of(); }

        // Part 3 — TODO: average session minutes for a member (0.0 if none).
        public double getAverageSessionMinutes(int memberId) { return 0.0; }
    }

    public static void main(String[] args) {
        Membership m = new Membership();
        m.addMember(new Member(1, "Alice", MembershipStatus.GOLD));
        m.addMember(new Member(2, "Bob",   MembershipStatus.SILVER));
        m.addMember(new Member(3, "Carol", MembershipStatus.SILVER));
        m.addMember(new Member(4, "Dave",  MembershipStatus.BRONZE));
        m.addMember(new Member(5, "Eve",   MembershipStatus.BRONZE));

        Map<String, Object> stats = m.getMembershipStatistics();
        expect(5,    stats.get("totalMembers"),   "Part 1: totalMembers");
        expect(3L,   stats.get("totalPaid"),      "Part 1: totalPaid (GOLD+SILVER)");
        expect(60.0, stats.get("conversionRate"), "Part 1: conversionRate");

        Membership empty = new Membership();
        expect(0.0, empty.getMembershipStatistics().get("conversionRate"), "Part 1: empty gym conversionRate = 0.0");

        Instant now = Instant.now();
        m.recordWorkout(new WorkoutSession(1, now, 30));
        m.recordWorkout(new WorkoutSession(1, now.plusSeconds(3600), 45));
        m.recordWorkout(new WorkoutSession(2, now, 60));
        expect(2, m.getMemberSessions(1).size(), "Part 2: Alice has 2 sessions");
        expect(0, m.getMemberSessions(999).size(), "Part 2: missing member returns empty list");

        expect(37.5, m.getAverageSessionMinutes(1), "Part 3: Alice avg = 37.5");
        expect(0.0,  m.getAverageSessionMinutes(999), "Part 3: missing member avg = 0.0");

        System.out.println("\nAll Gym Membership tests passed ✓");
    }

    private static void expect(Object expected, Object actual, String label) {
        if (!Objects.equals(expected, actual)) throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        System.out.println("✓ " + label + " → " + actual);
    }
}
