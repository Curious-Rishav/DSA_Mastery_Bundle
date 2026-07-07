"""
============================================================
 PATTERN 09 — LINKED LIST
============================================================
WHEN TO USE
  In-place pointer surgery: reversing, merging, re-ordering,
  detecting/removing nodes. The recurring tricks are a DUMMY
  head node (simplifies edge cases at the front) and keeping a
  `prev` pointer while you walk.

GENERIC TEMPLATE (iterative reversal, pseudocode)
  prev = None; cur = head
  while cur:
      nxt = cur.next     # save
      cur.next = prev    # flip
      prev = cur         # advance
      cur = nxt
  return prev            # new head
============================================================
"""
from typing import Optional


class ListNode:
    def __init__(self, val=0, nxt=None):
        self.val = val
        self.next = nxt


def to_list(head):
    """Helper: linked list -> Python list (for asserts)."""
    out = []
    while head:
        out.append(head.val)
        head = head.next
    return out


def build(values):
    """Helper: Python list -> linked list."""
    dummy = ListNode()
    cur = dummy
    for v in values:
        cur.next = ListNode(v)
        cur = cur.next
    return dummy.next


def reverse_list(head: Optional[ListNode]) -> Optional[ListNode]:
    """
    Problem  : Reverse Linked List
    LeetCode : https://leetcode.com/problems/reverse-linked-list/
    Pattern  : Iterative pointer flip
    TC       : O(n)      SC: O(1)
    """
    prev, cur = None, head
    while cur:
        nxt = cur.next          # remember the rest of the list
        cur.next = prev         # reverse the current link
        prev = cur              # prev moves forward
        cur = nxt               # cur moves forward
    return prev                 # prev is the new head


def merge_two_lists(a: Optional[ListNode], b: Optional[ListNode]) -> Optional[ListNode]:
    """
    Problem  : Merge Two Sorted Lists
    LeetCode : https://leetcode.com/problems/merge-two-sorted-lists/
    Pattern  : Dummy head + two pointers
    TC       : O(n + m)  SC: O(1)

    PSEUDOCODE
      dummy; tail = dummy
      while a and b: attach smaller; advance it; advance tail
      attach whatever remains
    """
    dummy = ListNode()          # sentinel so we never special-case the head
    tail = dummy
    while a and b:
        if a.val <= b.val:      # pick the smaller front node
            tail.next = a
            a = a.next
        else:
            tail.next = b
            b = b.next
        tail = tail.next
    tail.next = a or b          # append the non-empty remainder
    return dummy.next


def reorder_list(head: Optional[ListNode]) -> None:
    """
    Problem  : Reorder List  (L0->Ln->L1->Ln-1->...)  in place
    LeetCode : https://leetcode.com/problems/reorder-list/
    Pattern  : Find middle (fast/slow) -> reverse 2nd half -> merge
    TC       : O(n)      SC: O(1)
    """
    if not head or not head.next:
        return
    # 1) find the middle with fast/slow pointers
    slow, fast = head, head
    while fast.next and fast.next.next:
        slow = slow.next
        fast = fast.next.next

    # 2) reverse the second half (starts at slow.next)
    second = slow.next
    slow.next = None            # split into two halves
    prev = None
    while second:
        nxt = second.next
        second.next = prev
        prev = second
        second = nxt
    second = prev               # head of reversed second half

    # 3) weave the two halves together
    first = head
    while second:
        f_next, s_next = first.next, second.next
        first.next = second
        second.next = f_next
        first, second = f_next, s_next


def remove_nth_from_end(head: Optional[ListNode], n: int) -> Optional[ListNode]:
    """
    Problem  : Remove Nth Node From End of List
    LeetCode : https://leetcode.com/problems/remove-nth-node-from-end-of-list/
    Pattern  : Two pointers with a fixed gap of n
    TC       : O(n)      SC: O(1)

    PSEUDOCODE
      dummy -> head; fast = slow = dummy
      advance fast by n+1 steps
      move both until fast is None -> slow is just before the target
      slow.next = slow.next.next
    """
    dummy = ListNode(0, head)   # dummy handles "remove the head" cleanly
    fast = slow = dummy
    for _ in range(n + 1):      # open a gap of n+1 so slow lands before target
        fast = fast.next
    while fast:                 # move together until fast falls off the end
        fast = fast.next
        slow = slow.next
    slow.next = slow.next.next  # unlink the nth-from-end node
    return dummy.next


def add_two_numbers(l1: Optional[ListNode], l2: Optional[ListNode]) -> Optional[ListNode]:
    """
    Problem  : Add Two Numbers (digits stored in reverse order)
    LeetCode : https://leetcode.com/problems/add-two-numbers/
    Pattern  : Elementary addition with carry + dummy head
    TC       : O(max(n, m))   SC: O(max(n, m))
    """
    dummy = ListNode()
    tail = dummy
    carry = 0
    while l1 or l2 or carry:               # continue while digits or carry remain
        d1 = l1.val if l1 else 0
        d2 = l2.val if l2 else 0
        carry, digit = divmod(d1 + d2 + carry, 10)  # split sum into carry + digit
        tail.next = ListNode(digit)
        tail = tail.next
        l1 = l1.next if l1 else None
        l2 = l2.next if l2 else None
    return dummy.next


class LRUCache:
    """
    Problem  : LRU Cache (get/put in O(1))
    LeetCode : https://leetcode.com/problems/lru-cache/
    Pattern  : Hash map + doubly linked list
              (map -> node for O(1) find; DLL for O(1) recency reorder)

    Design
      - dict key -> node
      - dummy head (most-recent side) and tail (least-recent side)
      - get: move node next to head; put: insert/refresh, evict from tail
    """
    class _Node:
        __slots__ = ("key", "val", "prev", "next")
        def __init__(self, key=0, val=0):
            self.key, self.val = key, val
            self.prev = self.next = None

    def __init__(self, capacity: int):
        self.cap = capacity
        self.map = {}                       # key -> _Node
        self.head = self._Node()            # sentinel: most-recently-used side
        self.tail = self._Node()            # sentinel: least-recently-used side
        self.head.next = self.tail
        self.tail.prev = self.head

    def _remove(self, node):
        node.prev.next = node.next
        node.next.prev = node.prev

    def _insert_front(self, node):          # right after head = most recent
        node.next = self.head.next
        node.prev = self.head
        self.head.next.prev = node
        self.head.next = node

    def get(self, key: int) -> int:
        if key not in self.map:
            return -1
        node = self.map[key]
        self._remove(node)                  # touching it makes it most-recent
        self._insert_front(node)
        return node.val

    def put(self, key: int, value: int) -> None:
        if key in self.map:
            self._remove(self.map[key])     # will re-insert refreshed below
        node = self._Node(key, value)
        self.map[key] = node
        self._insert_front(node)
        if len(self.map) > self.cap:        # over capacity -> evict LRU (before tail)
            lru = self.tail.prev
            self._remove(lru)
            del self.map[lru.key]


if __name__ == "__main__":
    assert to_list(reverse_list(build([1, 2, 3, 4, 5]))) == [5, 4, 3, 2, 1]
    assert to_list(reverse_list(build([]))) == []

    assert to_list(merge_two_lists(build([1, 2, 4]), build([1, 3, 4]))) == [1, 1, 2, 3, 4, 4]

    h = build([1, 2, 3, 4, 5]); reorder_list(h)
    assert to_list(h) == [1, 5, 2, 4, 3]
    h = build([1, 2, 3, 4]); reorder_list(h)
    assert to_list(h) == [1, 4, 2, 3]

    assert to_list(remove_nth_from_end(build([1, 2, 3, 4, 5]), 2)) == [1, 2, 3, 5]
    assert to_list(remove_nth_from_end(build([1]), 1)) == []
    assert to_list(remove_nth_from_end(build([1, 2]), 1)) == [1]

    assert to_list(add_two_numbers(build([2, 4, 3]), build([5, 6, 4]))) == [7, 0, 8]
    assert to_list(add_two_numbers(build([9, 9]), build([1]))) == [0, 0, 1]

    lru = LRUCache(2)
    lru.put(1, 1); lru.put(2, 2)
    assert lru.get(1) == 1                   # 1 becomes most-recent
    lru.put(3, 3)                            # evicts key 2
    assert lru.get(2) == -1
    lru.put(4, 4)                            # evicts key 1
    assert lru.get(1) == -1
    assert lru.get(3) == 3 and lru.get(4) == 4
    print("09 Linked List: all tests passed")
