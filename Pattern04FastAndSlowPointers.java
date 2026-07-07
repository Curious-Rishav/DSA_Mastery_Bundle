import java.util.*;

/*
 * ============================================================
 *  PATTERN 04 - FAST & SLOW POINTERS (Floyd's Tortoise & Hare)
 * ============================================================
 * WHEN TO USE
 *   Cycle detection, list middle, or "find the duplicate" where
 *   values act as pointers. Two pointers move at different speeds
 *   and meet iff there is a cycle. O(1) space.
 *
 * GENERIC TEMPLATE (pseudocode)
 *   slow = fast = start
 *   while fast and fast.next:
 *       slow = slow.next; fast = fast.next.next
 *       if slow == fast: cycle found
 * ============================================================
 */
public class Pattern04FastAndSlowPointers {

    static class ListNode {
        int val; ListNode next;
        ListNode(int v) { val = v; }
    }

    // Helper: build list; if pos >= 0, tail.next links back to node[pos] (cycle)
    static ListNode buildList(int[] values, int pos) {
        ListNode dummy = new ListNode(0), cur = dummy;
        List<ListNode> nodes = new ArrayList<>();
        for (int v : values) { cur.next = new ListNode(v); cur = cur.next; nodes.add(cur); }
        if (pos >= 0 && !nodes.isEmpty()) cur.next = nodes.get(pos);
        return dummy.next;
    }

    /*
     * Problem  : Linked List Cycle   LeetCode: linked-list-cycle
     * Pattern  : Fast & Slow   TC: O(n)   SC: O(1)
     */
    static boolean hasCycle(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;              // 1 step
            fast = fast.next.next;         // 2 steps
            if (slow == fast) return true; // same node object -> loop
        }
        return false;                      // fast hit the end -> no cycle
    }

    /*
     * Problem  : Find the Duplicate Number   LeetCode: find-the-duplicate-number
     * Pattern  : Fast & Slow on value-as-pointer graph   TC: O(n)   SC: O(1)
     * PSEUDOCODE
     *   phase 1: slow=nums[slow], fast=nums[nums[fast]] until they meet
     *   phase 2: reset slow2=nums[0]; advance both by 1 until meet -> duplicate
     */
    static int findDuplicate(int[] nums) {
        int slow = nums[0], fast = nums[0];
        do {
            slow = nums[slow];             // 1 hop
            fast = nums[nums[fast]];       // 2 hops
        } while (slow != fast);
        int slow2 = nums[0];               // find cycle entrance = the duplicate
        while (slow2 != slow) {
            slow = nums[slow];
            slow2 = nums[slow2];
        }
        return slow;
    }

    /*
     * Problem  : Happy Number   LeetCode: happy-number
     * Pattern  : Fast & Slow (sum-of-squares reaches 1 or cycles)   TC: O(log n)/step   SC: O(1)
     */
    static boolean isHappy(int n) {
        int slow = n, fast = sq(n);
        while (fast != 1 && slow != fast) {
            slow = sq(slow);               // 1 step
            fast = sq(sq(fast));           // 2 steps
        }
        return fast == 1;
    }

    private static int sq(int x) {         // sum of squares of digits
        int total = 0;
        while (x > 0) { int d = x % 10; total += d * d; x /= 10; }
        return total;
    }

    /*
     * Problem  : Middle of the Linked List   LeetCode: middle-of-the-linked-list
     * Pattern  : Fast & Slow   TC: O(n)   SC: O(1)  (returns 2nd middle if even)
     */
    static ListNode middleNode(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;                       // slow lands on the middle
    }

    private static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); }

    public static void main(String[] args) {
        check(hasCycle(buildList(new int[]{3, 2, 0, -4}, 1)), "cycle1");
        check(hasCycle(buildList(new int[]{1, 2}, 0)), "cycle2");
        check(!hasCycle(buildList(new int[]{1}, -1)), "cycle3");
        check(!hasCycle(buildList(new int[]{}, -1)), "cycle4");

        check(findDuplicate(new int[]{1, 3, 4, 2, 2}) == 2, "dup1");
        check(findDuplicate(new int[]{3, 1, 3, 4, 2}) == 3, "dup2");

        check(isHappy(19), "happy1");
        check(!isHappy(2), "happy2");

        check(middleNode(buildList(new int[]{1, 2, 3, 4, 5}, -1)).val == 3, "mid1");
        check(middleNode(buildList(new int[]{1, 2, 3, 4, 5, 6}, -1)).val == 4, "mid2");

        System.out.println("04 Fast & Slow Pointers: all tests passed");
    }
}
