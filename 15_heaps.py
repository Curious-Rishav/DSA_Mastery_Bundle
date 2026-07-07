"""
============================================================
 PATTERN 15 — HEAPS / TOP-K
============================================================
WHEN TO USE
  "K largest / smallest / closest / most frequent", or a running
  statistic over a stream (e.g. median). A heap keeps the extreme
  element at the root in O(log n) per push/pop. For Top-K, a heap
  of size k gives O(n log k).

NOTE (Python): heapq is a MIN-heap. For a max-heap, push negated
values. For "k largest", keep a MIN-heap of size k and pop the
smallest whenever it grows past k.
============================================================
"""
import heapq
from collections import Counter
from typing import List, Optional


def find_kth_largest(nums: List[int], k: int) -> int:
    """
    Problem  : Kth Largest Element in an Array
    LeetCode : kth-largest-element-in-an-array     TC: O(n log k)  SC: O(k)
    """
    min_heap = []                             # holds the k largest seen so far
    for n in nums:
        heapq.heappush(min_heap, n)
        if len(min_heap) > k:                 # drop the smallest -> keep top k
            heapq.heappop(min_heap)
    return min_heap[0]                         # root of size-k min-heap = kth largest


def k_closest(points: List[List[int]], k: int) -> List[List[int]]:
    """
    Problem  : K Closest Points to Origin
    LeetCode : k-closest-points-to-origin     TC: O(n log k)  SC: O(k)
    """
    max_heap = []                             # size-k heap of (-dist, point); root = farthest
    for x, y in points:
        d = x * x + y * y                     # squared distance (no sqrt needed)
        heapq.heappush(max_heap, (-d, x, y))
        if len(max_heap) > k:
            heapq.heappop(max_heap)           # evict the current farthest
    return [[x, y] for (_, x, y) in max_heap]


def task_scheduler(tasks: List[str], n: int) -> int:
    """
    Problem  : Task Scheduler (min intervals with cooldown n between same task)
    LeetCode : task-scheduler     TC: O(total)  SC: O(1)  (<=26 task types)
    PSEUDOCODE (math shortcut)
      let f_max = highest task frequency, cnt_max = how many tasks share it
      answer = max(len(tasks), (f_max-1)*(n+1) + cnt_max)
    """
    freq = Counter(tasks)
    f_max = max(freq.values())
    cnt_max = sum(1 for v in freq.values() if v == f_max)
    # frame: (f_max-1) full gaps of size (n+1), plus the final row of most-frequent tasks
    return max(len(tasks), (f_max - 1) * (n + 1) + cnt_max)


class MedianFinder:
    """
    Problem  : Find Median from Data Stream
    LeetCode : find-median-from-data-stream     add: O(log n)  find: O(1)
    Two heaps: `low` (max-heap via negation) holds the smaller half,
    `high` (min-heap) holds the larger half. Keep sizes balanced.
    """
    def __init__(self):
        self.low = []                         # max-heap (store negatives): smaller half
        self.high = []                        # min-heap: larger half

    def add_num(self, num: int) -> None:
        heapq.heappush(self.low, -num)                    # add to smaller half
        heapq.heappush(self.high, -heapq.heappop(self.low))  # move its max to the larger half
        if len(self.high) > len(self.low):                # rebalance so low >= high in size
            heapq.heappush(self.low, -heapq.heappop(self.high))

    def find_median(self) -> float:
        if len(self.low) > len(self.high):
            return -self.low[0]                           # odd count -> middle is in `low`
        return (-self.low[0] + self.high[0]) / 2          # even -> average of the two roots


class ListNode:
    def __init__(self, val=0, nxt=None):
        self.val = val
        self.next = nxt


def merge_k_lists(lists: List[Optional[ListNode]]) -> Optional[ListNode]:
    """
    Problem  : Merge k Sorted Lists
    LeetCode : merge-k-sorted-lists     TC: O(N log k)  SC: O(k)
    Pattern  : Min-heap of the current head of each list
    """
    heap = []                                 # (value, list_index, node)
    for i, node in enumerate(lists):
        if node:
            heapq.heappush(heap, (node.val, i, node))     # i breaks val ties (nodes aren't comparable)

    dummy = ListNode()
    tail = dummy
    while heap:
        _, i, node = heapq.heappop(heap)      # smallest current head across all lists
        tail.next = node
        tail = tail.next
        if node.next:
            heapq.heappush(heap, (node.next.val, i, node.next))
    return dummy.next


if __name__ == "__main__":
    assert find_kth_largest([3, 2, 1, 5, 6, 4], 2) == 5
    assert find_kth_largest([3, 2, 3, 1, 2, 4, 5, 5, 6], 4) == 4

    kc = k_closest([[1, 3], [-2, 2]], 1)
    assert kc == [[-2, 2]]
    assert sorted(map(tuple, k_closest([[3, 3], [5, -1], [-2, 4]], 2))) == sorted([(3, 3), (-2, 4)])

    assert task_scheduler(["A", "A", "A", "B", "B", "B"], 2) == 8
    assert task_scheduler(["A", "C", "A", "B", "D", "B"], 1) == 6
    assert task_scheduler(["A", "A", "A", "B", "B", "B"], 0) == 6

    mf = MedianFinder()
    mf.add_num(1); mf.add_num(2)
    assert mf.find_median() == 1.5
    mf.add_num(3)
    assert mf.find_median() == 2

    def build(vals):
        d = ListNode(); c = d
        for v in vals: c.next = ListNode(v); c = c.next
        return d.next
    def arr(h):
        o = []
        while h: o.append(h.val); h = h.next
        return o
    merged = merge_k_lists([build([1, 4, 5]), build([1, 3, 4]), build([2, 6])])
    assert arr(merged) == [1, 1, 2, 3, 4, 4, 5, 6]
    print("15 Heaps / Top-K: all tests passed")
