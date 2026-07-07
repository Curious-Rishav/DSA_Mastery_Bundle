import java.util.*;

/*
 * ============================================================
 *  PATTERN 14 - UNION FIND (Disjoint Set Union)
 * ============================================================
 * WHEN TO USE
 *   Connectivity: connected components, "same group?", cycle in an
 *   UNDIRECTED graph, Kruskal's MST. With path compression + union
 *   by rank, each op is near-constant (inverse-Ackermann) amortized.
 * ============================================================
 */
public class Pattern14UnionFind {

    static class DSU {
        int[] parent, rank;
        int components;
        DSU(int n) {
            parent = new int[n]; rank = new int[n]; components = n;
            for (int i = 0; i < n; i++) parent[i] = i;   // each node its own root
        }
        int find(int x) {
            while (parent[x] != x) {
                parent[x] = parent[parent[x]];           // path compression (halving)
                x = parent[x];
            }
            return x;
        }
        boolean union(int a, int b) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return false;                  // already connected -> a cycle
            if (rank[ra] < rank[rb]) { int t = ra; ra = rb; rb = t; }  // attach shorter under taller
            parent[rb] = ra;
            if (rank[ra] == rank[rb]) rank[ra]++;
            components--;
            return true;
        }
    }

    /* Number of Connected Components  -  number-of-connected-components-in-an-undirected-graph */
    static int countComponents(int n, int[][] edges) {
        DSU dsu = new DSU(n);
        for (int[] e : edges) dsu.union(e[0], e[1]);
        return dsu.components;
    }

    /* Redundant Connection  -  redundant-connection   (edge that closes a cycle) */
    static int[] findRedundantConnection(int[][] edges) {
        DSU dsu = new DSU(edges.length + 1);             // nodes are 1..n
        for (int[] e : edges)
            if (!dsu.union(e[0], e[1])) return e;        // union fails -> already connected
        return new int[0];
    }

    /* Graph Valid Tree  -  graph-valid-tree   (n-1 edges, connected, acyclic) */
    static boolean validTree(int n, int[][] edges) {
        if (edges.length != n - 1) return false;         // a tree has exactly n-1 edges
        DSU dsu = new DSU(n);
        for (int[] e : edges)
            if (!dsu.union(e[0], e[1])) return false;    // a cycle appeared
        return dsu.components == 1;                       // fully connected
    }

    private static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }

    public static void main(String[] args) {
        check(countComponents(5, new int[][]{{0, 1}, {1, 2}, {3, 4}}) == 2, "cc1");
        check(countComponents(5, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}}) == 1, "cc2");

        check(Arrays.equals(findRedundantConnection(new int[][]{{1, 2}, {1, 3}, {2, 3}}), new int[]{2, 3}), "rc1");
        check(Arrays.equals(findRedundantConnection(
                new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 4}, {1, 5}}), new int[]{1, 4}), "rc2");

        check(validTree(5, new int[][]{{0, 1}, {0, 2}, {0, 3}, {1, 4}}), "vt1");
        check(!validTree(5, new int[][]{{0, 1}, {1, 2}, {2, 3}, {1, 3}, {1, 4}}), "vt2");
        check(!validTree(4, new int[][]{{0, 1}, {2, 3}}), "vt3");

        System.out.println("14 Union Find: all tests passed");
    }
}
