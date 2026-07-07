"""
============================================================
 PATTERN 11 — TREES: DFS (recursion)
============================================================
WHEN TO USE
  Path problems, subtree computations, validation. DFS returns
  information UP from children so a parent can combine it. Master
  the "return value" trick: each call returns exactly what the
  parent needs (a depth, a sum, a validity flag).

GENERIC TEMPLATE (pseudocode)
  def dfs(node):
      if node is None: return base_case
      left  = dfs(node.left)
      right = dfs(node.right)
      combine left/right with node
      return value_the_parent_needs
============================================================
"""
from collections import deque
from typing import Optional


class TreeNode:
    def __init__(self, val=0, left=None, right=None):
        self.val = val
        self.left = left
        self.right = right


def build_tree(values):
    if not values:
        return None
    root = TreeNode(values[0])
    q = deque([root]); i = 1
    while q and i < len(values):
        node = q.popleft()
        if i < len(values) and values[i] is not None:
            node.left = TreeNode(values[i]); q.append(node.left)
        i += 1
        if i < len(values) and values[i] is not None:
            node.right = TreeNode(values[i]); q.append(node.right)
        i += 1
    return root


def max_depth(root: Optional[TreeNode]) -> int:
    """
    Problem  : Maximum Depth of Binary Tree
    LeetCode : maximum-depth-of-binary-tree     TC: O(n)  SC: O(h)
    """
    if not root:
        return 0
    return 1 + max(max_depth(root.left), max_depth(root.right))  # depth = 1 + deeper child


def invert_tree(root: Optional[TreeNode]) -> Optional[TreeNode]:
    """
    Problem  : Invert Binary Tree
    LeetCode : invert-binary-tree     TC: O(n)  SC: O(h)
    """
    if not root:
        return None
    root.left, root.right = invert_tree(root.right), invert_tree(root.left)  # swap subtrees
    return root


def diameter_of_binary_tree(root: Optional[TreeNode]) -> int:
    """
    Problem  : Diameter of Binary Tree (longest path, in edges)
    LeetCode : diameter-of-binary-tree     TC: O(n)  SC: O(h)
    PSEUDOCODE
      dfs returns HEIGHT; side-effect updates best = max(best, left_h + right_h)
    """
    best = 0

    def height(node):
        nonlocal best
        if not node:
            return 0
        lh = height(node.left)
        rh = height(node.right)
        best = max(best, lh + rh)         # path through this node = left height + right height
        return 1 + max(lh, rh)            # height reported to parent
    height(root)
    return best


def is_valid_bst(root: Optional[TreeNode]) -> bool:
    """
    Problem  : Validate Binary Search Tree
    LeetCode : validate-binary-search-tree     TC: O(n)  SC: O(h)
    PSEUDOCODE
      carry an allowed (low, high) range down; each node must fit strictly inside
    """
    def valid(node, low, high):
        if not node:
            return True
        if not (low < node.val < high):   # must be strictly within inherited bounds
            return False
        # left subtree capped above by node.val; right subtree floored below by node.val
        return valid(node.left, low, node.val) and valid(node.right, node.val, high)
    return valid(root, float("-inf"), float("inf"))


def lowest_common_ancestor(root, p, q):
    """
    Problem  : Lowest Common Ancestor of a Binary Tree
    LeetCode : lowest-common-ancestor-of-a-binary-tree     TC: O(n)  SC: O(h)
    PSEUDOCODE
      if node is None/p/q: return node
      search both sides; if both non-null -> node is the LCA; else bubble up the non-null one
    """
    if not root or root is p or root is q:
        return root
    left = lowest_common_ancestor(root.left, p, q)
    right = lowest_common_ancestor(root.right, p, q)
    if left and right:                    # p and q found in different subtrees -> split point
        return root
    return left or right                  # otherwise pass up whichever side found something


def max_path_sum(root: Optional[TreeNode]) -> int:
    """
    Problem  : Binary Tree Maximum Path Sum
    LeetCode : binary-tree-maximum-path-sum     TC: O(n)  SC: O(h)
    PSEUDOCODE
      dfs returns best DOWNWARD gain (>=0); best updates with left_gain + node + right_gain
    """
    best = float("-inf")

    def gain(node):
        nonlocal best
        if not node:
            return 0
        left = max(gain(node.left), 0)    # ignore negative contributions
        right = max(gain(node.right), 0)
        best = max(best, node.val + left + right)  # path peaking at this node
        return node.val + max(left, right)         # gain if parent extends through one child
    gain(root)
    return best


if __name__ == "__main__":
    t = build_tree([3, 9, 20, None, None, 15, 7])
    assert max_depth(t) == 3

    inv = invert_tree(build_tree([4, 2, 7, 1, 3, 6, 9]))
    from collections import deque as dq
    def level(root):
        out, q = [], dq([root]) if root else dq()
        while q:
            n = q.popleft()
            out.append(n.val if n else None)
            if n: q.append(n.left); q.append(n.right)
        return out
    assert level(inv)[:3] == [4, 7, 2]

    assert diameter_of_binary_tree(build_tree([1, 2, 3, 4, 5])) == 3
    assert diameter_of_binary_tree(build_tree([1, 2])) == 1

    assert is_valid_bst(build_tree([2, 1, 3])) is True
    assert is_valid_bst(build_tree([5, 1, 4, None, None, 3, 6])) is False

    root = build_tree([3, 5, 1, 6, 2, 0, 8])
    p, q = root.left, root.right          # nodes 5 and 1
    assert lowest_common_ancestor(root, p, q).val == 3
    assert lowest_common_ancestor(root, root.left, root.left.right.right).val == 5

    assert max_path_sum(build_tree([1, 2, 3])) == 6
    assert max_path_sum(build_tree([-10, 9, 20, None, None, 15, 7])) == 42
    print("11 Trees DFS: all tests passed")
