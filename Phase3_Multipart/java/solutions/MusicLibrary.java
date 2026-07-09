// MusicLibrary.java — SOLUTION
// Phase 3 · Multipart · "Music Streaming Analytics" (Past Interview — candidate-recalled)
// Run: javac MusicLibrary.java && java MusicLibrary
//
// Problem statement: ../../02_question_bank.md  (search "Music Library")
// Full walkthrough:  ../../03_solutions.md      (search "Music Library")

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

    // ── Part 1 — getListenerStats (FIXED) ──
    // completionRate = completed / total, as a fraction in [0.0, 1.0].
    // FIX: cast to double BEFORE dividing (integer division truncates to 0/1).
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
            : (double) completed / totalPlays;

        return new ListenerStats(totalPlays, uniqueSet.size(), completionRate);
    }

    // ── Part 2 — findDuplicateGroups (MODEL ANSWER) ──
    // Duplicates: same title + artist (case-insensitive) + durationSeconds.
    // Keep smallest songId; mergedIds = the rest, ascending. Results sorted by kept id.
    public List<DedupResult> findDuplicateGroups() {
        Map<String, List<Song>> groups = new HashMap<>();
        for (Song s : songs.values()) {
            String key = s.title.toLowerCase() + "|" + s.artist.toLowerCase() + "|" + s.durationSeconds;
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
        }

        List<DedupResult> results = new ArrayList<>();
        for (List<Song> group : groups.values()) {
            if (group.size() <= 1) continue;
            group.sort(Comparator.comparingInt(s -> s.songId));
            int keptSongId = group.get(0).songId;
            List<Integer> mergedIds = new ArrayList<>();
            for (int i = 1; i < group.size(); i++) mergedIds.add(group.get(i).songId);
            results.add(new DedupResult(keptSongId, mergedIds));
        }
        results.sort(Comparator.comparingInt(r -> r.songId));
        return results;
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

        lib.addPlayEvent(new PlayEvent(1, 1, 101, 180, 1000));  // completed
        lib.addPlayEvent(new PlayEvent(2, 1, 102, 220, 1100));  // completed
        lib.addPlayEvent(new PlayEvent(3, 1, 101,  50, 1200));  // skipped
        lib.addPlayEvent(new PlayEvent(4, 1, 103, 100, 1300));  // skipped
        lib.addPlayEvent(new PlayEvent(5, 2, 102, 200, 2000));  // completed
        lib.addPlayEvent(new PlayEvent(6, 2, 103, 250, 2100));  // completed

        ListenerStats u1 = lib.getListenerStats(1);
        check(u1.totalPlays == 4, "P1 user1 totalPlays == 4 (got " + u1.totalPlays + ")");
        check(u1.uniqueSongs == 3, "P1 user1 uniqueSongs == 3 (got " + u1.uniqueSongs + ")");
        check(Math.abs(u1.completionRate - 0.5) < 1e-4, "P1 user1 completionRate == 0.5 (got " + u1.completionRate + ")");

        ListenerStats u2 = lib.getListenerStats(2);
        check(Math.abs(u2.completionRate - 1.0) < 1e-4, "P1 user2 completionRate == 1.0 (got " + u2.completionRate + ")");

        ListenerStats u3 = lib.getListenerStats(3);
        check(u3.totalPlays == 0 && u3.completionRate == 0.0, "P1 user3 empty stats");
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
