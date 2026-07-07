"""
============================================================
 PATTERN 14 — UNION FIND (Disjoint Set Union)
============================================================
WHEN TO USE
  Connectivity questions: connected components, "are these two in
  the same group?", detecting a cycle in an UNDIRECTED graph,
  Kruskal's MST. With path compression + union by rank, each
  operation is near-constant (inverse-Ackermann) amortized.

CORE STRUCTURE
  parent[x] = representative of x's set
  find(x)  -> root, compressing the path along the way
  union(a,b) -> attach smaller tree under larger (by rank)
============================================================
"""
from typing import List


class DSU:
    def __init__(self, n: int):
        self.parent = list(range(n))          # each node starts as its own root
        self.rank = [0] * n                   # tree height estimate
        self.components = n                   # number of disjoint sets

    def find(self, x: int) -> int:
        while self.parent[x] != x:
            self.parent[x] = self.parent[self.parent[x]]  # path compression (halving)
            x = self.parent[x]
        return x

    def union(self, a: int, b: int) -> bool:
        ra, rb = self.find(a), self.find(b)
        if ra == rb:
            return False                      # already connected -> would form a cycle
        if self.rank[ra] < self.rank[rb]:     # attach shorter tree under taller
            ra, rb = rb, ra
        self.parent[rb] = ra
        if self.rank[ra] == self.rank[rb]:
            self.rank[ra] += 1
        self.components -= 1
        return True


def count_components(n: int, edges: List[List[int]]) -> int:
    """
    Problem  : Number of Connected Components in an Undirected Graph
    LeetCode : number-of-connected-components-in-an-undirected-graph
    TC       : O(E * alpha(V))   SC: O(V)
    """
    dsu = DSU(n)
    for a, b in edges:
        dsu.union(a, b)                       # merge endpoints
    return dsu.components


def find_redundant_connection(edges: List[List[int]]) -> List[int]:
    """
    Problem  : Redundant Connection (the edge that creates a cycle)
    LeetCode : redundant-connection     TC: O(E * alpha(V))  SC: O(V)
    """
    dsu = DSU(len(edges) + 1)                 # nodes are 1..n
    for a, b in edges:
        if not dsu.union(a, b):               # union fails -> a,b already connected
            return [a, b]                     # this edge closes a cycle
    return []


def valid_tree(n: int, edges: List[List[int]]) -> bool:
    """
    Problem  : Graph Valid Tree
    LeetCode : graph-valid-tree     TC: O(E * alpha(V))  SC: O(V)
    A tree has exactly n-1 edges AND no cycles (fully connected + acyclic).
    """
    if len(edges) != n - 1:                   # tree must have exactly n-1 edges
        return False
    dsu = DSU(n)
    for a, b in edges:
        if not dsu.union(a, b):               # a cycle appeared
            return False
    return dsu.components == 1                 # everything connected


if __name__ == "__main__":
    assert count_components(5, [[0, 1], [1, 2], [3, 4]]) == 2
    assert count_components(5, [[0, 1], [1, 2], [2, 3], [3, 4]]) == 1

    assert find_redundant_connection([[1, 2], [1, 3], [2, 3]]) == [2, 3]
    assert find_redundant_connection([[1, 2], [2, 3], [3, 4], [1, 4], [1, 5]]) == [1, 4]

    assert valid_tree(5, [[0, 1], [0, 2], [0, 3], [1, 4]]) is True
    assert valid_tree(5, [[0, 1], [1, 2], [2, 3], [1, 3], [1, 4]]) is False
    assert valid_tree(4, [[0, 1], [2, 3]]) is False      # not connected
    print("14 Union Find: all tests passed")
