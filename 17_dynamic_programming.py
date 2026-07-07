"""
============================================================
 PATTERN 17 — DYNAMIC PROGRAMMING
============================================================
WHEN TO USE
  Overlapping subproblems + optimal substructure: the answer to a
  problem is built from answers to smaller versions of the SAME
  problem, and those smaller answers get reused. Two styles:
   - Top-down (memoization): recursion + a cache.
   - Bottom-up (tabulation): fill a table from base cases up.

HOW TO ATTACK A DP
  1. Define the STATE (what does dp[i] / dp[i][j] mean?)
  2. Write the TRANSITION (how does it build from smaller states?)
  3. Set BASE CASES
  4. Decide iteration ORDER so dependencies are ready
============================================================
"""
from typing import List


def climb_stairs(n: int) -> int:
    """
    Problem  : Climbing Stairs (1 or 2 steps)   LeetCode: climbing-stairs
    State    : dp[i] = ways to reach step i = dp[i-1] + dp[i-2]  (Fibonacci)
    TC       : O(n)  SC: O(1)
    """
    a, b = 1, 1                               # ways to reach step 0 and step 1
    for _ in range(n):
        a, b = b, a + b                       # slide the two-term window
    return a


def rob(nums: List[int]) -> int:
    """
    Problem  : House Robber (no two adjacent)   LeetCode: house-robber
    State    : best = max(skip current, rob current + best before previous)
    TC       : O(n)  SC: O(1)
    """
    prev, curr = 0, 0                         # best up to house i-2 and i-1
    for x in nums:
        prev, curr = curr, max(curr, prev + x)   # rob x (prev+x) or skip (curr)
    return curr


def coin_change(coins: List[int], amount: int) -> int:
    """
    Problem  : Coin Change (fewest coins to make amount, -1 if impossible)
    LeetCode : coin-change     State: dp[a] = min coins to make amount a
    TC       : O(amount * #coins)  SC: O(amount)
    """
    INF = amount + 1
    dp = [0] + [INF] * amount                 # dp[0]=0; rest optimistic-infinity
    for a in range(1, amount + 1):
        for c in coins:
            if c <= a:
                dp[a] = min(dp[a], dp[a - c] + 1)   # use one coin c, plus best for remainder
    return dp[amount] if dp[amount] != INF else -1


def length_of_lis(nums: List[int]) -> int:
    """
    Problem  : Longest Increasing Subsequence
    LeetCode : longest-increasing-subsequence     TC: O(n log n)  SC: O(n)
    PSEUDOCODE (patience sorting)
      tails[k] = smallest possible tail of an increasing subsequence of length k+1
      binary-search each num into tails; answer = len(tails)
    """
    import bisect
    tails = []
    for x in nums:
        i = bisect.bisect_left(tails, x)      # first tail >= x
        if i == len(tails):
            tails.append(x)                   # x extends the longest subsequence
        else:
            tails[i] = x                      # x makes a length-(i+1) subseq end smaller
    return len(tails)


def longest_common_subsequence(a: str, b: str) -> int:
    """
    Problem  : Longest Common Subsequence   LeetCode: longest-common-subsequence
    State    : dp[i][j] = LCS of a[:i], b[:j]
    TC       : O(m*n)  SC: O(m*n)
    """
    m, n = len(a), len(b)
    dp = [[0] * (n + 1) for _ in range(m + 1)]
    for i in range(1, m + 1):
        for j in range(1, n + 1):
            if a[i - 1] == b[j - 1]:
                dp[i][j] = dp[i - 1][j - 1] + 1       # match extends the diagonal
            else:
                dp[i][j] = max(dp[i - 1][j], dp[i][j - 1])  # drop one char from either
    return dp[m][n]


def can_partition(nums: List[int]) -> bool:
    """
    Problem  : Partition Equal Subset Sum (0/1 knapsack)
    LeetCode : partition-equal-subset-sum     TC: O(n*sum)  SC: O(sum)
    Reduce to: can we pick a subset summing to total/2?
    """
    total = sum(nums)
    if total % 2:
        return False                          # odd total can't split evenly
    target = total // 2
    dp = [False] * (target + 1)
    dp[0] = True                              # empty subset sums to 0
    for x in nums:
        for s in range(target, x - 1, -1):    # iterate high->low so each item used once
            dp[s] = dp[s] or dp[s - x]
    return dp[target]


def unique_paths(m: int, n: int) -> int:
    """
    Problem  : Unique Paths (grid, only right/down)   LeetCode: unique-paths
    State    : dp[j] = paths to current cell = dp[j] (from above) + dp[j-1] (from left)
    TC       : O(m*n)  SC: O(n)
    """
    dp = [1] * n                              # top row: exactly one path to each cell
    for _ in range(1, m):
        for j in range(1, n):
            dp[j] += dp[j - 1]                # above + left
    return dp[-1]


def min_distance(word1: str, word2: str) -> int:
    """
    Problem  : Edit Distance (insert/delete/replace)   LeetCode: edit-distance
    State    : dp[i][j] = edits to turn word1[:i] into word2[:j]
    TC       : O(m*n)  SC: O(m*n)
    """
    m, n = len(word1), len(word2)
    dp = [[0] * (n + 1) for _ in range(m + 1)]
    for i in range(m + 1):
        dp[i][0] = i                          # delete all i chars
    for j in range(n + 1):
        dp[0][j] = j                          # insert all j chars
    for i in range(1, m + 1):
        for j in range(1, n + 1):
            if word1[i - 1] == word2[j - 1]:
                dp[i][j] = dp[i - 1][j - 1]   # chars match -> no new edit
            else:
                dp[i][j] = 1 + min(dp[i - 1][j],      # delete
                                   dp[i][j - 1],      # insert
                                   dp[i - 1][j - 1])  # replace
    return dp[m][n]


if __name__ == "__main__":
    assert climb_stairs(2) == 2 and climb_stairs(3) == 3 and climb_stairs(5) == 8
    assert rob([1, 2, 3, 1]) == 4 and rob([2, 7, 9, 3, 1]) == 12
    assert coin_change([1, 2, 5], 11) == 3 and coin_change([2], 3) == -1
    assert length_of_lis([10, 9, 2, 5, 3, 7, 101, 18]) == 4
    assert longest_common_subsequence("abcde", "ace") == 3
    assert can_partition([1, 5, 11, 5]) is True and can_partition([1, 2, 3, 5]) is False
    assert unique_paths(3, 7) == 28 and unique_paths(3, 2) == 3
    assert min_distance("horse", "ros") == 3 and min_distance("intention", "execution") == 5
    print("17 Dynamic Programming: all tests passed")
