import java.util.*;

/*
 * ============================================================
 *  PATTERN 15 - HEAPS / TOP-K
 * ============================================================
 * WHEN TO USE
 *   "K largest / smallest / closest / most frequent", or a running
 *   statistic over a stream (median). A heap keeps the extreme
 *   element at the root in O(log n). For Top-K, a heap of size k
 *   gives O(n log k).
 *
 * Java: PriorityQueue is a MIN-heap by default; pass a comparator
 * for a max-heap.
 * ============================================================
 */
public class Pattern15Heaps {

    /* Kth Largest Element in an Array  -  kth-largest-element-in-an-array   TC O(n log k) SC O(k) */
    static int findKthLargest(int[] nums, int k) {
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();  // keeps k largest
        for (int n : nums) {
            minHeap.offer(n);
            if (minHeap.size() > k) minHeap.poll();              // drop smallest
        }
        return minHeap.peek();                                    // root = kth largest
    }

    /* K Closest Points to Origin  -  k-closest-points-to-origin   TC O(n log k) SC O(k) */
    static int[][] kClosest(int[][] points, int k) {
        // max-heap by squared distance; root is the current farthest
        PriorityQueue<int[]> maxHeap = new PriorityQueue<>((a, b) ->
                (b[0] * b[0] + b[1] * b[1]) - (a[0] * a[0] + a[1] * a[1]));
        for (int[] p : points) {
            maxHeap.offer(p);
            if (maxHeap.size() > k) maxHeap.poll();               // evict farthest
        }
        return maxHeap.toArray(new int[0][]);
    }

    /* Task Scheduler  -  task-scheduler   TC O(total) SC O(1)
       answer = max(len, (fMax-1)*(n+1) + cntMax). */
    static int leastInterval(char[] tasks, int n) {
        int[] freq = new int[26];
        for (char t : tasks) freq[t - 'A']++;
        int fMax = 0, cntMax = 0;
        for (int f : freq) {
            if (f > fMax) { fMax = f; cntMax = 1; }
            else if (f == fMax) cntMax++;
        }
        return Math.max(tasks.length, (fMax - 1) * (n + 1) + cntMax);
    }

    /* Find Median from Data Stream  -  find-median-from-data-stream
       Two heaps: low (max-heap, smaller half) and high (min-heap, larger half). */
    static class MedianFinder {
        private final PriorityQueue<Integer> low = new PriorityQueue<>(Collections.reverseOrder());
        private final PriorityQueue<Integer> high = new PriorityQueue<>();
        void addNum(int num) {
            low.offer(num);                       // add to smaller half
            high.offer(low.poll());               // move its max up to the larger half
            if (high.size() > low.size()) low.offer(high.poll());  // rebalance: low >= high
        }
        double findMedian() {
            if (low.size() > high.size()) return low.peek();       // odd -> middle in low
            return (low.peek() + high.peek()) / 2.0;               // even -> average of roots
        }
    }

    static class ListNode {
        int val; ListNode next;
        ListNode() {}
        ListNode(int v) { val = v; }
    }

    /* Merge k Sorted Lists  -  merge-k-sorted-lists   TC O(N log k) SC O(k) */
    static ListNode mergeKLists(ListNode[] lists) {
        PriorityQueue<ListNode> heap = new PriorityQueue<>((a, b) -> a.val - b.val);
        for (ListNode node : lists) if (node != null) heap.offer(node);  // seed with each head
        ListNode dummy = new ListNode(), tail = dummy;
        while (!heap.isEmpty()) {
            ListNode node = heap.poll();          // smallest current head
            tail.next = node; tail = tail.next;
            if (node.next != null) heap.offer(node.next);
        }
        return dummy.next;
    }

    private static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }

    static ListNode build(int[] vals) {
        ListNode d = new ListNode(), c = d;
        for (int v : vals) { c.next = new ListNode(v); c = c.next; }
        return d.next;
    }
    static int[] arr(ListNode h) {
        List<Integer> o = new ArrayList<>();
        while (h != null) { o.add(h.val); h = h.next; }
        int[] a = new int[o.size()];
        for (int i = 0; i < a.length; i++) a[i] = o.get(i);
        return a;
    }

    public static void main(String[] args) {
        check(findKthLargest(new int[]{3, 2, 1, 5, 6, 4}, 2) == 5, "kth1");
        check(findKthLargest(new int[]{3, 2, 3, 1, 2, 4, 5, 5, 6}, 4) == 4, "kth2");

        int[][] kc = kClosest(new int[][]{{1, 3}, {-2, 2}}, 1);
        check(kc.length == 1 && kc[0][0] == -2 && kc[0][1] == 2, "kclose");

        check(leastInterval(new char[]{'A', 'A', 'A', 'B', 'B', 'B'}, 2) == 8, "task1");
        check(leastInterval(new char[]{'A', 'C', 'A', 'B', 'D', 'B'}, 1) == 6, "task2");
        check(leastInterval(new char[]{'A', 'A', 'A', 'B', 'B', 'B'}, 0) == 6, "task3");

        MedianFinder mf = new MedianFinder();
        mf.addNum(1); mf.addNum(2);
        check(mf.findMedian() == 1.5, "med1");
        mf.addNum(3);
        check(mf.findMedian() == 2.0, "med2");

        ListNode merged = mergeKLists(new ListNode[]{build(new int[]{1, 4, 5}),
                build(new int[]{1, 3, 4}), build(new int[]{2, 6})});
        check(Arrays.equals(arr(merged), new int[]{1, 1, 2, 3, 4, 4, 5, 6}), "mergek");

        System.out.println("15 Heaps / Top-K: all tests passed");
    }
}
