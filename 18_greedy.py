"""
============================================================
 PATTERN 18 — GREEDY
============================================================
WHEN TO USE
  When a locally optimal choice provably leads to a global
  optimum, so you never need to reconsider past decisions. Greedy
  is O(n) or O(n log n) and much simpler than DP — but only
  correct when the "greedy choice property" holds. If a
  counterexample exists, fall back to DP.

HOW TO TRUST IT
  Argue an "exchange": any optimal solution can be transformed
  into the greedy one without getting worse.
============================================================
"""
from typing import List


def max_subarray(nums: List[int]) -> int:
    """
    Problem  : Maximum Subarray (Kadane)   LeetCode: maximum-subarray
    Greedy   : drop the running sum whenever it goes negative — it can only hurt
    TC       : O(n)  SC: O(1)
    """
    best = cur = nums[0]
    for x in nums[1:]:
        cur = max(x, cur + x)                 # extend previous subarray, or start fresh at x
        best = max(best, cur)
    return best


def can_jump(nums: List[int]) -> bool:
    """
    Problem  : Jump Game (can we reach the last index?)   LeetCode: jump-game
    Greedy   : track the farthest reachable index; fail if we ever fall behind it
    TC       : O(n)  SC: O(1)
    """
    farthest = 0
    for i, jump in enumerate(nums):
        if i > farthest:                      # current index unreachable
            return False
        farthest = max(farthest, i + jump)    # extend reach
    return True


def jump(nums: List[int]) -> int:
    """
    Problem  : Jump Game II (min jumps to reach the end)   LeetCode: jump-game-ii
    Greedy   : BFS-by-levels — each "jump" covers the current reachable window
    TC       : O(n)  SC: O(1)
    """
    jumps = 0
    cur_end = 0                               # boundary of the current jump's reach
    farthest = 0                              # farthest reachable within this level
    for i in range(len(nums) - 1):            # no need to jump from the last index
        farthest = max(farthest, i + nums[i])
        if i == cur_end:                      # must jump now to go further
            jumps += 1
            cur_end = farthest
    return jumps


def can_complete_circuit(gas: List[int], cost: List[int]) -> int:
    """
    Problem  : Gas Station (start index for a full loop, or -1)   LeetCode: gas-station
    Greedy   : if total gas >= total cost a solution exists; the start is just
               after wherever the running tank dips negative
    TC       : O(n)  SC: O(1)
    """
    if sum(gas) < sum(cost):
        return -1                             # impossible overall
    start, tank = 0, 0
    for i in range(len(gas)):
        tank += gas[i] - cost[i]
        if tank < 0:                          # can't reach i+1 from current start
            start = i + 1                     # try starting fresh after i
            tank = 0
    return start


def partition_labels(s: str) -> List[int]:
    """
    Problem  : Partition Labels (each letter in one part only)   LeetCode: partition-labels
    Greedy   : extend the current part to the last occurrence of any letter seen
    TC       : O(n)  SC: O(1)  (<=26 letters)
    """
    last = {c: i for i, c in enumerate(s)}    # last index of each character
    res = []
    start = end = 0
    for i, c in enumerate(s):
        end = max(end, last[c])               # part must reach c's final appearance
        if i == end:                          # every letter so far ends within [start, i]
            res.append(i - start + 1)
            start = i + 1
    return res


if __name__ == "__main__":
    assert max_subarray([-2, 1, -3, 4, -1, 2, 1, -5, 4]) == 6
    assert max_subarray([5, 4, -1, 7, 8]) == 23

    assert can_jump([2, 3, 1, 1, 4]) is True
    assert can_jump([3, 2, 1, 0, 4]) is False

    assert jump([2, 3, 1, 1, 4]) == 2
    assert jump([2, 3, 0, 1, 4]) == 2

    assert can_complete_circuit([1, 2, 3, 4, 5], [3, 4, 5, 1, 2]) == 3
    assert can_complete_circuit([2, 3, 4], [3, 4, 3]) == -1

    assert partition_labels("ababcbacadefegdehijhklij") == [9, 7, 8]
    print("18 Greedy: all tests passed")
