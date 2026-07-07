"""
============================================================
 PATTERN 01 — ARRAYS & HASHING
============================================================
WHEN TO USE
  Reach for a hash map / hash set whenever you need O(1) lookup,
  counting, de-duplication, or "have I seen this before?" checks.
  It trades O(n) memory for turning O(n^2) brute force into O(n).

GENERIC TEMPLATE (pseudocode)
  seen = {}                      # value -> index / count
  for i, x in enumerate(arr):
      if condition_using(seen):  # O(1) lookup
          return answer
      seen[x] = i                # remember what we've processed
============================================================
"""
from collections import defaultdict, Counter
from typing import List


def two_sum(nums: List[int], target: int) -> List[int]:
    """
    Problem  : Two Sum
    LeetCode : https://leetcode.com/problems/two-sum/
    Pattern  : Hashing
    TC       : O(n)      SC: O(n)

    PSEUDOCODE
      seen = {}                     # number -> its index
      for i, x in nums:
          need = target - x         # the complement we want
          if need in seen: return [seen[need], i]
          seen[x] = i
    """
    seen = {}                            # maps a value to the index we saw it at
    for i, x in enumerate(nums):
        need = target - x                # the partner that would complete the pair
        if need in seen:                 # O(1) check — did we already pass it?
            return [seen[need], i]
        seen[x] = i                      # record current value for future partners
    return []                            # problem guarantees a solution; safety net


def group_anagrams(strs: List[str]) -> List[List[str]]:
    """
    Problem  : Group Anagrams
    LeetCode : https://leetcode.com/problems/group-anagrams/
    Pattern  : Hashing (canonical signature as key)
    TC       : O(n * k)  (k = word length; count-based key)   SC: O(n * k)

    PSEUDOCODE
      groups = map(signature -> list of words)
      for word:
          key = 26-length count of letters   # anagrams share this key
          groups[key].append(word)
      return groups.values()
    """
    groups = defaultdict(list)            # signature -> list of anagrams
    for word in strs:
        count = [0] * 26                  # letter-frequency signature (a..z)
        for ch in word:
            count[ord(ch) - ord('a')] += 1
        groups[tuple(count)].append(word) # tuple is hashable -> usable as dict key
    return list(groups.values())


def top_k_frequent(nums: List[int], k: int) -> List[int]:
    """
    Problem  : Top K Frequent Elements
    LeetCode : https://leetcode.com/problems/top-k-frequent-elements/
    Pattern  : Hashing + bucket sort (beats heap's O(n log k))
    TC       : O(n)      SC: O(n)

    PSEUDOCODE
      freq = count of each value
      buckets[i] = list of values that appear exactly i times   # i in 0..n
      walk buckets high->low, collect until we have k values
    """
    freq = Counter(nums)                  # value -> occurrence count
    # buckets[i] holds all values seen exactly i times; max possible count is len(nums)
    buckets = [[] for _ in range(len(nums) + 1)]
    for val, c in freq.items():
        buckets[c].append(val)

    result = []
    for count in range(len(buckets) - 1, 0, -1):   # scan from most-frequent down
        for val in buckets[count]:
            result.append(val)
            if len(result) == k:          # stop as soon as we have k answers
                return result
    return result


def product_except_self(nums: List[int]) -> List[int]:
    """
    Problem  : Product of Array Except Self
    LeetCode : https://leetcode.com/problems/product-of-array-except-self/
    Pattern  : Prefix / suffix products (no division allowed)
    TC       : O(n)      SC: O(1) extra (output array excluded)

    PSEUDOCODE
      pass 1: res[i] = product of everything to the LEFT of i
      pass 2: multiply res[i] by product of everything to the RIGHT of i
    """
    n = len(nums)
    res = [1] * n                         # res[i] will accumulate the answer

    prefix = 1                            # running product of elements left of i
    for i in range(n):
        res[i] = prefix                   # left product only, so far
        prefix *= nums[i]

    suffix = 1                            # running product of elements right of i
    for i in range(n - 1, -1, -1):
        res[i] *= suffix                  # combine with the right product
        suffix *= nums[i]
    return res


if __name__ == "__main__":
    assert sorted(two_sum([2, 7, 11, 15], 9)) == [0, 1]
    assert sorted(two_sum([3, 2, 4], 6)) == [1, 2]

    ga = group_anagrams(["eat", "tea", "tan", "ate", "nat", "bat"])
    assert sorted(sorted(g) for g in ga) == sorted(
        sorted(g) for g in [["eat", "tea", "ate"], ["tan", "nat"], ["bat"]])

    assert sorted(top_k_frequent([1, 1, 1, 2, 2, 3], 2)) == [1, 2]
    assert top_k_frequent([1], 1) == [1]

    assert product_except_self([1, 2, 3, 4]) == [24, 12, 8, 6]
    assert product_except_self([-1, 1, 0, -3, 3]) == [0, 0, 9, 0, 0]
    print("01 Arrays & Hashing: all tests passed")
