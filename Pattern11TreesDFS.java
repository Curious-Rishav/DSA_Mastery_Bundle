import java.util.*;

/*
 * ============================================================
 *  PATTERN 11 - TREES: DFS (recursion)
 * ============================================================
 * WHEN TO USE
 *   Path problems, subtree computations, validation. DFS returns
 *   information UP from children so a parent can combine it.
 *   Master the "return value" trick: each call returns exactly
 *   what the parent needs (a depth, a sum, a validity flag).
 *
 * GENERIC TEMPLATE (pseudocode)
 *   dfs(node):
 *       if node == null: return base
 *       left = dfs(node.left); right = dfs(node.right)
 *       combine with node; return value_parent_needs
 * ============================================================
 */
public class Pattern11TreesDFS {

    static class TreeNode {
        int val; TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    static TreeNode buildTree(Integer[] values) {
        if (values.length == 0 || values[0] == null) return null;
        TreeNode root = new TreeNode(values[0]);
        Queue<TreeNode> q = new LinkedList<>(); q.add(root);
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

    /* Maximum Depth of Binary Tree  -  maximum-depth-of-binary-tree   TC O(n) SC O(h) */
    static int maxDepth(TreeNode root) {
        if (root == null) return 0;
        return 1 + Math.max(maxDepth(root.left), maxDepth(root.right));  // 1 + deeper child
    }

    /* Invert Binary Tree  -  invert-binary-tree   TC O(n) SC O(h) */
    static TreeNode invertTree(TreeNode root) {
        if (root == null) return null;
        TreeNode l = invertTree(root.right);   // swap subtrees
        TreeNode r = invertTree(root.left);
        root.left = l; root.right = r;
        return root;
    }

    /* Diameter of Binary Tree (edges)  -  diameter-of-binary-tree   TC O(n) SC O(h)
       height() reports height; side-effect tracks best = max(left_h + right_h). */
    static int best;
    static int diameterOfBinaryTree(TreeNode root) {
        best = 0;
        height(root);
        return best;
    }
    private static int height(TreeNode node) {
        if (node == null) return 0;
        int lh = height(node.left), rh = height(node.right);
        best = Math.max(best, lh + rh);        // path through this node
        return 1 + Math.max(lh, rh);           // height for the parent
    }

    /* Validate BST  -  validate-binary-search-tree   TC O(n) SC O(h)
       Carry an allowed (low, high) range down; each node must fit strictly inside. */
    static boolean isValidBST(TreeNode root) {
        return valid(root, Long.MIN_VALUE, Long.MAX_VALUE);
    }
    private static boolean valid(TreeNode node, long low, long high) {
        if (node == null) return true;
        if (!(low < node.val && node.val < high)) return false;
        return valid(node.left, low, node.val) && valid(node.right, node.val, high);
    }

    /* Lowest Common Ancestor of a Binary Tree  -  lowest-common-ancestor-of-a-binary-tree
       TC O(n) SC O(h). If both sides find a target, this node is the split point. */
    static TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
        if (root == null || root == p || root == q) return root;
        TreeNode left = lowestCommonAncestor(root.left, p, q);
        TreeNode right = lowestCommonAncestor(root.right, p, q);
        if (left != null && right != null) return root;  // p and q in different subtrees
        return (left != null) ? left : right;            // bubble up the non-null side
    }

    /* Binary Tree Maximum Path Sum  -  binary-tree-maximum-path-sum   TC O(n) SC O(h)
       gain() returns best downward gain (>=0); best tracks left+node+right. */
    static int bestSum;
    static int maxPathSum(TreeNode root) {
        bestSum = Integer.MIN_VALUE;
        gain(root);
        return bestSum;
    }
    private static int gain(TreeNode node) {
        if (node == null) return 0;
        int left = Math.max(gain(node.left), 0);    // ignore negative branches
        int right = Math.max(gain(node.right), 0);
        bestSum = Math.max(bestSum, node.val + left + right);  // path peaking here
        return node.val + Math.max(left, right);              // extendable gain for parent
    }

    private static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }

    public static void main(String[] args) {
        TreeNode t = buildTree(new Integer[]{3, 9, 20, null, null, 15, 7});
        check(maxDepth(t) == 3, "depth");

        TreeNode inv = invertTree(buildTree(new Integer[]{4, 2, 7, 1, 3, 6, 9}));
        check(inv.val == 4 && inv.left.val == 7 && inv.right.val == 2, "invert");

        check(diameterOfBinaryTree(buildTree(new Integer[]{1, 2, 3, 4, 5})) == 3, "diam1");
        check(diameterOfBinaryTree(buildTree(new Integer[]{1, 2})) == 1, "diam2");

        check(isValidBST(buildTree(new Integer[]{2, 1, 3})), "bst1");
        check(!isValidBST(buildTree(new Integer[]{5, 1, 4, null, null, 3, 6})), "bst2");

        TreeNode root = buildTree(new Integer[]{3, 5, 1, 6, 2, 0, 8});
        check(lowestCommonAncestor(root, root.left, root.right).val == 3, "lca1");
        check(lowestCommonAncestor(root, root.left, root.left.right.right).val == 5, "lca2");

        check(maxPathSum(buildTree(new Integer[]{1, 2, 3})) == 6, "mps1");
        check(maxPathSum(buildTree(new Integer[]{-10, 9, 20, null, null, 15, 7})) == 42, "mps2");

        System.out.println("11 Trees DFS: all tests passed");
    }
}
