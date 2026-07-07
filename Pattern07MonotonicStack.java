import java.util.*;

/*
 * ============================================================
 *  PATTERN 07 - MONOTONIC STACK
 * ============================================================
 * WHEN TO USE
 *   "Next / previous greater or smaller element", stock spans,
 *   histogram areas. Keep the stack ordered; when a new element
 *   breaks the order, pop and resolve. Each element is pushed and
 *   popped once => O(n).
 *
 * GENERIC TEMPLATE (next greater, pseudocode)
 *   stack = []                     // indices, values decreasing
 *   for i, x: while stack and x > arr[stack.top]: j = pop(); ans[j] = x
 *             stack.push(i)
 * ============================================================
 */
public class Pattern07MonotonicStack {

    /*
     * Problem  : Daily Temperatures   LeetCode: daily-temperatures
     * Pattern  : Monotonic decreasing stack of indices   TC: O(n)   SC: O(n)
     */
    static int[] dailyTemperatures(int[] temps) {
        int n = temps.length;
        int[] res = new int[n];                  // default 0 = no warmer day
        Deque<Integer> stack = new ArrayDeque<>(); // indices awaiting a warmer temp
        for (int i = 0; i < n; i++) {
            while (!stack.isEmpty() && temps[i] > temps[stack.peek()]) {
                int j = stack.pop();
                res[j] = i - j;                  // distance to the warmer day
            }
            stack.push(i);
        }
        return res;
    }

    /*
     * Problem  : Next Greater Element I   LeetCode: next-greater-element-i
     * Pattern  : Monotonic stack + hash map (nums1 subset of nums2)   TC: O(n1+n2)   SC: O(n2)
     */
    static int[] nextGreaterElement(int[] nums1, int[] nums2) {
        Map<Integer, Integer> nxt = new HashMap<>();  // value -> its next greater
        Deque<Integer> stack = new ArrayDeque<>();
        for (int x : nums2) {
            while (!stack.isEmpty() && x > stack.peek()) nxt.put(stack.pop(), x);
            stack.push(x);
        }
        int[] res = new int[nums1.length];
        for (int i = 0; i < nums1.length; i++) res[i] = nxt.getOrDefault(nums1[i], -1);
        return res;
    }

    /*
     * Problem  : Largest Rectangle in Histogram   LeetCode: largest-rectangle-in-histogram
     * Pattern  : Monotonic increasing stack of (index, height)   TC: O(n)   SC: O(n)
     * PSEUDOCODE
     *   for i,h: start=i
     *            while stack.top.height > h: (idx,ph)=pop; best=max(best,ph*(i-idx)); start=idx
     *            push (start,h)
     *   flush remaining: best=max(best, h*(n-idx))
     */
    static int largestRectangleArea(int[] heights) {
        Deque<int[]> stack = new ArrayDeque<>();  // entries: {startIndex, height}
        int best = 0, n = heights.length;
        for (int i = 0; i < n; i++) {
            int start = i;                        // how far left this height can stretch
            while (!stack.isEmpty() && stack.peek()[1] > heights[i]) {
                int[] top = stack.pop();
                best = Math.max(best, top[1] * (i - top[0]));  // width = i - its start
                start = top[0];                   // current bar inherits the freed span
            }
            stack.push(new int[]{start, heights[i]});
        }
        for (int[] e : stack) best = Math.max(best, e[1] * (n - e[0]));  // bars reaching the end
        return best;
    }

    private static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); }

    public static void main(String[] args) {
        check(Arrays.equals(dailyTemperatures(new int[]{73, 74, 75, 71, 69, 72, 76, 73}),
                new int[]{1, 1, 4, 2, 1, 1, 0, 0}), "dt1");
        check(Arrays.equals(dailyTemperatures(new int[]{30, 40, 50, 60}), new int[]{1, 1, 1, 0}), "dt2");
        check(Arrays.equals(dailyTemperatures(new int[]{30, 60, 90}), new int[]{1, 1, 0}), "dt3");

        check(Arrays.equals(nextGreaterElement(new int[]{4, 1, 2}, new int[]{1, 3, 4, 2}),
                new int[]{-1, 3, -1}), "nge1");
        check(Arrays.equals(nextGreaterElement(new int[]{2, 4}, new int[]{1, 2, 3, 4}),
                new int[]{3, -1}), "nge2");

        check(largestRectangleArea(new int[]{2, 1, 5, 6, 2, 3}) == 10, "lra1");
        check(largestRectangleArea(new int[]{2, 4}) == 4, "lra2");
        check(largestRectangleArea(new int[]{2, 1, 2}) == 3, "lra3");

        System.out.println("07 Monotonic Stack: all tests passed");
    }
}
