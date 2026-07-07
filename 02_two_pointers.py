"""
============================================================
 PATTERN 02 — TWO POINTERS
============================================================
WHEN TO USE
  A (usually sorted) array/string where you compare or converge
  from two ends, or advance two indices at different speeds.
  Turns many O(n^2) scans into a single O(n) pass, O(1) space.

GENERIC TEMPLATE (converging pointers, pseudocode)
  l, r = 0, n - 1
  while l < r:
      if match(arr[l], arr[r]): record; move both
      elif need_bigger: l += 1
      else:            r -= 1
============================================================
"""
from typing import List


def is_palindrome(s: str) -> bool:
    """
    Problem  : Valid Palindrome (ignore case & non-alphanumerics)
    LeetCode : https://leetcode.com/problems/valid-palindrome/
    Pattern  : Two Pointers (from both ends)
    TC       : O(n)      SC: O(1)

    PSEUDOCODE
      l, r = 0, n-1
      while l < r:
          skip non-alphanumeric on both sides
          if lower(l) != lower(r): return False
          move both inward
      return True
    """
    l, r = 0, len(s) - 1
    while l < r:
        while l < r and not s[l].isalnum():   # skip junk from the left
            l += 1
        while l < r and not s[r].isalnum():   # skip junk from the right
            r -= 1
        if s[l].lower() != s[r].lower():       # case-insensitive compare
            return False
        l, r = l + 1, r - 1                     # converge
    return True


def three_sum(nums: List[int]) -> List[List[int]]:
    """
    Problem  : 3Sum (all unique triplets summing to 0)
    LeetCode : https://leetcode.com/problems/3sum/
    Pattern  : Sort + Two Pointers
    TC       : O(n^2)    SC: O(1) extra (ignoring output)

    PSEUDOCODE
      sort nums
      for i in range(n):
          skip duplicate anchors
          two-pointer (l=i+1, r=n-1) to find pairs summing to -nums[i]
          skip duplicate pairs when a triplet is found
    """
    nums.sort()                              # sorting enables the two-pointer sweep
    res = []
    n = len(nums)
    for i in range(n):
        if i > 0 and nums[i] == nums[i - 1]:  # avoid duplicate first element
            continue
        if nums[i] > 0:                       # sorted: no way to reach 0 beyond here
            break
        l, r = i + 1, n - 1                   # search remaining subarray
        while l < r:
            total = nums[i] + nums[l] + nums[r]
            if total < 0:                     # too small -> need a bigger left value
                l += 1
            elif total > 0:                   # too big -> need a smaller right value
                r -= 1
            else:
                res.append([nums[i], nums[l], nums[r]])
                l += 1
                r -= 1
                while l < r and nums[l] == nums[l - 1]:  # skip duplicate lefts
                    l += 1
                while l < r and nums[r] == nums[r + 1]:  # skip duplicate rights
                    r -= 1
    return res


def max_area(height: List[int]) -> int:
    """
    Problem  : Container With Most Water
    LeetCode : https://leetcode.com/problems/container-with-most-water/
    Pattern  : Two Pointers (greedy shrink from the shorter side)
    TC       : O(n)      SC: O(1)

    PSEUDOCODE
      l, r = 0, n-1; best = 0
      while l < r:
          area = min(h[l], h[r]) * (r - l)
          best = max(best, area)
          move the pointer at the SHORTER wall inward (only chance to improve)
    """
    l, r = 0, len(height) - 1
    best = 0
    while l < r:
        # width times the limiting (shorter) wall height
        area = min(height[l], height[r]) * (r - l)
        best = max(best, area)
        if height[l] < height[r]:            # discard the shorter wall; keep taller one
            l += 1
        else:
            r -= 1
    return best


if __name__ == "__main__":
    assert is_palindrome("A man, a plan, a canal: Panama") is True
    assert is_palindrome("race a car") is False
    assert is_palindrome(" ") is True

    r = three_sum([-1, 0, 1, 2, -1, -4])
    assert sorted(sorted(t) for t in r) == sorted(
        sorted(t) for t in [[-1, -1, 2], [-1, 0, 1]])
    assert three_sum([0, 1, 1]) == []
    assert three_sum([0, 0, 0]) == [[0, 0, 0]]

    assert max_area([1, 8, 6, 2, 5, 4, 8, 3, 7]) == 49
    assert max_area([1, 1]) == 1
    print("02 Two Pointers: all tests passed")
