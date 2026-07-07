import java.util.*;

/*
 * ============================================================
 *  PATTERN 09 - LINKED LIST
 * ============================================================
 * WHEN TO USE
 *   In-place pointer surgery: reversing, merging, re-ordering,
 *   detecting/removing nodes. Recurring tricks: a DUMMY head
 *   (simplifies front edge cases) and keeping a prev pointer.
 *
 * GENERIC TEMPLATE (iterative reversal, pseudocode)
 *   prev = null; cur = head
 *   while cur: nxt = cur.next; cur.next = prev; prev = cur; cur = nxt
 *   return prev
 * ============================================================
 */
public class Pattern09LinkedList {

    static class ListNode {
        int val; ListNode next;
        ListNode() {}
        ListNode(int v) { val = v; }
        ListNode(int v, ListNode n) { val = v; next = n; }
    }

    static ListNode build(int[] values) {
        ListNode dummy = new ListNode(), cur = dummy;
        for (int v : values) { cur.next = new ListNode(v); cur = cur.next; }
        return dummy.next;
    }

    static int[] toArray(ListNode head) {
        List<Integer> out = new ArrayList<>();
        while (head != null) { out.add(head.val); head = head.next; }
        int[] a = new int[out.size()];
        for (int i = 0; i < a.length; i++) a[i] = out.get(i);
        return a;
    }

    /*
     * Problem  : Reverse Linked List   LeetCode: reverse-linked-list   TC: O(n)   SC: O(1)
     */
    static ListNode reverseList(ListNode head) {
        ListNode prev = null, cur = head;
        while (cur != null) {
            ListNode nxt = cur.next;   // remember the rest
            cur.next = prev;           // reverse the current link
            prev = cur;                // advance prev
            cur = nxt;                 // advance cur
        }
        return prev;                   // new head
    }

    /*
     * Problem  : Merge Two Sorted Lists   LeetCode: merge-two-sorted-lists   TC: O(n+m)   SC: O(1)
     */
    static ListNode mergeTwoLists(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(), tail = dummy;  // sentinel avoids head special-case
        while (a != null && b != null) {
            if (a.val <= b.val) { tail.next = a; a = a.next; }  // pick smaller front node
            else { tail.next = b; b = b.next; }
            tail = tail.next;
        }
        tail.next = (a != null) ? a : b;                // append remainder
        return dummy.next;
    }

    /*
     * Problem  : Reorder List (L0->Ln->L1->Ln-1...)   LeetCode: reorder-list   TC: O(n)   SC: O(1)
     * Steps: find middle (fast/slow) -> reverse 2nd half -> weave
     */
    static void reorderList(ListNode head) {
        if (head == null || head.next == null) return;
        ListNode slow = head, fast = head;                // 1) find middle
        while (fast.next != null && fast.next.next != null) { slow = slow.next; fast = fast.next.next; }

        ListNode second = slow.next; slow.next = null;    // 2) split & reverse 2nd half
        ListNode prev = null;
        while (second != null) { ListNode nxt = second.next; second.next = prev; prev = second; second = nxt; }
        second = prev;

        ListNode first = head;                            // 3) weave the halves
        while (second != null) {
            ListNode fN = first.next, sN = second.next;
            first.next = second; second.next = fN;
            first = fN; second = sN;
        }
    }

    /*
     * Problem  : Remove Nth Node From End   LeetCode: remove-nth-node-from-end-of-list
     * Pattern  : Two pointers with a fixed gap of n   TC: O(n)   SC: O(1)
     */
    static ListNode removeNthFromEnd(ListNode head, int n) {
        ListNode dummy = new ListNode(0, head);           // handles "remove head" cleanly
        ListNode fast = dummy, slow = dummy;
        for (int i = 0; i < n + 1; i++) fast = fast.next; // open a gap of n+1
        while (fast != null) { fast = fast.next; slow = slow.next; }  // move together
        slow.next = slow.next.next;                       // unlink the target
        return dummy.next;
    }

    /*
     * Problem  : Add Two Numbers (digits reversed)   LeetCode: add-two-numbers
     * Pattern  : Elementary addition with carry + dummy head   TC: O(max(n,m))   SC: O(max(n,m))
     */
    static ListNode addTwoNumbers(ListNode l1, ListNode l2) {
        ListNode dummy = new ListNode(), tail = dummy;
        int carry = 0;
        while (l1 != null || l2 != null || carry != 0) {
            int d1 = (l1 != null) ? l1.val : 0;
            int d2 = (l2 != null) ? l2.val : 0;
            int sum = d1 + d2 + carry;
            carry = sum / 10;                             // split into carry + digit
            tail.next = new ListNode(sum % 10);
            tail = tail.next;
            if (l1 != null) l1 = l1.next;
            if (l2 != null) l2 = l2.next;
        }
        return dummy.next;
    }

    /*
     * Problem  : LRU Cache (get/put O(1))   LeetCode: lru-cache
     * Pattern  : HashMap (O(1) find) + doubly linked list (O(1) recency reorder)
     */
    static class LRUCache {
        private static class Node {
            int key, val; Node prev, next;
            Node(int k, int v) { key = k; val = v; }
        }
        private final int cap;
        private final Map<Integer, Node> map = new HashMap<>();
        private final Node head = new Node(0, 0);   // most-recently-used side
        private final Node tail = new Node(0, 0);   // least-recently-used side

        LRUCache(int capacity) {
            cap = capacity;
            head.next = tail; tail.prev = head;
        }
        private void remove(Node n) { n.prev.next = n.next; n.next.prev = n.prev; }
        private void insertFront(Node n) {          // right after head = most recent
            n.next = head.next; n.prev = head;
            head.next.prev = n; head.next = n;
        }
        int get(int key) {
            if (!map.containsKey(key)) return -1;
            Node n = map.get(key);
            remove(n); insertFront(n);              // touching it -> most recent
            return n.val;
        }
        void put(int key, int value) {
            if (map.containsKey(key)) remove(map.get(key));  // will re-insert refreshed
            Node n = new Node(key, value);
            map.put(key, n); insertFront(n);
            if (map.size() > cap) {                 // over capacity -> evict LRU (before tail)
                Node lru = tail.prev;
                remove(lru); map.remove(lru.key);
            }
        }
    }

    private static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); }

    public static void main(String[] args) {
        check(Arrays.equals(toArray(reverseList(build(new int[]{1, 2, 3, 4, 5}))),
                new int[]{5, 4, 3, 2, 1}), "reverse1");
        check(Arrays.equals(toArray(reverseList(build(new int[]{}))), new int[]{}), "reverse2");

        check(Arrays.equals(toArray(mergeTwoLists(build(new int[]{1, 2, 4}), build(new int[]{1, 3, 4}))),
                new int[]{1, 1, 2, 3, 4, 4}), "merge");

        ListNode h = build(new int[]{1, 2, 3, 4, 5}); reorderList(h);
        check(Arrays.equals(toArray(h), new int[]{1, 5, 2, 4, 3}), "reorder1");
        h = build(new int[]{1, 2, 3, 4}); reorderList(h);
        check(Arrays.equals(toArray(h), new int[]{1, 4, 2, 3}), "reorder2");

        check(Arrays.equals(toArray(removeNthFromEnd(build(new int[]{1, 2, 3, 4, 5}), 2)),
                new int[]{1, 2, 3, 5}), "rm1");
        check(Arrays.equals(toArray(removeNthFromEnd(build(new int[]{1}), 1)), new int[]{}), "rm2");
        check(Arrays.equals(toArray(removeNthFromEnd(build(new int[]{1, 2}), 1)), new int[]{1}), "rm3");

        check(Arrays.equals(toArray(addTwoNumbers(build(new int[]{2, 4, 3}), build(new int[]{5, 6, 4}))),
                new int[]{7, 0, 8}), "add1");
        check(Arrays.equals(toArray(addTwoNumbers(build(new int[]{9, 9}), build(new int[]{1}))),
                new int[]{0, 0, 1}), "add2");

        LRUCache lru = new LRUCache(2);
        lru.put(1, 1); lru.put(2, 2);
        check(lru.get(1) == 1, "lru1");     // 1 becomes most-recent
        lru.put(3, 3);                       // evicts key 2
        check(lru.get(2) == -1, "lru2");
        lru.put(4, 4);                       // evicts key 1
        check(lru.get(1) == -1, "lru3");
        check(lru.get(3) == 3 && lru.get(4) == 4, "lru4");

        System.out.println("09 Linked List: all tests passed");
    }
}
