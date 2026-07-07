import java.util.*;

/*
 * ============================================================
 *  PATTERN 17 - DYNAMIC PROGRAMMING
 * ============================================================
 * WHEN TO USE
 *   Overlapping subproblems + optimal substructure: the answer is
 *   built from answers to smaller versions of the SAME problem, and
 *   those get reused. Top-down (memoization) or bottom-up (table).
 *
 * HOW TO ATTACK
 *   1. Define STATE   2. Write TRANSITION
 *   3. Set BASE CASES 4. Choose iteration ORDER
 * ============================================================
 */
public class Pattern17DynamicProgramming {

    /* Climbing Stairs  -  climbing-stairs   dp[i]=dp[i-1]+dp[i-2]   TC O(n) SC O(1) */
    static int climbStairs(int n) {
        int a = 1, b = 1;                      // ways to reach step 0 and step 1
        for (int i = 0; i < n; i++) { int t = a + b; a = b; b = t; }
        return a;
    }

    /* House Robber  -  house-robber   TC O(n) SC O(1) */
    static int rob(int[] nums) {
        int prev = 0, curr = 0;                // best up to i-2 and i-1
        for (int x : nums) {
            int t = Math.max(curr, prev + x);  // rob x (prev+x) or skip (curr)
            prev = curr; curr = t;
        }
        return curr;
    }

    /* Coin Change  -  coin-change   dp[a]=min coins for amount a   TC O(amount*#coins) SC O(amount) */
    static int coinChange(int[] coins, int amount) {
        int INF = amount + 1;
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, INF);
        dp[0] = 0;
        for (int a = 1; a <= amount; a++)
            for (int c : coins)
                if (c <= a) dp[a] = Math.min(dp[a], dp[a - c] + 1);  // one coin c + remainder
        return dp[amount] == INF ? -1 : dp[amount];
    }

    /* Longest Increasing Subsequence  -  longest-increasing-subsequence   TC O(n log n) SC O(n)
       tails[k] = smallest tail of an increasing subsequence of length k+1. */
    static int lengthOfLIS(int[] nums) {
        List<Integer> tails = new ArrayList<>();
        for (int x : nums) {
            int i = lowerBound(tails, x);      // first tail >= x
            if (i == tails.size()) tails.add(x);   // x extends the longest run
            else tails.set(i, x);                  // shrink a length-(i+1) tail
        }
        return tails.size();
    }
    private static int lowerBound(List<Integer> a, int target) {
        int lo = 0, hi = a.size();
        while (lo < hi) {
            int mid = (lo + hi) / 2;
            if (a.get(mid) < target) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    /* Longest Common Subsequence  -  longest-common-subsequence   dp[i][j]   TC O(m*n) SC O(m*n) */
    static int longestCommonSubsequence(String a, String b) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 1; i <= m; i++)
            for (int j = 1; j <= n; j++)
                if (a.charAt(i - 1) == b.charAt(j - 1)) dp[i][j] = dp[i - 1][j - 1] + 1;  // match
                else dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);                      // drop one
        return dp[m][n];
    }

    /* Partition Equal Subset Sum (0/1 knapsack)  -  partition-equal-subset-sum   TC O(n*sum) SC O(sum) */
    static boolean canPartition(int[] nums) {
        int total = 0;
        for (int x : nums) total += x;
        if (total % 2 != 0) return false;      // odd total can't split evenly
        int target = total / 2;
        boolean[] dp = new boolean[target + 1];
        dp[0] = true;                          // empty subset sums to 0
        for (int x : nums)
            for (int s = target; s >= x; s--)  // high->low so each item used once
                dp[s] = dp[s] || dp[s - x];
        return dp[target];
    }

    /* Unique Paths  -  unique-paths   dp[j]=dp[j]+dp[j-1]   TC O(m*n) SC O(n) */
    static int uniquePaths(int m, int n) {
        int[] dp = new int[n];
        Arrays.fill(dp, 1);                    // top row: one path to each cell
        for (int i = 1; i < m; i++)
            for (int j = 1; j < n; j++)
                dp[j] += dp[j - 1];            // above + left
        return dp[n - 1];
    }

    /* Edit Distance  -  edit-distance   dp[i][j]   TC O(m*n) SC O(m*n) */
    static int minDistance(String word1, String word2) {
        int m = word1.length(), n = word2.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 0; i <= m; i++) dp[i][0] = i;   // delete all i chars
        for (int j = 0; j <= n; j++) dp[0][j] = j;   // insert all j chars
        for (int i = 1; i <= m; i++)
            for (int j = 1; j <= n; j++)
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) dp[i][j] = dp[i - 1][j - 1];  // no edit
                else dp[i][j] = 1 + Math.min(dp[i - 1][j - 1],                    // replace
                                    Math.min(dp[i - 1][j], dp[i][j - 1]));        // delete / insert
        return dp[m][n];
    }

    private static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }

    public static void main(String[] args) {
        check(climbStairs(2) == 2 && climbStairs(3) == 3 && climbStairs(5) == 8, "climb");
        check(rob(new int[]{1, 2, 3, 1}) == 4 && rob(new int[]{2, 7, 9, 3, 1}) == 12, "rob");
        check(coinChange(new int[]{1, 2, 5}, 11) == 3 && coinChange(new int[]{2}, 3) == -1, "coin");
        check(lengthOfLIS(new int[]{10, 9, 2, 5, 3, 7, 101, 18}) == 4, "lis");
        check(longestCommonSubsequence("abcde", "ace") == 3, "lcs");
        check(canPartition(new int[]{1, 5, 11, 5}) && !canPartition(new int[]{1, 2, 3, 5}), "partition");
        check(uniquePaths(3, 7) == 28 && uniquePaths(3, 2) == 3, "paths");
        check(minDistance("horse", "ros") == 3 && minDistance("intention", "execution") == 5, "edit");
        System.out.println("17 Dynamic Programming: all tests passed");
    }
}
