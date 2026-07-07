"""
============================================================
 PATTERN 07 — MONOTONIC STACK
============================================================
WHEN TO USE
  "Next / previous greater or smaller element", stock spans,
  histogram areas. Keep the stack sorted (increasing or
  decreasing); when the new element breaks the order, pop and
  resolve those elements — each is pushed/popped once => O(n).

GENERIC TEMPLATE (next greater, pseudocode)
  stack = []                 # holds indices, values decreasing
  for i, x:
      while stack and x > arr[stack.top]:
          j = stack.pop(); answer[j] = x   # x is j's next greater
      stack.push(i)
============================================================
"""
from typing import List


def daily_temperatures(temperatures: List[int]) -> List[int]:
    """
    Problem  : Daily Temperatures (days until a warmer day)
    LeetCode : https://leetcode.com/problems/daily-temperatures/
    Pattern  : Monotonic decreasing stack of indices
    TC       : O(n)      SC: O(n)

    PSEUDOCODE
      res = [0]*n; stack = []            # indices with unresolved warmer-day
      for i, t:
          while stack and t > temp[stack.top]:
              j = stack.pop(); res[j] = i - j
          stack.push(i)
    """
    n = len(temperatures)
    res = [0] * n                            # default 0 = no warmer day ahead
    stack: List[int] = []                    # indices waiting for a warmer temperature
    for i, t in enumerate(temperatures):
        # today is warmer than the days sitting on the stack -> resolve them
        while stack and t > temperatures[stack[-1]]:
            j = stack.pop()
            res[j] = i - j                   # distance to the warmer day
        stack.append(i)
    return res


def next_greater_element(nums1: List[int], nums2: List[int]) -> List[int]:
    """
    Problem  : Next Greater Element I
    LeetCode : https://leetcode.com/problems/next-greater-element-i/
    Pattern  : Monotonic stack + hash map (nums1 is a subset of nums2)
    TC       : O(n1 + n2)   SC: O(n2)

    PSEUDOCODE
      nxt = {}                            # value -> its next greater in nums2
      stack = []
      for x in nums2:
          while stack and x > stack.top: nxt[stack.pop()] = x
          stack.push(x)
      answer = [ nxt.get(v, -1) for v in nums1 ]
    """
    nxt = {}                                 # maps each value to its next-greater value
    stack: List[int] = []
    for x in nums2:
        while stack and x > stack[-1]:       # x is the next greater for popped values
            nxt[stack.pop()] = x
        stack.append(x)
    # values still on the stack have no greater element -> default -1
    return [nxt.get(v, -1) for v in nums1]


def largest_rectangle_area(heights: List[int]) -> int:
    """
    Problem  : Largest Rectangle in Histogram
    LeetCode : https://leetcode.com/problems/largest-rectangle-in-histogram/
    Pattern  : Monotonic increasing stack of (index, height)
    TC       : O(n)      SC: O(n)

    PSEUDOCODE
      stack = []  # (start_index, height), heights increasing
      best = 0
      for i, h:
          start = i
          while stack and stack.top.height > h:
              idx, ph = stack.pop()
              best = max(best, ph * (i - idx))   # this bar can't extend past i
              start = idx                          # h can extend back to idx
          stack.push((start, h))
      # flush remaining bars extending to the end
      for idx, h in stack: best = max(best, h * (n - idx))
    """
    stack: List[tuple] = []                  # (start_index, height)
    best = 0
    n = len(heights)
    for i, h in enumerate(heights):
        start = i                            # how far left this height can stretch
        while stack and stack[-1][1] > h:    # taller bars can't continue past i
            idx, ph = stack.pop()
            best = max(best, ph * (i - idx)) # width = i - its start
            start = idx                      # current bar inherits the freed span
        stack.append((start, h))
    for idx, h in stack:                     # bars that reach the right edge
        best = max(best, h * (n - idx))
    return best


if __name__ == "__main__":
    assert daily_temperatures([73, 74, 75, 71, 69, 72, 76, 73]) == [1, 1, 4, 2, 1, 1, 0, 0]
    assert daily_temperatures([30, 40, 50, 60]) == [1, 1, 1, 0]
    assert daily_temperatures([30, 60, 90]) == [1, 1, 0]

    assert next_greater_element([4, 1, 2], [1, 3, 4, 2]) == [-1, 3, -1]
    assert next_greater_element([2, 4], [1, 2, 3, 4]) == [3, -1]

    assert largest_rectangle_area([2, 1, 5, 6, 2, 3]) == 10
    assert largest_rectangle_area([2, 4]) == 4
    assert largest_rectangle_area([2, 1, 2]) == 3
    print("07 Monotonic Stack: all tests passed")
