import java.util.*;

/*
 * Debug.java — drop-in trace helper for every solution in this folder.
 *
 * HOW TO USE
 *   1. Flip Debug.DEBUG = true to turn tracing on (leave false for tests).
 *   2. Put a Debug.trace(...) call at each numbered step from the step-flow
 *      chart, e.g.:
 *
 *          for (int i = 0; i < nums.length; i++) {
 *              int need = target - nums[i];
 *              Debug.trace("step2", "i", i, "x", nums[i], "need", need);  // chart step 2
 *              ...
 *          }
 *
 *   3. Use Debug.enter(name)/Debug.exit(name, value) around a recursive call
 *      to indent nested calls (backtracking, DFS, DP) into a readable tree.
 *
 * Every line is prefixed with [trace] and indented by call depth.
 * Compile/run as a normal single file:  java Debug.java
 */
public class Debug {

    public static boolean DEBUG = false;   // <-- set true to enable tracing
    private static int depth = 0;          // current recursion depth

    /** Print one labelled step followed by key/value pairs. No-op when DEBUG is off. */
    public static void trace(String label, Object... kv) {
        if (!DEBUG) return;
        StringBuilder sb = new StringBuilder("[trace]");
        sb.append("  ".repeat(depth)).append(' ').append(label);
        for (int i = 0; i + 1 < kv.length; i += 2) sb.append(' ').append(kv[i]).append('=').append(kv[i + 1]);
        System.out.println(sb);
    }

    /** Log entry into a (recursive) call and increase indentation. */
    public static void enter(String name, Object... args) {
        if (DEBUG) System.out.println("[trace]" + "  ".repeat(depth) + " -> " + name + Arrays.deepToString(args));
        depth++;
    }

    /** Log return from a call and decrease indentation. */
    public static void exit(String name, Object value) {
        depth--;
        if (DEBUG) System.out.println("[trace]" + "  ".repeat(depth) + " <- " + name + " = " + value);
    }

    // ---------------- demo ----------------
    public static void main(String[] args) {
        DEBUG = true;
        int[] nums = {2, 7, 11, 15};
        int target = 9;
        enter("twoSum", nums, target);
        Map<Integer, Integer> seen = new HashMap<>();
        int[] result = new int[0];
        for (int i = 0; i < nums.length; i++) {
            int need = target - nums[i];
            trace("step2", "i", i, "x", nums[i], "need", need, "seen", seen);
            if (seen.containsKey(need)) { result = new int[]{seen.get(need), i}; break; }
            seen.put(nums[i], i);
        }
        exit("twoSum", Arrays.toString(result));
        System.out.println("result: " + Arrays.toString(result));
    }
}
