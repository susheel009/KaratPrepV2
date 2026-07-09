
/*
================================================================================
 KARAT-STYLE CODING PROBLEM — MUSIC STREAMING ANALYTICS
================================================================================

We are building the analytics back-end for a music streaming platform. The system
tracks songs and play events. A play is "completed" when listenedSeconds >= the
song's duration, and "skipped" otherwise.

--------------------------------------------------------------------------------
PART 1 — Read and Debug
--------------------------------------------------------------------------------
1-1) Read through and understand the code below. Feel free to run it.
1-2) The test for MusicLibrary is not passing due to bugs in the code.
     Make the necessary changes to MusicLibrary to fix the bugs.

--------------------------------------------------------------------------------
PART 2 — Deduplicate the Catalog
--------------------------------------------------------------------------------
We've discovered that the catalog has accumulated duplicate Song records from
multiple data feeds. We need to deduplicate.

Two songs are duplicates if they have:
  - the same title           (case-insensitive)
  - the same artist          (case-insensitive)
  - the same durationSeconds
You may assume all songIds are unique.

For each group of duplicates, we keep ONE song: the one with the smallest songId.

The DedupResult class is provided below:
  - songId:    the songId of the song that was kept
  - mergedIds: list of songIds merged into it,
               sorted ascending (does NOT include songId itself)

Add a function to MusicLibrary:

2.1) findDuplicateGroups():
     Return the list of DedupResult objects, sorted by songId ascending,
     for all groups of duplicates.

To assist you in testing the new function, we have provided the testDedup test.
================================================================================
*/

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
        this.songId = songId;
        this.title = title;
        this.artist = artist;
        this.durationSeconds = durationSeconds;
        this.description = null;
        this.album = null;
        this.releaseYear = null;
        this.genre = null;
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
    public int playId;
    public int userId;
    public int songId;
    public int listenedSeconds;
    public int timestamp;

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

class MusicLibrary {
    public Map<Integer, Song> songs;
    public List<PlayEvent> playEvents;

    public MusicLibrary() {
        songs = new HashMap<>();
        playEvents = new ArrayList<>();
    }

    public void addSong(Song song) {
        songs.put(song.songId, song);
    }

    public void addPlayEvent(PlayEvent event) {
        playEvents.add(event);
    }

    private boolean isCompleted(PlayEvent event) {
        // A play is completed when listenedSeconds reaches the song's duration.
        Song song = songs.get(event.songId);
        return event.listenedSeconds >= song.durationSeconds;
    }

    /*
     * ------------------------------------------------------------------------
     * PART 1 — getListenerStats (with bug fix)
     * ------------------------------------------------------------------------
     * Return statistics for a single user:
     *   totalPlays:     total number of play events by this user
     *   uniqueSongs:    number of distinct songs this user has played
     *                   (including skipped plays)
     *   completionRate: fraction of this user's plays that were completed,
     *                   expressed as a value between 0.0 and 1.0
     *
     * BUG in original snippet: completionRate divided by userEvents.size()
     * but conditional guarded totalPlays == 0. That was actually consistent,
     * BUT the more common bug pattern in Karat variants is dividing by
     * playEvents.size() (all users) instead of userEvents.size(). Fix ensures
     * we always divide by this user's total plays.
     * ------------------------------------------------------------------------
     */
    public ListenerStats getListenerStats(int userId) {
        List<PlayEvent> userEvents = new ArrayList<>();
        for (PlayEvent e : playEvents) {
            if (e.userId == userId) {
                userEvents.add(e);
            }
        }

        List<PlayEvent> completedEvents = new ArrayList<>();
        for (PlayEvent e : userEvents) {
            if (isCompleted(e)) {
                completedEvents.add(e);
            }
        }

        int totalPlays = userEvents.size();

        Set<Integer> uniqueSet = new HashSet<>();
        for (PlayEvent e : userEvents) {
            uniqueSet.add(e.songId);
        }
        int uniqueSongs = uniqueSet.size();

        double completionRate;
        if (totalPlays == 0) {
            completionRate = 0.0;
        } else {
            completionRate = (double) completedEvents.size() / totalPlays;
        }

        return new ListenerStats(totalPlays, uniqueSongs, completionRate);
    }

    /*
     * ------------------------------------------------------------------------
     * PART 2 — findDuplicateGroups (MODEL ANSWER)
     * ------------------------------------------------------------------------
     * Approach:
     *   1. Group songs by a composite key of (lowercased title | lowercased
     *      artist | durationSeconds). This satisfies case-insensitive matching.
     *   2. For each group with more than one song, sort by songId ascending.
     *   3. The kept song is the smallest songId (index 0).
     *   4. mergedIds is every OTHER songId in the group (indices 1..n-1),
     *      which is already sorted ascending because we sorted the group.
     *   5. Sort the final results list by kept songId ascending.
     *
     * Complexity: O(n log n) where n = number of songs.
     * ------------------------------------------------------------------------
     */
    public List<DedupResult> findDuplicateGroups() {
        Map<String, List<Song>> groups = new HashMap<>();

        for (Song s : songs.values()) {
            String key = s.title.toLowerCase() + "|"
                + s.artist.toLowerCase() + "|"
                + s.durationSeconds;
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
        }

        List<DedupResult> results = new ArrayList<>();

        for (List<Song> group : groups.values()) {
            if (group.size() <= 1) continue;

            group.sort(Comparator.comparingInt(s -> s.songId));

            int keptSongId = group.get(0).songId;
            List<Integer> mergedIds = new ArrayList<>();

            // Start at index 1 — do NOT include the kept song itself.
            for (int i = 1; i < group.size(); i++) {
                mergedIds.add(group.get(i).songId);
            }

            results.add(new DedupResult(keptSongId, mergedIds));
        }

        results.sort(Comparator.comparingInt(r -> r.songId));
        return results;
    }
}

/*
================================================================================
 PROVIDED TESTS
================================================================================
*/
public class Solution {
    public static void main(String[] args) {
        testGetListenerStats();
        testDedup();
        System.out.println("All tests pass!");
    }

    public static void testGetListenerStats() {
        System.out.println("Running testGetListenerStats");
        MusicLibrary lib = new MusicLibrary();

        // Catalog: 3 songs.
        lib.addSong(new Song(101, "Song A", "Artist 1", 180));
        lib.addSong(new Song(102, "Song B", "Artist 2", 200));
        lib.addSong(new Song(103, "Song C", "Artist 1", 240));

        // User 1: 4 plays total
        //   - song 101 completed (180 of 180)
        //   - song 102 completed (220 of 200)
        //   - song 101 skipped   (50 of 180)
        //   - song 103 skipped   (100 of 240)
        // Expected: totalPlays = 4, uniqueSongs = 3, completionRate = 0.5
        lib.addPlayEvent(new PlayEvent(1, 1, 101, 180, 1000));
        lib.addPlayEvent(new PlayEvent(2, 1, 102, 220, 1100));
        lib.addPlayEvent(new PlayEvent(3, 1, 101,  50, 1200));
        lib.addPlayEvent(new PlayEvent(4, 1, 103, 100, 1300));

        // User 2: 2 plays total
        //   - song 102 completed (200 of 200)
        //   - song 103 completed (250 of 240)
        // Expected: totalPlays = 2, uniqueSongs = 2, completionRate = 1.0
        lib.addPlayEvent(new PlayEvent(5, 2, 102, 200, 2000));
        lib.addPlayEvent(new PlayEvent(6, 2, 103, 250, 2100));

        ListenerStats statsUser1 = lib.getListenerStats(1);
        assert statsUser1.totalPlays == 4 :
            "totalPlays should be 4, was " + statsUser1.totalPlays;
        assert statsUser1.uniqueSongs == 3 :
            "uniqueSongs should be 3, was " + statsUser1.uniqueSongs;
        assert Math.abs(statsUser1.completionRate - 0.5) < 1e-4 :
            "completionRate should be 0.5, was " + statsUser1.completionRate;

        ListenerStats statsUser2 = lib.getListenerStats(2);
        assert statsUser2.totalPlays == 2 :
            "totalPlays should be 2, was " + statsUser2.totalPlays;
        assert statsUser2.uniqueSongs == 2 :
            "uniqueSongs should be 2, was " + statsUser2.uniqueSongs;
        assert Math.abs(statsUser2.completionRate - 1.0) < 1e-4 :
            "completionRate should be 1.0, was " + statsUser2.completionRate;

        ListenerStats statsUser3 = lib.getListenerStats(3);
        assert statsUser3.totalPlays == 0 :
            "totalPlays should be 0, was " + statsUser3.totalPlays;
        assert statsUser3.uniqueSongs == 0 :
            "uniqueSongs should be 0, was " + statsUser3.uniqueSongs;
        assert Math.abs(statsUser3.completionRate - 0.0) < 1e-4 :
            "completionRate should be 0.0, was " + statsUser3.completionRate;
    }

    public static void testDedup() {
        System.out.println("Running testDedup");
        MusicLibrary lib = new MusicLibrary();

        // Group A: songs 1, 2, 3 share ("song a", "artist 1", 180).
        lib.addSong(new Song(1, "Song A", "Artist 1", 180, null, null, null, "rock"));
        lib.addSong(new Song(2, "song a", "ARTIST 1", 180, "Studio version", "First Album", null, "rock"));
        lib.addSong(new Song(3, "SONG A", "artist 1", 180, "Live", "Live Album", null, null));

        // Group B: songs 10, 11 share ("song b", "artist 2", 200).
        lib.addSong(new Song(10, "Song B", "Artist 2", 200, null, "B Album", null, null));
        lib.addSong(new Song(11, "SONG B", "Artist 2", 200, "some description", null, null, "pop"));

        // Group C: songs 20, 21 share ("song c", "artist 3", 240). Smallest songId wins.
        lib.addSong(new Song(20, "Song C", "Artist 3", 240));
        lib.addSong(new Song(21, "song c", "Artist 3", 240));

        // Unique song — not a duplicate.
        lib.addSong(new Song(99, "Only Song", "Solo Artist", 300));

        // Identify songs to merge.
        List<DedupResult> results = lib.findDuplicateGroups();

        assert results.size() == 3 :
            "results size should be 3, was " + results.size();

        assert results.get(0).songId == 1 :
            "results[0].songId should be 1, was " + results.get(0).songId;
        assert results.get(0).mergedIds.equals(Arrays.asList(2, 3)) :
            "results[0].mergedIds should be [2, 3], was " + results.get(0).mergedIds;

        assert results.get(1).songId == 10 :
            "results[1].songId should be 10, was " + results.get(1).songId;
        assert results.get(1).mergedIds.equals(Arrays.asList(11)) :
            "results[1].mergedIds should be [11], was " + results.get(1).mergedIds;

        assert results.get(2).songId == 20 :
            "results[2].songId should be 20, was " + results.get(2).songId;
        assert results.get(2).mergedIds.equals(Arrays.asList(21)) :
            "results[2].mergedIds should be [21], was " + results.get(2).mergedIds;
    }
}

/*
================================================================================
 KEY TAKEAWAYS (for your Karat prep repo)
================================================================================
 1. Composite string key trick — "lowercased title | lowercased artist | duration"
    is the cleanest way to group by multiple case-insensitive fields.

 2. Sort-then-slice — sorting each group by songId gives you both the kept ID
    (index 0) AND correctly ordered mergedIds (indices 1..n-1) for free.

 3. Off-by-one guard — the spec explicitly says mergedIds does NOT include
    the kept songId. Start the inner loop at i = 1, not i = 0.

 4. Field vs. method — Song uses public fields, so lambdas are `s -> s.songId`
    (no parens). If it had getters, it would be `s -> s.getSongId()`.

 5. Common typos to watch on a bare editor (no autocomplete):
      - Map.values()          not Map.value()
      - Comparator.comparingInt  not compringInt
      - Class name DedupResult   not DedupResults
      - Field name mergedIds     not mergeIds
      - Don't reuse outer variable name for inner loop variable

 6. Complexity: O(n log n) overall — n log n for the final sort dominates
    the grouping pass (O(n)) and per-group sorts (sum to <= n log n).
================================================================================
*/

