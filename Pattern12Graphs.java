import java.util.*;

/*
 * ============================================================
 *  PATTERN 12 - GRAPHS (BFS / DFS on grids & adjacency)
 * ============================================================
 * WHEN TO USE
 *   Nodes + edges, grids as implicit graphs, connectivity,
 *   reachability, shortest hops. DFS/flood-fill for "explore a
 *   region"; BFS for "spread level by level / shortest path".
 *   Track visited to avoid infinite loops. O(V+E).
 * ============================================================
 */
public class Pattern12Graphs {

    /* Number of Islands  -  number-of-islands   TC O(m*n) SC O(m*n) */
    static int numIslands(char[][] grid) {
        if (grid.length == 0) return 0;
        int rows = grid.length, cols = grid[0].length, count = 0;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (grid[r][c] == '1') { count++; sink(grid, r, c); }  // new island -> flood it
        return count;
    }
    private static void sink(char[][] g, int r, int c) {
        if (r < 0 || c < 0 || r >= g.length || c >= g[0].length || g[r][c] != '1') return;
        g[r][c] = '0';                         // mark visited by sinking land
        sink(g, r + 1, c); sink(g, r - 1, c); sink(g, r, c + 1); sink(g, r, c - 1);
    }

    static class GraphNode {
        int val; List<GraphNode> neighbors = new ArrayList<>();
        GraphNode(int v) { val = v; }
    }

    /* Clone Graph  -  clone-graph   TC O(V+E) SC O(V)
       DFS with a map original -> copy; register copy before recursing (handles cycles). */
    static GraphNode cloneGraph(GraphNode node) {
        return dfsClone(node, new HashMap<>());
    }
    private static GraphNode dfsClone(GraphNode cur, Map<GraphNode, GraphNode> clones) {
        if (cur == null) return null;
        if (clones.containsKey(cur)) return clones.get(cur);
        GraphNode copy = new GraphNode(cur.val);
        clones.put(cur, copy);                 // register before recursing
        for (GraphNode nb : cur.neighbors) copy.neighbors.add(dfsClone(nb, clones));
        return copy;
    }

    /* Pacific Atlantic Water Flow  -  pacific-atlantic-water-flow   TC O(m*n) SC O(m*n)
       From each ocean border, DFS UPHILL; answer = cells reachable from BOTH. */
    static List<List<Integer>> pacificAtlantic(int[][] heights) {
        List<List<Integer>> res = new ArrayList<>();
        if (heights.length == 0) return res;
        int rows = heights.length, cols = heights[0].length;
        boolean[][] pac = new boolean[rows][cols], atl = new boolean[rows][cols];
        for (int c = 0; c < cols; c++) {
            dfsFlow(heights, 0, c, pac, Integer.MIN_VALUE);          // top -> Pacific
            dfsFlow(heights, rows - 1, c, atl, Integer.MIN_VALUE);   // bottom -> Atlantic
        }
        for (int r = 0; r < rows; r++) {
            dfsFlow(heights, r, 0, pac, Integer.MIN_VALUE);          // left -> Pacific
            dfsFlow(heights, r, cols - 1, atl, Integer.MIN_VALUE);   // right -> Atlantic
        }
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (pac[r][c] && atl[r][c]) res.add(Arrays.asList(r, c));
        return res;
    }
    private static void dfsFlow(int[][] h, int r, int c, boolean[][] seen, int prev) {
        if (r < 0 || c < 0 || r >= h.length || c >= h[0].length || seen[r][c] || h[r][c] < prev) return;
        seen[r][c] = true;                     // water flows from higher/equal to lower
        dfsFlow(h, r + 1, c, seen, h[r][c]); dfsFlow(h, r - 1, c, seen, h[r][c]);
        dfsFlow(h, r, c + 1, seen, h[r][c]); dfsFlow(h, r, c - 1, seen, h[r][c]);
    }

    /* Rotting Oranges  -  rotting-oranges   TC O(m*n) SC O(m*n)  (multi-source BFS) */
    static int orangesRotting(int[][] grid) {
        int rows = grid.length, cols = grid[0].length, fresh = 0;
        Queue<int[]> q = new LinkedList<>();
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == 2) q.add(new int[]{r, c, 0});   // {row, col, minute}
                else if (grid[r][c] == 1) fresh++;
            }
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        int minutes = 0;
        while (!q.isEmpty()) {
            int[] cell = q.poll();
            minutes = Math.max(minutes, cell[2]);
            for (int[] d : dirs) {
                int nr = cell[0] + d[0], nc = cell[1] + d[1];
                if (nr >= 0 && nc >= 0 && nr < rows && nc < cols && grid[nr][nc] == 1) {
                    grid[nr][nc] = 2; fresh--;                    // this fresh orange rots now
                    q.add(new int[]{nr, nc, cell[2] + 1});
                }
            }
        }
        return fresh == 0 ? minutes : -1;      // leftover fresh -> impossible
    }

    private static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }

    public static void main(String[] args) {
        char[][] g = {{'1','1','0','0'}, {'1','1','0','0'}, {'0','0','1','0'}, {'0','0','0','1'}};
        check(numIslands(g) == 3, "islands");

        GraphNode n1 = new GraphNode(1), n2 = new GraphNode(2), n3 = new GraphNode(3), n4 = new GraphNode(4);
        n1.neighbors = new ArrayList<>(List.of(n2, n4));
        n2.neighbors = new ArrayList<>(List.of(n1, n3));
        n3.neighbors = new ArrayList<>(List.of(n2, n4));
        n4.neighbors = new ArrayList<>(List.of(n1, n3));
        GraphNode c1 = cloneGraph(n1);
        check(c1 != n1 && c1.val == 1 && c1.neighbors.size() == 2, "clone");

        int[][] heights = {{1,2,2,3,5}, {3,2,3,4,4}, {2,4,5,3,1}, {6,7,1,4,5}, {5,1,1,2,4}};
        check(pacificAtlantic(heights).size() == 7, "pacatl");

        check(orangesRotting(new int[][]{{2,1,1}, {1,1,0}, {0,1,1}}) == 4, "rot1");
        check(orangesRotting(new int[][]{{2,1,1}, {0,1,1}, {1,0,1}}) == -1, "rot2");
        check(orangesRotting(new int[][]{{0,2}}) == 0, "rot3");

        System.out.println("12 Graphs: all tests passed");
    }
}
