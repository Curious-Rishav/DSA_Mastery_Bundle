"""
============================================================
 PATTERN 10 — TREES: BFS (Level-Order)
============================================================
WHEN TO USE
  Anything "by level": level-order output, right-side view,
  min depth, or shortest distance in an unweighted tree.
  A queue processes the tree one full level at a time.

GENERIC TEMPLATE (pseudocode)
  q = deque([root])
  while q:
      level = []
      for _ in range(len(q)):     # freeze the current level's size
          node = q.popleft()
          level.append(node.val)
          push node.left / node.right
      record level
============================================================
"""
from collections import deque
from typing import List, Optional


class TreeNode:
    def __init__(self, val=0, left=None, right=None):
        self.val = val
        self.left = left
        self.right = right


def build_tree(values):
    """Helper: build a tree from a level-order list with None gaps."""
    if not values:
        return None
    root = TreeNode(values[0])
    q = deque([root])
    i = 1
    while q and i < len(values):
        node = q.popleft()
        if i < len(values) and values[i] is not None:
            node.left = TreeNode(values[i]); q.append(node.left)
        i += 1
        if i < len(values) and values[i] is not None:
            node.right = TreeNode(values[i]); q.append(node.right)
        i += 1
    return root


def level_order(root: Optional[TreeNode]) -> List[List[int]]:
    """
    Problem  : Binary Tree Level Order Traversal
    LeetCode : https://leetcode.com/problems/binary-tree-level-order-traversal/
    Pattern  : BFS with per-level batching
    TC       : O(n)      SC: O(n)
    """
    if not root:
        return []
    res, q = [], deque([root])
    while q:
        level = []
        for _ in range(len(q)):            # process exactly one level
            node = q.popleft()
            level.append(node.val)
            if node.left:
                q.append(node.left)
            if node.right:
                q.append(node.right)
        res.append(level)
    return res


def right_side_view(root: Optional[TreeNode]) -> List[int]:
    """
    Problem  : Binary Tree Right Side View
    LeetCode : https://leetcode.com/problems/binary-tree-right-side-view/
    Pattern  : BFS, keep the LAST node of each level
    TC       : O(n)      SC: O(n)
    """
    if not root:
        return []
    res, q = [], deque([root])
    while q:
        size = len(q)
        for i in range(size):
            node = q.popleft()
            if i == size - 1:              # rightmost node on this level
                res.append(node.val)
            if node.left:
                q.append(node.left)
            if node.right:
                q.append(node.right)
    return res


def zigzag_level_order(root: Optional[TreeNode]) -> List[List[int]]:
    """
    Problem  : Binary Tree Zigzag Level Order Traversal
    LeetCode : https://leetcode.com/problems/binary-tree-zigzag-level-order-traversal/
    Pattern  : BFS + alternate row direction
    TC       : O(n)      SC: O(n)
    """
    if not root:
        return []
    res, q, left_to_right = [], deque([root]), True
    while q:
        level = deque()
        for _ in range(len(q)):
            node = q.popleft()
            # append to correct end so we never reverse a list explicitly
            if left_to_right:
                level.append(node.val)
            else:
                level.appendleft(node.val)
            if node.left:
                q.append(node.left)
            if node.right:
                q.append(node.right)
        res.append(list(level))
        left_to_right = not left_to_right  # flip direction each level
    return res


def average_of_levels(root: Optional[TreeNode]) -> List[float]:
    """
    Problem  : Average of Levels in Binary Tree
    LeetCode : https://leetcode.com/problems/average-of-levels-in-binary-tree/
    Pattern  : BFS, average each level
    TC       : O(n)      SC: O(n)
    """
    res, q = [], deque([root]) if root else deque()
    while q:
        size = len(q)
        total = 0
        for _ in range(size):
            node = q.popleft()
            total += node.val
            if node.left:
                q.append(node.left)
            if node.right:
                q.append(node.right)
        res.append(total / size)           # mean of this level
    return res


if __name__ == "__main__":
    t = build_tree([3, 9, 20, None, None, 15, 7])
    assert level_order(t) == [[3], [9, 20], [15, 7]]
    assert right_side_view(t) == [3, 20, 7]
    assert zigzag_level_order(t) == [[3], [20, 9], [15, 7]]
    assert average_of_levels(t) == [3.0, 14.5, 11.0]

    assert level_order(None) == []
    assert right_side_view(build_tree([1, 2, 3, None, 5, None, 4])) == [1, 3, 4]
    print("10 Trees BFS: all tests passed")
