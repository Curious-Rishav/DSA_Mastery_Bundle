import java.util.*;

/*
 * ============================================================
 *  PATTERN 10 - TREES: BFS (Level-Order)
 * ============================================================
 * WHEN TO USE
 *   Anything "by level": level-order output, right-side view,
 *   min depth, shortest distance in an unweighted tree.
 *   A queue processes the tree one full level at a time.
 *
 * GENERIC TEMPLATE (pseudocode)
 *   q = [root]
 *   while q:
 *       for _ in range(q.size):    // freeze current level size
 *           node = q.poll(); process(node)
 *           push node.left / node.right
 *       record level
 * ============================================================
 */
public class Pattern10TreesBFS {

    static class TreeNode {
        int val; TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // Helper: build tree from a level-order array; use Integer null for gaps
    static TreeNode buildTree(Integer[] values) {
        if (values.length == 0 || values[0] == null) return null;
        TreeNode root = new TreeNode(values[0]);
        Queue<TreeNode> q = new LinkedList<>();
        q.add(root);
        int i = 1;
        while (!q.isEmpty() && i < values.length) {
            TreeNode node = q.poll();
            if (i < values.length && values[i] != null) { node.left = new TreeNode(values[i]); q.add(node.left); }
            i++;
            if (i < values.length && values[i] != null) { node.right = new TreeNode(values[i]); q.add(node.right); }
            i++;
        }
        return root;
    }

    /*
     * Problem  : Binary Tree Level Order Traversal   LeetCode: binary-tree-level-order-traversal
     * Pattern  : BFS with per-level batching   TC: O(n)   SC: O(n)
     */
    static List<List<Integer>> levelOrder(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        if (root == null) return res;
        Queue<TreeNode> q = new LinkedList<>();
        q.add(root);
        while (!q.isEmpty()) {
            int size = q.size();                 // exactly one level
            List<Integer> level = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                TreeNode node = q.poll();
                level.add(node.val);
                if (node.left != null) q.add(node.left);
                if (node.right != null) q.add(node.right);
            }
            res.add(level);
        }
        return res;
    }

    /*
     * Problem  : Binary Tree Right Side View   LeetCode: binary-tree-right-side-view
     * Pattern  : BFS, keep the LAST node of each level   TC: O(n)   SC: O(n)
     */
    static List<Integer> rightSideView(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        if (root == null) return res;
        Queue<TreeNode> q = new LinkedList<>();
        q.add(root);
        while (!q.isEmpty()) {
            int size = q.size();
            for (int i = 0; i < size; i++) {
                TreeNode node = q.poll();
                if (i == size - 1) res.add(node.val);   // rightmost on this level
                if (node.left != null) q.add(node.left);
                if (node.right != null) q.add(node.right);
            }
        }
        return res;
    }

    /*
     * Problem  : Zigzag Level Order   LeetCode: binary-tree-zigzag-level-order-traversal
     * Pattern  : BFS + alternate row direction   TC: O(n)   SC: O(n)
     */
    static List<List<Integer>> zigzagLevelOrder(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        if (root == null) return res;
        Queue<TreeNode> q = new LinkedList<>();
        q.add(root);
        boolean leftToRight = true;
        while (!q.isEmpty()) {
            int size = q.size();
            LinkedList<Integer> level = new LinkedList<>();
            for (int i = 0; i < size; i++) {
                TreeNode node = q.poll();
                if (leftToRight) level.addLast(node.val);   // append to the correct end
                else level.addFirst(node.val);
                if (node.left != null) q.add(node.left);
                if (node.right != null) q.add(node.right);
            }
            res.add(level);
            leftToRight = !leftToRight;                       // flip each level
        }
        return res;
    }

    /*
     * Problem  : Average of Levels   LeetCode: average-of-levels-in-binary-tree
     * Pattern  : BFS, average each level   TC: O(n)   SC: O(n)
     */
    static List<Double> averageOfLevels(TreeNode root) {
        List<Double> res = new ArrayList<>();
        if (root == null) return res;
        Queue<TreeNode> q = new LinkedList<>();
        q.add(root);
        while (!q.isEmpty()) {
            int size = q.size();
            double sum = 0;
            for (int i = 0; i < size; i++) {
                TreeNode node = q.poll();
                sum += node.val;
                if (node.left != null) q.add(node.left);
                if (node.right != null) q.add(node.right);
            }
            res.add(sum / size);
        }
        return res;
    }

    private static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); }

    public static void main(String[] args) {
        TreeNode t = buildTree(new Integer[]{3, 9, 20, null, null, 15, 7});
        check(levelOrder(t).equals(List.of(List.of(3), List.of(9, 20), List.of(15, 7))), "level");
        check(rightSideView(t).equals(List.of(3, 20, 7)), "right");
        check(zigzagLevelOrder(t).equals(List.of(List.of(3), List.of(20, 9), List.of(15, 7))), "zigzag");
        check(averageOfLevels(t).equals(List.of(3.0, 14.5, 11.0)), "avg");

        check(levelOrder(null).isEmpty(), "empty");
        check(rightSideView(buildTree(new Integer[]{1, 2, 3, null, 5, null, 4})).equals(List.of(1, 3, 4)), "right2");

        System.out.println("10 Trees BFS: all tests passed");
    }
}
