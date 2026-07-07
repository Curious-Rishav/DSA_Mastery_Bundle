import java.util.*;

/*
 * ============================================================
 *  PATTERN 16 - BACKTRACKING
 * ============================================================
 * WHEN TO USE
 *   Enumerate ALL subsets / permutations / combinations, or solve
 *   constraint problems (N-Queens, word search). Build a candidate
 *   incrementally; undo the last choice when it can't succeed.
 *
 * GENERIC TEMPLATE (pseudocode)
 *   backtrack(path, choices):
 *       if goal: record(path); return
 *       for c in choices:
 *           if !valid(c): continue     // prune
 *           choose(c); backtrack(...); un-choose(c)
 * ============================================================
 */
public class Pattern16Backtracking {

    /* Subsets  -  subsets   TC O(n*2^n) SC O(n) */
    static List<List<Integer>> subsets(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        backtrackSubsets(nums, 0, new ArrayList<>(), res);
        return res;
    }
    private static void backtrackSubsets(int[] nums, int start, List<Integer> path, List<List<Integer>> res) {
        res.add(new ArrayList<>(path));        // every node is a valid subset
        for (int i = start; i < nums.length; i++) {
            path.add(nums[i]);                 // choose
            backtrackSubsets(nums, i + 1, path, res);
            path.remove(path.size() - 1);      // un-choose
        }
    }

    /* Combination Sum (reuse allowed)  -  combination-sum   TC O(2^target) SC O(target) */
    static List<List<Integer>> combinationSum(int[] candidates, int target) {
        List<List<Integer>> res = new ArrayList<>();
        backtrackCombo(candidates, 0, new ArrayList<>(), target, res);
        return res;
    }
    private static void backtrackCombo(int[] c, int start, List<Integer> path, int rem, List<List<Integer>> res) {
        if (rem == 0) { res.add(new ArrayList<>(path)); return; }  // exact target
        if (rem < 0) return;                                       // overshoot -> prune
        for (int i = start; i < c.length; i++) {
            path.add(c[i]);
            backtrackCombo(c, i, path, rem - c[i], res);           // i (not i+1): reuse allowed
            path.remove(path.size() - 1);
        }
    }

    /* Permutations  -  permutations   TC O(n*n!) SC O(n) */
    static List<List<Integer>> permute(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        backtrackPerm(nums, new ArrayList<>(), new boolean[nums.length], res);
        return res;
    }
    private static void backtrackPerm(int[] nums, List<Integer> path, boolean[] used, List<List<Integer>> res) {
        if (path.size() == nums.length) { res.add(new ArrayList<>(path)); return; }
        for (int i = 0; i < nums.length; i++) {
            if (used[i]) continue;             // each element once per permutation
            used[i] = true; path.add(nums[i]);
            backtrackPerm(nums, path, used, res);
            path.remove(path.size() - 1); used[i] = false;
        }
    }

    /* Word Search  -  word-search   TC O(m*n*4^L) SC O(L) */
    static boolean exist(char[][] board, String word) {
        int rows = board.length, cols = board[0].length;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (dfsWord(board, r, c, word, 0)) return true;
        return false;
    }
    private static boolean dfsWord(char[][] b, int r, int c, String word, int i) {
        if (i == word.length()) return true;   // matched all chars
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || b[r][c] != word.charAt(i)) return false;
        char tmp = b[r][c]; b[r][c] = '#';      // mark visited
        boolean found = dfsWord(b, r + 1, c, word, i + 1) || dfsWord(b, r - 1, c, word, i + 1)
                     || dfsWord(b, r, c + 1, word, i + 1) || dfsWord(b, r, c - 1, word, i + 1);
        b[r][c] = tmp;                          // restore on backtrack
        return found;
    }

    /* N-Queens  -  n-queens   TC O(n!) SC O(n) */
    static List<List<String>> solveNQueens(int n) {
        List<List<String>> res = new ArrayList<>();
        Set<Integer> cols = new HashSet<>(), diag = new HashSet<>(), anti = new HashSet<>();
        char[][] board = new char[n][n];
        for (char[] row : board) Arrays.fill(row, '.');
        backtrackQueens(0, n, board, cols, diag, anti, res);
        return res;
    }
    private static void backtrackQueens(int r, int n, char[][] board, Set<Integer> cols,
                                        Set<Integer> diag, Set<Integer> anti, List<List<String>> res) {
        if (r == n) {
            List<String> b = new ArrayList<>();
            for (char[] row : board) b.add(new String(row));
            res.add(b);
            return;
        }
        for (int c = 0; c < n; c++) {
            if (cols.contains(c) || diag.contains(r - c) || anti.contains(r + c)) continue;  // attacked
            cols.add(c); diag.add(r - c); anti.add(r + c); board[r][c] = 'Q';
            backtrackQueens(r + 1, n, board, cols, diag, anti, res);
            cols.remove(c); diag.remove(r - c); anti.remove(r + c); board[r][c] = '.';        // undo
        }
    }

    private static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }

    public static void main(String[] args) {
        check(subsets(new int[]{1, 2, 3}).size() == 8, "subsets");
        check(combinationSum(new int[]{2, 3, 6, 7}, 7).size() == 2, "combo");
        check(permute(new int[]{1, 2, 3}).size() == 6, "perm");

        char[][] board = {{'A','B','C','E'}, {'S','F','C','S'}, {'A','D','E','E'}};
        check(exist(board, "ABCCED"), "word1");
        check(exist(board, "SEE"), "word2");
        check(!exist(board, "ABCB"), "word3");

        check(solveNQueens(4).size() == 2, "nq1");
        check(solveNQueens(1).equals(List.of(List.of("Q"))), "nq2");

        System.out.println("16 Backtracking: all tests passed");
    }
}
