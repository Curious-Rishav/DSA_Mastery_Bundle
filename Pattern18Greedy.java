import java.util.*;

/*
 * ============================================================
 *  PATTERN 18 - GREEDY
 * ============================================================
 * WHEN TO USE
 *   When a locally optimal choice provably leads to a global
 *   optimum, so past decisions never need revisiting. O(n) or
 *   O(n log n) and simpler than DP - but only correct when the
 *   greedy-choice property holds; otherwise fall back to DP.
 * ============================================================
 */
public class Pattern18Greedy {

    /* Maximum Subarray (Kadane)  -  maximum-subarray   TC O(n) SC O(1) */
    static int maxSubArray(int[] nums) {
        int best = nums[0], cur = nums[0];
        for (int i = 1; i < nums.length; i++) {
            cur = Math.max(nums[i], cur + nums[i]);  // extend, or restart at nums[i]
            best = Math.max(best, cur);
        }
        return best;
    }

    /* Jump Game  -  jump-game   TC O(n) SC O(1) */
    static boolean canJump(int[] nums) {
        int farthest = 0;
        for (int i = 0; i < nums.length; i++) {
            if (i > farthest) return false;          // this index is unreachable
            farthest = Math.max(farthest, i + nums[i]);
        }
        return true;
    }

    /* Jump Game II  -  jump-game-ii   TC O(n) SC O(1)  (BFS-by-levels) */
    static int jump(int[] nums) {
        int jumps = 0, curEnd = 0, farthest = 0;
        for (int i = 0; i < nums.length - 1; i++) {  // no need to jump from the last index
            farthest = Math.max(farthest, i + nums[i]);
            if (i == curEnd) { jumps++; curEnd = farthest; }  // must jump now to go further
        }
        return jumps;
    }

    /* Gas Station  -  gas-station   TC O(n) SC O(1) */
    static int canCompleteCircuit(int[] gas, int[] cost) {
        int totalGas = 0, totalCost = 0;
        for (int i = 0; i < gas.length; i++) { totalGas += gas[i]; totalCost += cost[i]; }
        if (totalGas < totalCost) return -1;         // impossible overall
        int start = 0, tank = 0;
        for (int i = 0; i < gas.length; i++) {
            tank += gas[i] - cost[i];
            if (tank < 0) { start = i + 1; tank = 0; }  // restart just after the dip
        }
        return start;
    }

    /* Partition Labels  -  partition-labels   TC O(n) SC O(1) */
    static List<Integer> partitionLabels(String s) {
        int[] last = new int[26];
        for (int i = 0; i < s.length(); i++) last[s.charAt(i) - 'a'] = i;  // last index of each char
        List<Integer> res = new ArrayList<>();
        int start = 0, end = 0;
        for (int i = 0; i < s.length(); i++) {
            end = Math.max(end, last[s.charAt(i) - 'a']);  // extend part to char's final appearance
            if (i == end) { res.add(i - start + 1); start = i + 1; }
        }
        return res;
    }

    private static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }

    public static void main(String[] args) {
        check(maxSubArray(new int[]{-2, 1, -3, 4, -1, 2, 1, -5, 4}) == 6, "kadane1");
        check(maxSubArray(new int[]{5, 4, -1, 7, 8}) == 23, "kadane2");

        check(canJump(new int[]{2, 3, 1, 1, 4}), "jump1");
        check(!canJump(new int[]{3, 2, 1, 0, 4}), "jump2");

        check(jump(new int[]{2, 3, 1, 1, 4}) == 2, "jump2a");
        check(jump(new int[]{2, 3, 0, 1, 4}) == 2, "jump2b");

        check(canCompleteCircuit(new int[]{1, 2, 3, 4, 5}, new int[]{3, 4, 5, 1, 2}) == 3, "gas1");
        check(canCompleteCircuit(new int[]{2, 3, 4}, new int[]{3, 4, 3}) == -1, "gas2");

        check(partitionLabels("ababcbacadefegdehijhklij").equals(List.of(9, 7, 8)), "partition");

        System.out.println("18 Greedy: all tests passed");
    }
}
