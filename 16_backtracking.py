"""
============================================================
 PATTERN 16 — BACKTRACKING
============================================================
WHEN TO USE
  Enumerate ALL subsets / permutations / combinations, or solve
  constraint problems (N-Queens, word search). Build a candidate
  incrementally; when it can't lead to a solution, undo the last
  choice and try the next. Prune early to cut the search tree.

GENERIC TEMPLATE (pseudocode)
  def backtrack(path, choices):
      if goal reached: record(path); return
      for c in choices:
          if not valid(c): continue        # prune
          choose(c)
          backtrack(path + [c], remaining_choices)
          un-choose(c)                      # backtrack
============================================================
"""
from typing import List


def subsets(nums: List[int]) -> List[List[int]]:
    """
    Problem  : Subsets   LeetCode: subsets     TC: O(n * 2^n)  SC: O(n)
    """
    res = []

    def backtrack(start, path):
        res.append(path[:])                   # every node is a valid subset
        for i in range(start, len(nums)):
            path.append(nums[i])              # choose
            backtrack(i + 1, path)            # explore with remaining elements
            path.pop()                        # un-choose
    backtrack(0, [])
    return res


def combination_sum(candidates: List[int], target: int) -> List[List[int]]:
    """
    Problem  : Combination Sum (unlimited reuse)   LeetCode: combination-sum
    TC       : O(2^target) worst-case   SC: O(target)
    """
    res = []

    def backtrack(start, path, remaining):
        if remaining == 0:
            res.append(path[:])               # exact target hit
            return
        if remaining < 0:
            return                            # overshoot -> prune
        for i in range(start, len(candidates)):
            path.append(candidates[i])
            backtrack(i, path, remaining - candidates[i])  # i (not i+1): reuse allowed
            path.pop()
    backtrack(0, [], target)
    return res


def permutations(nums: List[int]) -> List[List[int]]:
    """
    Problem  : Permutations   LeetCode: permutations     TC: O(n * n!)  SC: O(n)
    """
    res = []

    def backtrack(path, used):
        if len(path) == len(nums):
            res.append(path[:])
            return
        for i in range(len(nums)):
            if used[i]:                       # each element used once per permutation
                continue
            used[i] = True
            path.append(nums[i])
            backtrack(path, used)
            path.pop()
            used[i] = False
    backtrack([], [False] * len(nums))
    return res


def exist(board: List[List[str]], word: str) -> bool:
    """
    Problem  : Word Search   LeetCode: word-search     TC: O(m*n*4^L)  SC: O(L)
    """
    rows, cols = len(board), len(board[0])

    def dfs(r, c, i):
        if i == len(word):
            return True                       # matched every character
        if r < 0 or c < 0 or r >= rows or c >= cols or board[r][c] != word[i]:
            return False
        tmp, board[r][c] = board[r][c], "#"   # mark visited to prevent reuse
        found = (dfs(r + 1, c, i + 1) or dfs(r - 1, c, i + 1) or
                 dfs(r, c + 1, i + 1) or dfs(r, c - 1, i + 1))
        board[r][c] = tmp                     # restore on backtrack
        return found

    for r in range(rows):
        for c in range(cols):
            if dfs(r, c, 0):
                return True
    return False


def solve_n_queens(n: int) -> List[List[str]]:
    """
    Problem  : N-Queens   LeetCode: n-queens     TC: O(n!)  SC: O(n)
    PSEUDOCODE
      place one queen per row; track attacked columns and both diagonals
      col conflict: same column; diagonals: (r-c) and (r+c) are constant along a diagonal
    """
    res = []
    cols, diag, anti = set(), set(), set()    # occupied columns / (r-c) diags / (r+c) diags
    board = [["."] * n for _ in range(n)]

    def backtrack(r):
        if r == n:
            res.append(["".join(row) for row in board])
            return
        for c in range(n):
            if c in cols or (r - c) in diag or (r + c) in anti:
                continue                      # square attacked -> prune
            cols.add(c); diag.add(r - c); anti.add(r + c)
            board[r][c] = "Q"
            backtrack(r + 1)
            board[r][c] = "."                 # undo
            cols.remove(c); diag.remove(r - c); anti.remove(r + c)
    backtrack(0)
    return res


if __name__ == "__main__":
    s = subsets([1, 2, 3])
    assert len(s) == 8 and [] in s and [1, 2, 3] in s

    cs = combination_sum([2, 3, 6, 7], 7)
    assert sorted(sorted(c) for c in cs) == sorted(sorted(c) for c in [[2, 2, 3], [7]])

    p = permutations([1, 2, 3])
    assert len(p) == 6 and [1, 2, 3] in p and [3, 2, 1] in p

    board = [["A", "B", "C", "E"], ["S", "F", "C", "S"], ["A", "D", "E", "E"]]
    assert exist(board, "ABCCED") is True
    assert exist(board, "SEE") is True
    assert exist(board, "ABCB") is False

    assert len(solve_n_queens(4)) == 2
    assert solve_n_queens(1) == [["Q"]]
    print("16 Backtracking: all tests passed")
