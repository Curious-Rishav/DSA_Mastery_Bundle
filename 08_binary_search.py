"""
============================================================
 PATTERN 08 — BINARY SEARCH
============================================================
WHEN TO USE
  (1) Sorted array lookup, OR
  (2) "Search on the answer": the answer lies in a numeric range
      and there's a monotonic feasible(x) predicate
      (once true, always true). Binary-search the smallest/largest
      feasible value. O(log n) per search.

GENERIC TEMPLATE (classic, pseudocode)
  lo, hi = 0, n - 1
  while lo <= hi:
      mid = (lo + hi) // 2
      if arr[mid] == target: return mid
      elif arr[mid] < target: lo = mid + 1
      else: hi = mid - 1
  return -1
============================================================
"""
from typing import List


def binary_search(nums: List[int], target: int) -> int:
    """
    Problem  : Binary Search
    LeetCode : https://leetcode.com/problems/binary-search/
    Pattern  : Classic binary search
    TC       : O(log n)   SC: O(1)
    """
    lo, hi = 0, len(nums) - 1
    while lo <= hi:                          # inclusive bounds
        mid = (lo + hi) // 2                 # midpoint (no overflow risk in Python)
        if nums[mid] == target:
            return mid
        if nums[mid] < target:              # target is to the right
            lo = mid + 1
        else:                               # target is to the left
            hi = mid - 1
    return -1


def search_rotated(nums: List[int], target: int) -> int:
    """
    Problem  : Search in Rotated Sorted Array
    LeetCode : https://leetcode.com/problems/search-in-rotated-sorted-array/
    Pattern  : Binary search with a sorted-half check
    TC       : O(log n)   SC: O(1)

    PSEUDOCODE
      lo, hi = 0, n-1
      while lo <= hi:
          mid = ...
          if nums[mid] == target: return mid
          if left half sorted (nums[lo] <= nums[mid]):
              if target in [nums[lo], nums[mid]): hi = mid-1 else lo = mid+1
          else:  # right half sorted
              if target in (nums[mid], nums[hi]]: lo = mid+1 else hi = mid-1
    """
    lo, hi = 0, len(nums) - 1
    while lo <= hi:
        mid = (lo + hi) // 2
        if nums[mid] == target:
            return mid
        if nums[lo] <= nums[mid]:           # left half [lo..mid] is sorted
            if nums[lo] <= target < nums[mid]:
                hi = mid - 1                # target lies in the sorted left half
            else:
                lo = mid + 1
        else:                               # right half [mid..hi] is sorted
            if nums[mid] < target <= nums[hi]:
                lo = mid + 1                # target lies in the sorted right half
            else:
                hi = mid - 1
    return -1


def min_eating_speed(piles: List[int], h: int) -> int:
    """
    Problem  : Koko Eating Bananas
    LeetCode : https://leetcode.com/problems/koko-eating-bananas/
    Pattern  : Binary search on the ANSWER (eating speed)
    TC       : O(n log(max_pile))   SC: O(1)

    PSEUDOCODE
      feasible(k): sum(ceil(pile/k)) <= h        # monotonic in k
      lo, hi = 1, max(piles)
      binary-search the smallest k with feasible(k) true
    """
    def hours_needed(k: int) -> int:
        # ceil division without floats: (pile + k - 1) // k
        return sum((pile + k - 1) // k for pile in piles)

    lo, hi = 1, max(piles)                   # speed must be at least 1
    while lo < hi:                           # searching for smallest feasible speed
        mid = (lo + hi) // 2
        if hours_needed(mid) <= h:          # feasible -> try to go slower
            hi = mid
        else:                               # too slow -> must speed up
            lo = mid + 1
    return lo                                # lo == hi == minimal valid speed


def find_min(nums: List[int]) -> int:
    """
    Problem  : Find Minimum in Rotated Sorted Array
    LeetCode : https://leetcode.com/problems/find-minimum-in-rotated-sorted-array/
    Pattern  : Binary search toward the unsorted side
    TC       : O(log n)   SC: O(1)

    PSEUDOCODE
      lo, hi = 0, n-1
      while lo < hi:
          mid = ...
          if nums[mid] > nums[hi]: lo = mid+1   # min is to the right
          else: hi = mid                        # min is at mid or left
      return nums[lo]
    """
    lo, hi = 0, len(nums) - 1
    while lo < hi:
        mid = (lo + hi) // 2
        if nums[mid] > nums[hi]:            # rotation point is to the right of mid
            lo = mid + 1
        else:                               # nums[mid] <= nums[hi]: min at mid or left
            hi = mid
    return nums[lo]


if __name__ == "__main__":
    assert binary_search([-1, 0, 3, 5, 9, 12], 9) == 4
    assert binary_search([-1, 0, 3, 5, 9, 12], 2) == -1

    assert search_rotated([4, 5, 6, 7, 0, 1, 2], 0) == 4
    assert search_rotated([4, 5, 6, 7, 0, 1, 2], 3) == -1
    assert search_rotated([1], 0) == -1

    assert min_eating_speed([3, 6, 7, 11], 8) == 4
    assert min_eating_speed([30, 11, 23, 4, 20], 5) == 30
    assert min_eating_speed([30, 11, 23, 4, 20], 6) == 23

    assert find_min([3, 4, 5, 1, 2]) == 1
    assert find_min([4, 5, 6, 7, 0, 1, 2]) == 0
    assert find_min([11, 13, 15, 17]) == 11
    print("08 Binary Search: all tests passed")
