"""
============================================================
 PATTERN 20 — BIT MANIPULATION
============================================================
WHEN TO USE
  XOR tricks (pairing/cancellation), counting set bits, encoding a
  small set as an integer, or arithmetic without +/-. Often gives
  O(1) space where hashing would use O(n).

KEY IDENTITIES
  x ^ x = 0,  x ^ 0 = x          (XOR cancels pairs)
  n & (n - 1)  clears the lowest set bit
  n & (-n)     isolates the lowest set bit
============================================================
"""
from typing import List


def single_number(nums: List[int]) -> int:
    """
    Problem  : Single Number (every element twice except one)
    LeetCode : single-number     TC: O(n)  SC: O(1)
    XOR all: duplicates cancel to 0, leaving the unique value.
    """
    result = 0
    for x in nums:
        result ^= x                           # pairs cancel; the loner survives
    return result


def hamming_weight(n: int) -> int:
    """
    Problem  : Number of 1 Bits   LeetCode: number-of-1-bits     TC: O(#set bits)  SC: O(1)
    """
    count = 0
    while n:
        n &= n - 1                            # clear the lowest set bit each iteration
        count += 1
    return count


def count_bits(n: int) -> List[int]:
    """
    Problem  : Counting Bits (set-bit count for 0..n)   LeetCode: counting-bits
    DP       : bits[i] = bits[i >> 1] + (i & 1)   TC: O(n)  SC: O(n)
    """
    bits = [0] * (n + 1)
    for i in range(1, n + 1):
        bits[i] = bits[i >> 1] + (i & 1)      # i without its last bit, plus that last bit
    return bits


def missing_number(nums: List[int]) -> int:
    """
    Problem  : Missing Number (0..n with one missing)   LeetCode: missing-number
    XOR indices with values; everything cancels except the missing index.
    TC       : O(n)  SC: O(1)
    """
    result = len(nums)                        # start with n (the top index)
    for i, x in enumerate(nums):
        result ^= i ^ x                       # cancel each present index/value pair
    return result


def reverse_bits(n: int) -> int:
    """
    Problem  : Reverse Bits (32-bit)   LeetCode: reverse-bits     TC: O(32)  SC: O(1)
    """
    result = 0
    for _ in range(32):
        result = (result << 1) | (n & 1)      # shift result left, append n's lowest bit
        n >>= 1
    return result


def get_sum(a: int, b: int) -> int:
    """
    Problem  : Sum of Two Integers (no + or -)   LeetCode: sum-of-two-integers
    a ^ b = sum without carry; (a & b) << 1 = the carry; repeat until no carry.
    (Uses a 32-bit mask to emulate fixed-width integer overflow.)
    """
    mask = 0xFFFFFFFF
    while b & mask:
        carry = (a & b) << 1                  # bits where both are 1 carry over
        a = a ^ b                             # add without carry
        b = carry
    a &= mask
    # interpret as signed 32-bit if the sign bit is set
    return a if a <= 0x7FFFFFFF else ~(a ^ mask)


if __name__ == "__main__":
    assert single_number([2, 2, 1]) == 1
    assert single_number([4, 1, 2, 1, 2]) == 4

    assert hamming_weight(0b1011) == 3
    assert hamming_weight(0b10000000000000000000000000000000) == 1

    assert count_bits(5) == [0, 1, 1, 2, 1, 2]

    assert missing_number([3, 0, 1]) == 2
    assert missing_number([9, 6, 4, 2, 3, 5, 7, 0, 1]) == 8

    assert reverse_bits(0b00000010100101000001111010011100) == 964176192

    assert get_sum(1, 2) == 3
    assert get_sum(-2, 3) == 1
    assert get_sum(-1, 1) == 0
    print("20 Bit Manipulation: all tests passed")
