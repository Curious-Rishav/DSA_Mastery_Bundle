"""
============================================================
 PATTERN 13 — TOPOLOGICAL SORT
============================================================
WHEN TO USE
  Ordering items under prerequisite/dependency constraints on a
  Directed Acyclic Graph (course schedules, build order, task
  deps). Two standard approaches:
   - Kahn's (BFS): repeatedly remove nodes with in-degree 0.
   - DFS post-order: append node after visiting all its deps.
  Both detect a cycle (then no valid ordering exists). O(V+E).

GENERIC TEMPLATE (Kahn's, pseudocode)
  compute in-degree of every node
  queue all in-degree-0 nodes
  while queue: pop u; output u; for each edge u->v: indeg[v]--; if 0 enqueue v
  if output count < V: cycle exists
============================================================
"""
from collections import deque, defaultdict
from typing import List


def can_finish(num_courses: int, prerequisites: List[List[int]]) -> bool:
    """
    Problem  : Course Schedule (is a valid ordering possible?)
    LeetCode : course-schedule     TC: O(V+E)  SC: O(V+E)
    """
    graph = defaultdict(list)                  # course -> courses that depend on it
    indeg = [0] * num_courses
    for course, prereq in prerequisites:
        graph[prereq].append(course)           # must take prereq before course
        indeg[course] += 1

    q = deque(c for c in range(num_courses) if indeg[c] == 0)  # no unmet prerequisites
    taken = 0
    while q:
        node = q.popleft()
        taken += 1
        for nxt in graph[node]:
            indeg[nxt] -= 1                    # one prerequisite satisfied
            if indeg[nxt] == 0:
                q.append(nxt)
    return taken == num_courses                # all taken -> no cycle


def find_order(num_courses: int, prerequisites: List[List[int]]) -> List[int]:
    """
    Problem  : Course Schedule II (return a valid ordering, or [] if impossible)
    LeetCode : course-schedule-ii     TC: O(V+E)  SC: O(V+E)
    """
    graph = defaultdict(list)
    indeg = [0] * num_courses
    for course, prereq in prerequisites:
        graph[prereq].append(course)
        indeg[course] += 1

    q = deque(c for c in range(num_courses) if indeg[c] == 0)
    order = []
    while q:
        node = q.popleft()
        order.append(node)
        for nxt in graph[node]:
            indeg[nxt] -= 1
            if indeg[nxt] == 0:
                q.append(nxt)
    return order if len(order) == num_courses else []   # cycle -> no ordering


def alien_order(words: List[str]) -> str:
    """
    Problem  : Alien Dictionary (derive letter order from a sorted word list)
    LeetCode : alien-dictionary     TC: O(total chars)  SC: O(1) (<=26 nodes)
    PSEUDOCODE
      build graph from first differing char between adjacent words
      invalid case: a longer word precedes its own prefix -> ""
      topological sort the letters
    """
    graph = {c: set() for w in words for c in w}   # every letter is a node
    indeg = {c: 0 for c in graph}

    for a, b in zip(words, words[1:]):             # each adjacent pair
        for ca, cb in zip(a, b):
            if ca != cb:                           # first difference dictates ca < cb
                if cb not in graph[ca]:
                    graph[ca].add(cb)
                    indeg[cb] += 1
                break
        else:                                      # no difference found in the overlap
            if len(a) > len(b):                    # prefix longer than word -> invalid order
                return ""

    q = deque(c for c in indeg if indeg[c] == 0)
    order = []
    while q:
        c = q.popleft()
        order.append(c)
        for nxt in graph[c]:
            indeg[nxt] -= 1
            if indeg[nxt] == 0:
                q.append(nxt)
    return "".join(order) if len(order) == len(graph) else ""   # cycle -> invalid


if __name__ == "__main__":
    assert can_finish(2, [[1, 0]]) is True
    assert can_finish(2, [[1, 0], [0, 1]]) is False

    assert find_order(2, [[1, 0]]) == [0, 1]
    fo = find_order(4, [[1, 0], [2, 0], [3, 1], [3, 2]])
    assert fo[0] == 0 and fo[-1] == 3 and sorted(fo) == [0, 1, 2, 3]
    assert find_order(2, [[0, 1], [1, 0]]) == []

    assert alien_order(["wrt", "wrf", "er", "ett", "rftt"]) in ("wertf",)
    assert alien_order(["z", "x"]) == "zx"
    assert alien_order(["abc", "ab"]) == ""       # invalid: prefix after longer word
    print("13 Topological Sort: all tests passed")
