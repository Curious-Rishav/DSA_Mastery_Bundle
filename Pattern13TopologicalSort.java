import java.util.*;

/*
 * ============================================================
 *  PATTERN 13 - TOPOLOGICAL SORT
 * ============================================================
 * WHEN TO USE
 *   Ordering items under prerequisite/dependency constraints on a
 *   DAG. Kahn's (BFS): repeatedly remove in-degree-0 nodes. If not
 *   all nodes come out, a cycle exists (no valid ordering). O(V+E).
 *
 * GENERIC TEMPLATE (Kahn's, pseudocode)
 *   compute in-degrees; queue all in-degree-0 nodes
 *   pop u -> output; for edge u->v: indeg[v]--; if 0 enqueue v
 *   if output count < V: cycle
 * ============================================================
 */
public class Pattern13TopologicalSort {

    /* Course Schedule  -  course-schedule   TC O(V+E) SC O(V+E) */
    static boolean canFinish(int numCourses, int[][] prerequisites) {
        List<List<Integer>> graph = new ArrayList<>();
        for (int i = 0; i < numCourses; i++) graph.add(new ArrayList<>());
        int[] indeg = new int[numCourses];
        for (int[] p : prerequisites) {        // p = {course, prereq}
            graph.get(p[1]).add(p[0]);
            indeg[p[0]]++;
        }
        Queue<Integer> q = new LinkedList<>();
        for (int c = 0; c < numCourses; c++) if (indeg[c] == 0) q.add(c);
        int taken = 0;
        while (!q.isEmpty()) {
            int node = q.poll(); taken++;
            for (int nxt : graph.get(node)) if (--indeg[nxt] == 0) q.add(nxt);
        }
        return taken == numCourses;            // all taken -> acyclic
    }

    /* Course Schedule II  -  course-schedule-ii   TC O(V+E) SC O(V+E) */
    static int[] findOrder(int numCourses, int[][] prerequisites) {
        List<List<Integer>> graph = new ArrayList<>();
        for (int i = 0; i < numCourses; i++) graph.add(new ArrayList<>());
        int[] indeg = new int[numCourses];
        for (int[] p : prerequisites) { graph.get(p[1]).add(p[0]); indeg[p[0]]++; }

        Queue<Integer> q = new LinkedList<>();
        for (int c = 0; c < numCourses; c++) if (indeg[c] == 0) q.add(c);
        int[] order = new int[numCourses];
        int idx = 0;
        while (!q.isEmpty()) {
            int node = q.poll(); order[idx++] = node;
            for (int nxt : graph.get(node)) if (--indeg[nxt] == 0) q.add(nxt);
        }
        return idx == numCourses ? order : new int[0];   // cycle -> no ordering
    }

    /* Alien Dictionary  -  alien-dictionary   TC O(total chars) SC O(1)
       Build edges from the first differing char between adjacent words; topo sort. */
    static String alienOrder(String[] words) {
        Map<Character, Set<Character>> graph = new HashMap<>();
        Map<Character, Integer> indeg = new HashMap<>();
        for (String w : words)
            for (char ch : w.toCharArray()) {
                graph.putIfAbsent(ch, new HashSet<>());
                indeg.putIfAbsent(ch, 0);
            }
        for (int i = 0; i + 1 < words.length; i++) {
            String a = words[i], b = words[i + 1];
            int min = Math.min(a.length(), b.length());
            boolean diff = false;
            for (int j = 0; j < min; j++) {
                char ca = a.charAt(j), cb = b.charAt(j);
                if (ca != cb) {                // first difference dictates ca < cb
                    if (graph.get(ca).add(cb)) indeg.merge(cb, 1, Integer::sum);
                    diff = true;
                    break;
                }
            }
            if (!diff && a.length() > b.length()) return "";  // prefix after longer word -> invalid
        }
        Queue<Character> q = new LinkedList<>();
        for (var e : indeg.entrySet()) if (e.getValue() == 0) q.add(e.getKey());
        StringBuilder sb = new StringBuilder();
        while (!q.isEmpty()) {
            char c = q.poll(); sb.append(c);
            for (char nxt : graph.get(c)) if (indeg.merge(nxt, -1, Integer::sum) == 0) q.add(nxt);
        }
        return sb.length() == graph.size() ? sb.toString() : "";  // cycle -> invalid
    }

    private static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }

    public static void main(String[] args) {
        check(canFinish(2, new int[][]{{1, 0}}), "cf1");
        check(!canFinish(2, new int[][]{{1, 0}, {0, 1}}), "cf2");

        check(Arrays.equals(findOrder(2, new int[][]{{1, 0}}), new int[]{0, 1}), "fo1");
        int[] fo = findOrder(4, new int[][]{{1, 0}, {2, 0}, {3, 1}, {3, 2}});
        check(fo[0] == 0 && fo[3] == 3, "fo2");
        check(findOrder(2, new int[][]{{0, 1}, {1, 0}}).length == 0, "fo3");

        check(alienOrder(new String[]{"wrt", "wrf", "er", "ett", "rftt"}).equals("wertf"), "ao1");
        check(alienOrder(new String[]{"z", "x"}).equals("zx"), "ao2");
        check(alienOrder(new String[]{"abc", "ab"}).equals(""), "ao3");

        System.out.println("13 Topological Sort: all tests passed");
    }
}
