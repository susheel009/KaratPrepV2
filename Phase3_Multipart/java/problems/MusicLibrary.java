// MusicLibrary.java — PROBLEM (attempt this; do not peek at solutions/)
// Phase 3 · Multipart · "Music Streaming Analytics" (Past Interview — candidate-recalled)
// Run: javac MusicLibrary.java && java MusicLibrary   → tests FAIL until you fix/implement.
//
// Statement: ../../02_question_bank.md  (search "Music Library")
//
// Part 1: the getListenerStats test fails. Find & fix the bug in the production code.
// Part 2: implement findDuplicateGroups().

import java.util.*;

class Song {
    public int songId;
    public String title;
    public String artist;
    public int durationSeconds;
    public String description;
    public String album;
    public Integer releaseYear;
    public String genre;

    public Song(int songId, String title, String artist, int durationSeconds) {
        this(songId, title, artist, durationSeconds, null, null, null, null);
    }

    public Song(int songId, String title, String artist, int durationSeconds,
                String description, String album, Integer releaseYear, String genre) {
        this.songId = songId;
        this.title = title;
        this.artist = artist;
        this.durationSeconds = durationSeconds;
        this.description = description;
        this.album = album;
        this.releaseYear = releaseYear;
        this.genre = genre;
    }
}

class PlayEvent {
    public int playId, userId, songId, listenedSeconds, timestamp;
    public PlayEvent(int playId, int userId, int songId, int listenedSeconds, int timestamp) {
        this.playId = playId;
        this.userId = userId;
        this.songId = songId;
        this.listenedSeconds = listenedSeconds;
        this.timestamp = timestamp;
    }
}

class ListenerStats {
    public int totalPlays;
    public int uniqueSongs;
    public double completionRate;
    public ListenerStats(int totalPlays, int uniqueSongs, double completionRate) {
        this.totalPlays = totalPlays;
        this.uniqueSongs = uniqueSongs;
        this.completionRate = completionRate;
    }
}

class DedupResult {
    public int songId;
    public List<Integer> mergedIds;
    public DedupResult(int songId, List<Integer> mergedIds) {
        this.songId = songId;
        this.mergedIds = mergedIds;
    }
}

public class MusicLibrary {
    public Map<Integer, Song> songs = new HashMap<>();
    public List<PlayEvent> playEvents = new ArrayList<>();

    public void addSong(Song song) { songs.put(song.songId, song); }
    public void addPlayEvent(PlayEvent event) { playEvents.add(event); }

    private boolean isCompleted(PlayEvent event) {
        Song song = songs.get(event.songId);
        return event.listenedSeconds >= song.durationSeconds;
    }

    // ── Part 1 — getListenerStats (has a BUG) ──
    // completionRate should be completed / total as a fraction in [0.0, 1.0].
    public ListenerStats getListenerStats(int userId) {
        List<PlayEvent> userEvents = new ArrayList<>();
        for (PlayEvent e : playEvents) {
            if (e.userId == userId) userEvents.add(e);
        }

        int totalPlays = userEvents.size();

        Set<Integer> uniqueSet = new HashSet<>();
        int completed = 0;
        for (PlayEvent e : userEvents) {
            uniqueSet.add(e.songId);
            if (isCompleted(e)) completed++;
        }

        double completionRate = totalPlays == 0
            ? 0.0
            : completed / totalPlays;                 // <-- Part 1 BUG

        return new ListenerStats(totalPlays, uniqueSet.size(), completionRate);
    }

    // ── Part 2 — TODO: group duplicates (same title+artist case-insensitive + duration),
    //    keep smallest songId, mergedIds = the rest ascending, results sorted by kept id.
    public List<DedupResult> findDuplicateGroups() {
        return new ArrayList<>();
    }

    // ─── Tests ───────────────────────────────────────────
    public static void main(String[] args) {
        testGetListenerStats();
        testDedup();
        System.out.println("\nAll Music Library tests passed ✓");
    }

    static void testGetListenerStats() {
        MusicLibrary lib = new MusicLibrary();
        lib.addSong(new Song(101, "Song A", "Artist 1", 180));
        lib.addSong(new Song(102, "Song B", "Artist 2", 200));
        lib.addSong(new Song(103, "Song C", "Artist 1", 240));

        lib.addPlayEvent(new PlayEvent(1, 1, 101, 180, 1000));
        lib.addPlayEvent(new PlayEvent(2, 1, 102, 220, 1100));
        lib.addPlayEvent(new PlayEvent(3, 1, 101,  50, 1200));
        lib.addPlayEvent(new PlayEvent(4, 1, 103, 100, 1300));
        lib.addPlayEvent(new PlayEvent(5, 2, 102, 200, 2000));
        lib.addPlayEvent(new PlayEvent(6, 2, 103, 250, 2100));

        ListenerStats u1 = lib.getListenerStats(1);
        check(u1.totalPlays == 4, "P1 user1 totalPlays == 4 (got " + u1.totalPlays + ")");
        check(u1.uniqueSongs == 3, "P1 user1 uniqueSongs == 3 (got " + u1.uniqueSongs + ")");
        check(Math.abs(u1.completionRate - 0.5) < 1e-4, "P1 user1 completionRate == 0.5 (got " + u1.completionRate + ")");
    }

    static void testDedup() {
        MusicLibrary lib = new MusicLibrary();
        lib.addSong(new Song(1, "Song A", "Artist 1", 180, null, null, null, "rock"));
        lib.addSong(new Song(2, "song a", "ARTIST 1", 180, "Studio", "First Album", null, "rock"));
        lib.addSong(new Song(3, "SONG A", "artist 1", 180, "Live", "Live Album", null, null));
        lib.addSong(new Song(10, "Song B", "Artist 2", 200, null, "B Album", null, null));
        lib.addSong(new Song(11, "SONG B", "Artist 2", 200, "desc", null, null, "pop"));
        lib.addSong(new Song(20, "Song C", "Artist 3", 240));
        lib.addSong(new Song(21, "song c", "Artist 3", 240));
        lib.addSong(new Song(99, "Only Song", "Solo Artist", 300));

        List<DedupResult> r = lib.findDuplicateGroups();
        check(r.size() == 3, "P2 results size == 3 (got " + r.size() + ")");
        check(r.get(0).songId == 1 && r.get(0).mergedIds.equals(Arrays.asList(2, 3)), "P2 group [1]->[2,3]");
        check(r.get(1).songId == 10 && r.get(1).mergedIds.equals(Arrays.asList(11)), "P2 group [10]->[11]");
        check(r.get(2).songId == 20 && r.get(2).mergedIds.equals(Arrays.asList(21)), "P2 group [20]->[21]");
    }

    private static void check(boolean cond, String label) {
        if (!cond) throw new AssertionError("FAILED — " + label);
        System.out.println("✓ " + label);
    }
}
