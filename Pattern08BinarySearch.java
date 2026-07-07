import java.util.*;

/*
 * ============================================================
 *  PATTERN 08 - BINARY SEARCH
 * ============================================================
 * WHEN TO USE
 *   (1) Sorted array lookup, OR
 *   (2) "Search on the answer": the answer lies in a numeric range
 *       with a monotonic feasible(x) predicate (once true, always
 *       true). Binary-search the smallest/largest feasible value.
 *
 * GENERIC TEMPLATE (classic, pseudocode)
 *   lo, hi = 0, n-1
 *   while lo <= hi:
 *       mid = lo + (hi-lo)/2
 *       if arr[mid]==target: return mid
 *       elif arr[mid] < target: lo = mid+1
 *       else: hi = mid-1
 * ============================================================
 */
public class Pattern08BinarySearch {

    /*
     * Problem  : Binary Search   LeetCode: binary-search   TC: O(log n)   SC: O(1)
     */
    static int binarySearch(int[] nums, int target) {
        int lo = 0, hi = nums.length - 1;
        while (lo <= hi) {                         // inclusive bounds
            int mid = lo + (hi - lo) / 2;          // avoids integer overflow
            if (nums[mid] == target) return mid;
            if (nums[mid] < target) lo = mid + 1;  // target is to the right
            else hi = mid - 1;                     // target is to the left
        }
        return -1;
    }

    /*
     * Problem  : Search in Rotated Sorted Array   LeetCode: search-in-rotated-sorted-array
     * Pattern  : Binary search with a sorted-half check   TC: O(log n)   SC: O(1)
     */
    static int searchRotated(int[] nums, int target) {
        int lo = 0, hi = nums.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (nums[mid] == target) return mid;
            if (nums[lo] <= nums[mid]) {           // left half [lo..mid] is sorted
                if (nums[lo] <= target && target < nums[mid]) hi = mid - 1;
                else lo = mid + 1;
            } else {                               // right half [mid..hi] is sorted
                if (nums[mid] < target && target <= nums[hi]) lo = mid + 1;
                else hi = mid - 1;
            }
        }
        return -1;
    }

    /*
     * Problem  : Koko Eating Bananas   LeetCode: koko-eating-bananas
     * Pattern  : Binary search on the ANSWER (eating speed)   TC: O(n log maxPile)   SC: O(1)
     * PSEUDOCODE
     *   feasible(k): sum(ceil(pile/k)) <= h    // monotonic in k
     *   lo,hi = 1, max(piles); find smallest feasible k
     */
    static int minEatingSpeed(int[] piles, int h) {
        int lo = 1, hi = 0;
        for (int p : piles) hi = Math.max(hi, p);   // speed at most the biggest pile
        while (lo < hi) {                           // searching smallest feasible speed
            int mid = lo + (hi - lo) / 2;
            if (hoursNeeded(piles, mid) <= h) hi = mid;  // feasible -> try slower
            else lo = mid + 1;                            // too slow -> speed up
        }
        return lo;                                  // lo == hi == minimal valid speed
    }

    private static long hoursNeeded(int[] piles, int k) {
        long hours = 0;
        for (int p : piles) hours += (p + k - 1) / k;   // ceil division without floats
        return hours;
    }

    /*
     * Problem  : Find Minimum in Rotated Sorted Array   LeetCode: find-minimum-in-rotated-sorted-array
     * Pattern  : Binary search toward the unsorted side   TC: O(log n)   SC: O(1)
     */
    static int findMin(int[] nums) {
        int lo = 0, hi = nums.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (nums[mid] > nums[hi]) lo = mid + 1;  // rotation point is to the right
            else hi = mid;                            // min is at mid or to the left
        }
        return nums[lo];
    }

    private static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); }

    public static void main(String[] args) {
        check(binarySearch(new int[]{-1, 0, 3, 5, 9, 12}, 9) == 4, "bs1");
        check(binarySearch(new int[]{-1, 0, 3, 5, 9, 12}, 2) == -1, "bs2");

        check(searchRotated(new int[]{4, 5, 6, 7, 0, 1, 2}, 0) == 4, "sr1");
        check(searchRotated(new int[]{4, 5, 6, 7, 0, 1, 2}, 3) == -1, "sr2");
        check(searchRotated(new int[]{1}, 0) == -1, "sr3");

        check(minEatingSpeed(new int[]{3, 6, 7, 11}, 8) == 4, "koko1");
        check(minEatingSpeed(new int[]{30, 11, 23, 4, 20}, 5) == 30, "koko2");
        check(minEatingSpeed(new int[]{30, 11, 23, 4, 20}, 6) == 23, "koko3");

        check(findMin(new int[]{3, 4, 5, 1, 2}) == 1, "fm1");
        check(findMin(new int[]{4, 5, 6, 7, 0, 1, 2}) == 0, "fm2");
        check(findMin(new int[]{11, 13, 15, 17}) == 11, "fm3");

        System.out.println("08 Binary Search: all tests passed");
    }
}
