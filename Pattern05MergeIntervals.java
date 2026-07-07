import java.util.*;

/*
 * ============================================================
 *  PATTERN 05 - MERGE INTERVALS
 * ============================================================
 * WHEN TO USE
 *   Anything with ranges: merging overlaps, inserting, removing
 *   the fewest to make disjoint, meeting rooms. Almost always:
 *   SORT by start (or end), then sweep once.
 *
 * GENERIC TEMPLATE (pseudocode)
 *   sort by start; out = [first]
 *   for iv: if iv.start <= out.last.end: out.last.end = max(end, iv.end)
 *           else: out.append(iv)
 * ============================================================
 */
public class Pattern05MergeIntervals {

    /*
     * Problem  : Merge Intervals   LeetCode: merge-intervals
     * Pattern  : Sort + sweep   TC: O(n log n)   SC: O(n)
     */
    static int[][] merge(int[][] intervals) {
        Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));  // by start time
        List<int[]> out = new ArrayList<>();
        for (int[] iv : intervals) {
            if (!out.isEmpty() && iv[0] <= out.get(out.size() - 1)[1]) {
                // overlaps the last merged block -> extend its end
                out.get(out.size() - 1)[1] = Math.max(out.get(out.size() - 1)[1], iv[1]);
            } else {
                out.add(new int[]{iv[0], iv[1]});                       // disjoint -> new block
            }
        }
        return out.toArray(new int[0][]);
    }

    /*
     * Problem  : Insert Interval (list sorted & disjoint)   LeetCode: insert-interval
     * Pattern  : Three-phase sweep (before / overlap / after)   TC: O(n)   SC: O(n)
     */
    static int[][] insert(int[][] intervals, int[] newIv) {
        List<int[]> res = new ArrayList<>();
        int i = 0, n = intervals.length;

        // Phase 1: everything entirely before newIv
        while (i < n && intervals[i][1] < newIv[0]) res.add(intervals[i++]);

        // Phase 2: absorb every interval overlapping newIv
        while (i < n && intervals[i][0] <= newIv[1]) {
            newIv[0] = Math.min(newIv[0], intervals[i][0]);
            newIv[1] = Math.max(newIv[1], intervals[i][1]);
            i++;
        }
        res.add(newIv);                                    // push the merged interval

        // Phase 3: everything entirely after newIv
        while (i < n) res.add(intervals[i++]);
        return res.toArray(new int[0][]);
    }

    /*
     * Problem  : Non-overlapping Intervals   LeetCode: non-overlapping-intervals
     * Pattern  : Greedy - sort by END, keep earliest finisher   TC: O(n log n)   SC: O(1)
     */
    static int eraseOverlapIntervals(int[][] intervals) {
        Arrays.sort(intervals, (a, b) -> Integer.compare(a[1], b[1]));  // earliest finish first
        long prevEnd = Long.MIN_VALUE;                     // end of last KEPT interval
        int removed = 0;
        for (int[] iv : intervals) {
            if (iv[0] >= prevEnd) prevEnd = iv[1];         // compatible -> keep it
            else removed++;                                // overlap -> drop current
        }
        return removed;
    }

    private static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); }

    public static void main(String[] args) {
        check(Arrays.deepEquals(merge(new int[][]{{1, 3}, {2, 6}, {8, 10}, {15, 18}}),
                new int[][]{{1, 6}, {8, 10}, {15, 18}}), "merge1");
        check(Arrays.deepEquals(merge(new int[][]{{1, 4}, {4, 5}}), new int[][]{{1, 5}}), "merge2");

        check(Arrays.deepEquals(insert(new int[][]{{1, 3}, {6, 9}}, new int[]{2, 5}),
                new int[][]{{1, 5}, {6, 9}}), "insert1");
        check(Arrays.deepEquals(
                insert(new int[][]{{1, 2}, {3, 5}, {6, 7}, {8, 10}, {12, 16}}, new int[]{4, 8}),
                new int[][]{{1, 2}, {3, 10}, {12, 16}}), "insert2");
        check(Arrays.deepEquals(insert(new int[][]{}, new int[]{5, 7}), new int[][]{{5, 7}}), "insert3");

        check(eraseOverlapIntervals(new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 3}}) == 1, "erase1");
        check(eraseOverlapIntervals(new int[][]{{1, 2}, {1, 2}, {1, 2}}) == 2, "erase2");
        check(eraseOverlapIntervals(new int[][]{{1, 2}, {2, 3}}) == 0, "erase3");

        System.out.println("05 Merge Intervals: all tests passed");
    }
}
