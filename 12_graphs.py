"""
============================================================
 PATTERN 12 — GRAPHS (BFS / DFS on grids & adjacency)
============================================================
WHEN TO USE
  Nodes + edges, grids as implicit graphs, connectivity,
  reachability, shortest hops. DFS/flood-fill for "explore a
  region"; BFS for "spread level by level / shortest path".
  Always track visited to avoid infinite loops. O(V+E).

GENERIC TEMPLATE (grid DFS flood fill, pseudocode)
  def dfs(r, c):
      if out of bounds or blocked or visited: return
      mark visited
      dfs on 4 neighbours
============================================================
"""
from collections import deque
from typing import List, Optional


def num_islands(grid: List[List[str]]) -> int:
    """
    Problem  : Number of Islands
    LeetCode : number-of-islands     TC: O(m*n)  SC: O(m*n) worst-case recursion
    """
    if not grid:
        return 0
    rows, cols = len(grid), len(grid[0])
    count = 0

    def sink(r, c):
        if r < 0 or c < 0 or r >= rows or c >= cols or grid[r][c] != "1":
            return
        grid[r][c] = "0"                      # mark visited by sinking the land
        sink(r + 1, c); sink(r - 1, c); sink(r, c + 1); sink(r, c - 1)

    for r in range(rows):
        for c in range(cols):
            if grid[r][c] == "1":             # a new, unvisited island
                count += 1
                sink(r, c)                    # flood-fill the whole island
    return count


class GraphNode:
    def __init__(self, val=0, neighbors=None):
        self.val = val
        self.neighbors = neighbors if neighbors is not None else []


def clone_graph(node: Optional[GraphNode]) -> Optional[GraphNode]:
    """
    Problem  : Clone Graph
    LeetCode : clone-graph     TC: O(V+E)  SC: O(V)
    PSEUDOCODE
      DFS with a map old_node -> new_node; clone node, then clone/link neighbours
    """
    if not node:
        return None
    clones = {}                               # original node -> its copy

    def dfs(cur):
        if cur in clones:
            return clones[cur]
        copy = GraphNode(cur.val)
        clones[cur] = copy                    # register before recursing (handles cycles)
        for nb in cur.neighbors:
            copy.neighbors.append(dfs(nb))
        return copy
    return dfs(node)


def pacific_atlantic(heights: List[List[int]]) -> List[List[int]]:
    """
    Problem  : Pacific Atlantic Water Flow
    LeetCode : pacific-atlantic-water-flow     TC: O(m*n)  SC: O(m*n)
    PSEUDOCODE
      from each ocean's border, DFS UPHILL marking reachable cells
      answer = cells reachable from BOTH oceans
    """
    if not heights:
        return []
    rows, cols = len(heights), len(heights[0])
    pac, atl = set(), set()                    # cells that can reach each ocean

    def dfs(r, c, seen, prev_h):
        if (r, c) in seen or r < 0 or c < 0 or r >= rows or c >= cols or heights[r][c] < prev_h:
            return                             # water flows only from higher/equal to lower
        seen.add((r, c))
        for dr, dc in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            dfs(r + dr, c + dc, seen, heights[r][c])

    for c in range(cols):                       # top row -> Pacific, bottom row -> Atlantic
        dfs(0, c, pac, heights[0][c])
        dfs(rows - 1, c, atl, heights[rows - 1][c])
    for r in range(rows):                       # left col -> Pacific, right col -> Atlantic
        dfs(r, 0, pac, heights[r][0])
        dfs(r, cols - 1, atl, heights[r][cols - 1])

    return [[r, c] for (r, c) in (pac & atl)]   # reachable from both


def oranges_rotting(grid: List[List[int]]) -> int:
    """
    Problem  : Rotting Oranges (minutes until all rot; -1 if impossible)
    LeetCode : rotting-oranges     TC: O(m*n)  SC: O(m*n)
    Pattern  : Multi-source BFS (all rotten cells start at time 0)
    """
    rows, cols = len(grid), len(grid[0])
    q = deque()
    fresh = 0
    for r in range(rows):
        for c in range(cols):
            if grid[r][c] == 2:
                q.append((r, c, 0))            # (row, col, minute)
            elif grid[r][c] == 1:
                fresh += 1

    minutes = 0
    while q:
        r, c, t = q.popleft()
        minutes = max(minutes, t)
        for dr, dc in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            nr, nc = r + dr, c + dc
            if 0 <= nr < rows and 0 <= nc < cols and grid[nr][nc] == 1:
                grid[nr][nc] = 2               # this fresh orange rots now
                fresh -= 1
                q.append((nr, nc, t + 1))
    return minutes if fresh == 0 else -1       # some fresh unreachable -> impossible


if __name__ == "__main__":
    g = [["1", "1", "0", "0"], ["1", "1", "0", "0"], ["0", "0", "1", "0"], ["0", "0", "0", "1"]]
    assert num_islands(g) == 3

    # clone graph: 4-node square 1-2-3-4-1
    n1, n2, n3, n4 = GraphNode(1), GraphNode(2), GraphNode(3), GraphNode(4)
    n1.neighbors = [n2, n4]; n2.neighbors = [n1, n3]; n3.neighbors = [n2, n4]; n4.neighbors = [n1, n3]
    c1 = clone_graph(n1)
    assert c1 is not n1 and c1.val == 1 and sorted(n.val for n in c1.neighbors) == [2, 4]

    heights = [[1, 2, 2, 3, 5], [3, 2, 3, 4, 4], [2, 4, 5, 3, 1], [6, 7, 1, 4, 5], [5, 1, 1, 2, 4]]
    pa = pacific_atlantic(heights)
    assert sorted(map(tuple, pa)) == sorted([(0, 4), (1, 3), (1, 4), (2, 2), (3, 0), (3, 1), (4, 0)])

    assert oranges_rotting([[2, 1, 1], [1, 1, 0], [0, 1, 1]]) == 4
    assert oranges_rotting([[2, 1, 1], [0, 1, 1], [1, 0, 1]]) == -1
    assert oranges_rotting([[0, 2]]) == 0
    print("12 Graphs: all tests passed")
