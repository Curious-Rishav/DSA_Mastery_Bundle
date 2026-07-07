"""
============================================================
 PATTERN 05 — MERGE INTERVALS
============================================================
WHEN TO USE
  Anything with ranges / intervals: merging overlaps, inserting,
  removing the fewest to make them disjoint, meeting rooms, etc.
  Almost always: SORT by start (or end), then sweep once.

GENERIC TEMPLATE (pseudocode)
  sort intervals by start
  result = [first]
  for each interval:
      if interval.start <= result.last.end:  # overlap
          result.last.end = max(end, interval.end)
      else:
          result.append(interval)
============================================================
"""
from typing import List


def merge(intervals: List[List[int]]) -> List[List[int]]:
    """
    Problem  : Merge Intervals
    LeetCode : https://leetcode.com/problems/merge-intervals/
    Pattern  : Sort + sweep
    TC       : O(n log n)   SC: O(n)

    PSEUDOCODE
      sort by start
      out = []
      for s, e:
          if out and s <= out[-1][1]: out[-1][1] = max(out[-1][1], e)
          else: out.append([s, e])
    """
    intervals.sort(key=lambda iv: iv[0])    # process left-to-right by start time
    out: List[List[int]] = []
    for s, e in intervals:
        if out and s <= out[-1][1]:         # current overlaps the last merged one
            out[-1][1] = max(out[-1][1], e) # extend the end if needed
        else:
            out.append([s, e])              # disjoint -> start a new block
    return out


def insert(intervals: List[List[int]], new: List[int]) -> List[List[int]]:
    """
    Problem  : Insert Interval (list already sorted & disjoint)
    LeetCode : https://leetcode.com/problems/insert-interval/
    Pattern  : Three-phase sweep (before / overlap / after)
    TC       : O(n)      SC: O(n)

    PSEUDOCODE
      add all intervals ending before new starts
      merge all intervals overlapping new into a single interval
      add all intervals starting after new ends
    """
    res: List[List[int]] = []
    i, n = 0, len(intervals)

    # Phase 1: intervals entirely before `new` (no overlap)
    while i < n and intervals[i][1] < new[0]:
        res.append(intervals[i])
        i += 1

    # Phase 2: absorb every interval overlapping `new`
    while i < n and intervals[i][0] <= new[1]:
        new[0] = min(new[0], intervals[i][0])
        new[1] = max(new[1], intervals[i][1])
        i += 1
    res.append(new)                         # push the merged interval

    # Phase 3: intervals entirely after `new`
    while i < n:
        res.append(intervals[i])
        i += 1
    return res


def erase_overlap_intervals(intervals: List[List[int]]) -> int:
    """
    Problem  : Non-overlapping Intervals (min removals to make disjoint)
    LeetCode : https://leetcode.com/problems/non-overlapping-intervals/
    Pattern  : Greedy — sort by END, keep the earliest finisher
    TC       : O(n log n)   SC: O(1)

    PSEUDOCODE
      sort by end
      prev_end = -inf; removed = 0
      for s, e:
          if s >= prev_end: prev_end = e     # keep it (no overlap)
          else: removed += 1                 # overlaps -> drop this one
    """
    intervals.sort(key=lambda iv: iv[1])    # earliest finishing interval first
    prev_end = float("-inf")                # end of the last interval we KEPT
    removed = 0
    for s, e in intervals:
        if s >= prev_end:                   # starts after previous kept -> compatible
            prev_end = e
        else:                               # overlap -> remove current (keeps earlier end)
            removed += 1
    return removed


if __name__ == "__main__":
    assert merge([[1, 3], [2, 6], [8, 10], [15, 18]]) == [[1, 6], [8, 10], [15, 18]]
    assert merge([[1, 4], [4, 5]]) == [[1, 5]]

    assert insert([[1, 3], [6, 9]], [2, 5]) == [[1, 5], [6, 9]]
    assert insert([[1, 2], [3, 5], [6, 7], [8, 10], [12, 16]], [4, 8]) == \
        [[1, 2], [3, 10], [12, 16]]
    assert insert([], [5, 7]) == [[5, 7]]

    assert erase_overlap_intervals([[1, 2], [2, 3], [3, 4], [1, 3]]) == 1
    assert erase_overlap_intervals([[1, 2], [1, 2], [1, 2]]) == 2
    assert erase_overlap_intervals([[1, 2], [2, 3]]) == 0
    print("05 Merge Intervals: all tests passed")
