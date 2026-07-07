import java.util.*;

/*
 * ============================================================
 *  PATTERN 03 - SLIDING WINDOW
 * ============================================================
 * WHEN TO USE
 *   "Longest / shortest / max / min contiguous subarray or
 *   substring satisfying a constraint." Grow with the right
 *   pointer; shrink from the left when the window is invalid.
 *   O(n): each element enters and leaves the window once.
 *
 * GENERIC TEMPLATE (variable window, pseudocode)
 *   l = 0; state = empty
 *   for r in range(n):
 *       add arr[r] to state
 *       while window invalid: remove arr[l]; l++
 *       update answer with (r - l + 1)
 * ============================================================
 */
public class Pattern03SlidingWindow {

    /*
     * Problem  : Best Time to Buy and Sell Stock   LeetCode: best-time-to-buy-and-sell-stock
     * Pattern  : Sliding Window (buy=left, sell=right)   TC: O(n)   SC: O(1)
     */
    static int maxProfit(int[] prices) {
        int minBuy = Integer.MAX_VALUE, best = 0;
        for (int price : prices) {
            minBuy = Math.min(minBuy, price);          // cheapest day so far (left edge)
            best = Math.max(best, price - minBuy);     // profit if we sell today
        }
        return best;
    }

    /*
     * Problem  : Longest Substring Without Repeating Characters
     * LeetCode : longest-substring-without-repeating-characters
     * Pattern  : Sliding Window + set   TC: O(n)   SC: O(min(n, alphabet))
     */
    static int lengthOfLongestSubstring(String s) {
        Set<Character> window = new HashSet<>();       // chars currently in window
        int l = 0, best = 0;
        for (int r = 0; r < s.length(); r++) {
            char ch = s.charAt(r);
            while (window.contains(ch)) {              // duplicate -> shrink from left
                window.remove(s.charAt(l));
                l++;
            }
            window.add(ch);
            best = Math.max(best, r - l + 1);          // current window length
        }
        return best;
    }

    /*
     * Problem  : Longest Repeating Character Replacement
     * LeetCode : longest-repeating-character-replacement
     * Pattern  : Sliding Window (track most frequent char in window)  TC: O(n)  SC: O(1)
     * PSEUDOCODE
     *   for r: count[ch]++; maxFreq=max(maxFreq,count[ch])
     *          if windowLen - maxFreq > k: count[s[l]]--; l++
     *          best = max(best, windowLen)
     */
    static int characterReplacement(String s, int k) {
        int[] count = new int[26];                     // char -> freq inside window
        int l = 0, maxFreq = 0, best = 0;
        for (int r = 0; r < s.length(); r++) {
            count[s.charAt(r) - 'A']++;
            maxFreq = Math.max(maxFreq, count[s.charAt(r) - 'A']);
            // chars needing replacement = windowLen - maxFreq; must stay <= k
            if ((r - l + 1) - maxFreq > k) {
                count[s.charAt(l) - 'A']--;            // window invalid -> drop left char
                l++;
            }
            best = Math.max(best, r - l + 1);
        }
        return best;
    }

    /*
     * Problem  : Minimum Window Substring   LeetCode: minimum-window-substring
     * Pattern  : Sliding Window (grow to satisfy, shrink to minimize)  TC: O(n+m)  SC: O(m)
     */
    static String minWindow(String s, String t) {
        if (s.isEmpty() || t.isEmpty()) return "";
        Map<Character, Integer> need = new HashMap<>();          // char -> count still required
        for (char c : t.toCharArray()) need.merge(c, 1, Integer::sum);
        int missing = t.length();                                // total chars still to satisfy
        int l = 0, bestLen = Integer.MAX_VALUE, bestL = 0;
        for (int r = 0; r < s.length(); r++) {
            char ch = s.charAt(r);
            if (need.getOrDefault(ch, 0) > 0) missing--;         // this char helped
            need.merge(ch, -1, Integer::sum);                    // may go negative (surplus)
            while (missing == 0) {                               // valid window -> shrink
                if (r - l + 1 < bestLen) { bestLen = r - l + 1; bestL = l; }
                char left = s.charAt(l);
                need.merge(left, 1, Integer::sum);               // return left char to pool
                if (need.get(left) > 0) missing++;               // now genuinely missing again
                l++;
            }
        }
        return bestLen == Integer.MAX_VALUE ? "" : s.substring(bestL, bestL + bestLen);
    }

    private static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); }

    public static void main(String[] args) {
        check(maxProfit(new int[]{7, 1, 5, 3, 6, 4}) == 5, "maxProfit1");
        check(maxProfit(new int[]{7, 6, 4, 3, 1}) == 0, "maxProfit2");

        check(lengthOfLongestSubstring("abcabcbb") == 3, "lls1");
        check(lengthOfLongestSubstring("bbbbb") == 1, "lls2");
        check(lengthOfLongestSubstring("pwwkew") == 3, "lls3");

        check(characterReplacement("ABAB", 2) == 4, "cr1");
        check(characterReplacement("AABABBA", 1) == 4, "cr2");

        check(minWindow("ADOBECODEBANC", "ABC").equals("BANC"), "mw1");
        check(minWindow("a", "a").equals("a"), "mw2");
        check(minWindow("a", "aa").equals(""), "mw3");

        System.out.println("03 Sliding Window: all tests passed");
    }
}
