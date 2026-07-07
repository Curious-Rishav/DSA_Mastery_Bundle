"""
============================================================
 PATTERN 04 — FAST & SLOW POINTERS (Floyd's Tortoise & Hare)
============================================================
WHEN TO USE
  Cycle detection, finding a list's middle, or "find the
  duplicate" style problems where the value space forms an
  implicit linked list. Two pointers move at different speeds;
  they meet iff there is a cycle. O(1) space.

GENERIC TEMPLATE (pseudocode)
  slow = start; fast = start
  while fast and fast.next:
      slow = slow.next          # +1 step
      fast = fast.next.next     # +2 steps
      if slow == fast: cycle found
============================================================
"""
from typing import List, Optional


class ListNode:
    """Minimal singly linked-list node."""
    def __init__(self, val=0, nxt=None):
        self.val = val
        self.next = nxt


def build_list(values, pos=-1):
    """Helper: build a list; if pos >= 0, tail.next links back to node[pos] (cycle)."""
    dummy = ListNode()
    cur = dummy
    nodes = []
    for v in values:
        cur.next = ListNode(v)
        cur = cur.next
        nodes.append(cur)
    if pos >= 0 and nodes:
        cur.next = nodes[pos]               # create the cycle
    return dummy.next


def has_cycle(head: Optional[ListNode]) -> bool:
    """
    Problem  : Linked List Cycle
    LeetCode : https://leetcode.com/problems/linked-list-cycle/
    Pattern  : Fast & Slow Pointers
    TC       : O(n)      SC: O(1)

    PSEUDOCODE
      slow = fast = head
      while fast and fast.next:
          slow = slow.next; fast = fast.next.next
          if slow is fast: return True
      return False
    """
    slow = fast = head
    while fast and fast.next:               # fast leads; stop if it hits the end
        slow = slow.next                    # 1 step
        fast = fast.next.next               # 2 steps
        if slow is fast:                    # same node object -> loop exists
            return True
    return False                            # fast reached None -> no cycle


def find_duplicate(nums: List[int]) -> int:
    """
    Problem  : Find the Duplicate Number (values in 1..n, one repeat)
    LeetCode : https://leetcode.com/problems/find-the-duplicate-number/
    Pattern  : Fast & Slow on value-as-pointer graph
    TC       : O(n)      SC: O(1)  (no array mutation, unlike other tricks)

    PSEUDOCODE
      # treat index -> nums[index] as a "next" pointer; duplicate = cycle entry
      slow = fast = nums[0]
      repeat: slow = nums[slow]; fast = nums[nums[fast]] until they meet
      reset slow to start; advance both by 1 until they meet -> that's the dup
    """
    slow = fast = nums[0]
    while True:                             # phase 1: find a meeting point in the cycle
        slow = nums[slow]                   # 1 hop
        fast = nums[nums[fast]]             # 2 hops
        if slow == fast:
            break
    slow2 = nums[0]                         # phase 2: find the cycle entrance
    while slow2 != slow:                    # both advance 1 step; meet at duplicate
        slow = nums[slow]
        slow2 = nums[slow2]
    return slow


def is_happy(n: int) -> bool:
    """
    Problem  : Happy Number
    LeetCode : https://leetcode.com/problems/happy-number/
    Pattern  : Fast & Slow (sum-of-squares sequence either reaches 1 or cycles)
    TC       : O(log n) per step   SC: O(1)

    PSEUDOCODE
      def sq(x): sum of squares of digits
      slow = n; fast = sq(n)
      while fast != 1 and slow != fast:
          slow = sq(slow); fast = sq(sq(fast))
      return fast == 1
    """
    def sq(x: int) -> int:
        total = 0
        while x:
            x, d = divmod(x, 10)            # peel off last digit
            total += d * d
        return total

    slow, fast = n, sq(n)
    while fast != 1 and slow != fast:       # stop at 1 (happy) or a repeat (cycle)
        slow = sq(slow)                     # 1 step
        fast = sq(sq(fast))                 # 2 steps
    return fast == 1


def middle_node(head: Optional[ListNode]) -> Optional[ListNode]:
    """
    Problem  : Middle of the Linked List (2nd middle if even length)
    LeetCode : https://leetcode.com/problems/middle-of-the-linked-list/
    Pattern  : Fast & Slow Pointers
    TC       : O(n)      SC: O(1)

    PSEUDOCODE
      slow = fast = head
      while fast and fast.next: slow=slow.next; fast=fast.next.next
      return slow
    """
    slow = fast = head
    while fast and fast.next:               # when fast reaches the end...
        slow = slow.next                    # ...slow is exactly at the middle
        fast = fast.next.next
    return slow


if __name__ == "__main__":
    assert has_cycle(build_list([3, 2, 0, -4], pos=1)) is True
    assert has_cycle(build_list([1, 2], pos=0)) is True
    assert has_cycle(build_list([1])) is False
    assert has_cycle(build_list([])) is False

    assert find_duplicate([1, 3, 4, 2, 2]) == 2
    assert find_duplicate([3, 1, 3, 4, 2]) == 3

    assert is_happy(19) is True
    assert is_happy(2) is False

    assert middle_node(build_list([1, 2, 3, 4, 5])).val == 3
    assert middle_node(build_list([1, 2, 3, 4, 5, 6])).val == 4
    print("04 Fast & Slow Pointers: all tests passed")
