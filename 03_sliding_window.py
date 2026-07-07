"""
============================================================
 PATTERN 03 — SLIDING WINDOW
============================================================
WHEN TO USE
  "Longest / shortest / max / min contiguous subarray or
  substring satisfying some constraint." Grow a window with the
  right pointer, shrink from the left when the window is invalid.
  O(n) instead of O(n^2) because each element enters & leaves once.

GENERIC TEMPLATE (variable-size window, pseudocode)
  l = 0; state = empty
  for r in range(n):
      add arr[r] to state
      while window invalid:
          remove arr[l] from state; l += 1
      update answer with (r - l + 1)
============================================================
"""
from collections import Counter
from typing import List


def max_profit(prices: List[int]) -> int:
    """
    Problem  : Best Time to Buy and Sell Stock
    LeetCode : https://leetcode.com/problems/best-time-to-buy-and-sell-stock/
    Pattern  : Sliding Window (buy=left, sell=right)
    TC       : O(n)      SC: O(1)

    PSEUDOCODE
      min_buy = +inf; best = 0
      for price:
          min_buy = min(min_buy, price)      # cheapest day so far (left edge)
          best = max(best, price - min_buy)  # profit if we sell today
    """
    min_buy = float("inf")                  # lowest price seen so far
    best = 0                                # best profit achievable
    for price in prices:
        min_buy = min(min_buy, price)       # move buy day if a cheaper price appears
        best = max(best, price - min_buy)   # try selling at today's price
    return best


def length_of_longest_substring(s: str) -> int:
    """
    Problem  : Longest Substring Without Repeating Characters
    LeetCode : https://leetcode.com/problems/longest-substring-without-repeating-characters/
    Pattern  : Sliding Window + set
    TC       : O(n)      SC: O(min(n, alphabet))

    PSEUDOCODE
      window = set(); l = 0; best = 0
      for r, ch:
          while ch in window: remove s[l]; l += 1   # shrink until no dup
          add ch; best = max(best, r - l + 1)
    """
    window = set()                          # characters currently in the window
    l = 0
    best = 0
    for r, ch in enumerate(s):
        while ch in window:                 # duplicate -> shrink from the left
            window.remove(s[l])
            l += 1
        window.add(ch)
        best = max(best, r - l + 1)         # current window length
    return best


def character_replacement(s: str, k: int) -> int:
    """
    Problem  : Longest Repeating Character Replacement
    LeetCode : https://leetcode.com/problems/longest-repeating-character-replacement/
    Pattern  : Sliding Window (track most frequent char in window)
    TC       : O(n)      SC: O(1) (fixed 26-letter map)

    PSEUDOCODE
      count = {}; l = 0; max_freq = 0; best = 0
      for r, ch:
          count[ch] += 1; max_freq = max(max_freq, count[ch])
          if window_len - max_freq > k:      # too many chars to replace
              count[s[l]] -= 1; l += 1
          best = max(best, r - l + 1)
    """
    count = {}                              # char -> frequency inside window
    l = 0
    max_freq = 0                            # highest single-char count seen in window
    best = 0
    for r, ch in enumerate(s):
        count[ch] = count.get(ch, 0) + 1
        max_freq = max(max_freq, count[ch])
        # chars that would need replacing = window_len - max_freq; must be <= k
        if (r - l + 1) - max_freq > k:
            count[s[l]] -= 1                # window invalid -> drop left char
            l += 1
        best = max(best, r - l + 1)
    return best


def min_window(s: str, t: str) -> str:
    """
    Problem  : Minimum Window Substring
    LeetCode : https://leetcode.com/problems/minimum-window-substring/
    Pattern  : Sliding Window (grow to satisfy, shrink to minimize)
    TC       : O(n + m)  SC: O(m)

    PSEUDOCODE
      need = count(t); missing = len(t)
      l = 0; best = (inf, 0, 0)
      for r, ch:
          if need[ch] > 0: missing -= 1     # this char helped
          need[ch] -= 1
          while missing == 0:               # window covers t -> try to shrink
              record if smaller
              need[s[l]] += 1
              if need[s[l]] > 0: missing += 1
              l += 1
    """
    if not t or not s:
        return ""
    need = Counter(t)                       # how many of each char we still require
    missing = len(t)                        # total chars still to satisfy
    l = 0
    best_len, best_l = float("inf"), 0
    for r, ch in enumerate(s):
        if need[ch] > 0:                    # only counts if we actually needed it
            missing -= 1
        need[ch] -= 1                       # may go negative for surplus chars
        while missing == 0:                 # valid window -> shrink from left
            if r - l + 1 < best_len:
                best_len, best_l = r - l + 1, l
            need[s[l]] += 1                 # returning left char to the "needed" pool
            if need[s[l]] > 0:              # now genuinely missing again
                missing += 1
            l += 1
    return "" if best_len == float("inf") else s[best_l:best_l + best_len]


if __name__ == "__main__":
    assert max_profit([7, 1, 5, 3, 6, 4]) == 5
    assert max_profit([7, 6, 4, 3, 1]) == 0

    assert length_of_longest_substring("abcabcbb") == 3
    assert length_of_longest_substring("bbbbb") == 1
    assert length_of_longest_substring("pwwkew") == 3

    assert character_replacement("ABAB", 2) == 4
    assert character_replacement("AABABBA", 1) == 4

    assert min_window("ADOBECODEBANC", "ABC") == "BANC"
    assert min_window("a", "a") == "a"
    assert min_window("a", "aa") == ""
    print("03 Sliding Window: all tests passed")
