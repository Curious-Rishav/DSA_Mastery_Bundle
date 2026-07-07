import java.util.*;

/*
 * ============================================================
 *  PATTERN 01 - ARRAYS & HASHING
 * ============================================================
 * WHEN TO USE
 *   Reach for a HashMap / HashSet whenever you need O(1) lookup,
 *   counting, de-duplication, or "have I seen this before?".
 *   Trades O(n) memory to turn O(n^2) brute force into O(n).
 *
 * GENERIC TEMPLATE (pseudocode)
 *   seen = {}                       // value -> index / count
 *   for i, x in arr:
 *       if condition_using(seen): return answer   // O(1) lookup
 *       seen[x] = i                                // remember
 * ============================================================
 */
public class Pattern01ArraysAndHashing {

    /*
     * Problem  : Two Sum         LeetCode: two-sum
     * Pattern  : Hashing         TC: O(n)   SC: O(n)
     * PSEUDOCODE
     *   seen = {}
     *   for i, x: need = target - x; if need in seen -> [seen[need], i]; seen[x]=i
     */
    static int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> seen = new HashMap<>();   // value -> index
        for (int i = 0; i < nums.length; i++) {
            int need = target - nums[i];                // complement that completes the pair
            if (seen.containsKey(need)) {               // O(1) check
                return new int[]{seen.get(need), i};
            }
            seen.put(nums[i], i);                       // record for future partners
        }
        return new int[0];                              // guaranteed a solution; safety net
    }

    /*
     * Problem  : Group Anagrams  LeetCode: group-anagrams
     * Pattern  : Hashing (count signature as key)   TC: O(n*k)   SC: O(n*k)
     */
    static List<List<String>> groupAnagrams(String[] strs) {
        Map<String, List<String>> groups = new HashMap<>();  // signature -> anagrams
        for (String word : strs) {
            int[] count = new int[26];                  // letter-frequency signature
            for (char c : word.toCharArray()) count[c - 'a']++;
            String key = Arrays.toString(count);        // same letters -> same key
            groups.computeIfAbsent(key, x -> new ArrayList<>()).add(word);
        }
        return new ArrayList<>(groups.values());
    }

    /*
     * Problem  : Top K Frequent Elements   LeetCode: top-k-frequent-elements
     * Pattern  : Hashing + bucket sort (beats heap's O(n log k))  TC: O(n)  SC: O(n)
     * PSEUDOCODE
     *   freq = count each value
     *   buckets[i] = values seen exactly i times
     *   walk buckets high->low, collect until k
     */
    static int[] topKFrequent(int[] nums, int k) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int n : nums) freq.merge(n, 1, Integer::sum);       // value -> count

        // buckets[c] = list of values occurring exactly c times; max count = nums.length
        List<List<Integer>> buckets = new ArrayList<>();
        for (int i = 0; i <= nums.length; i++) buckets.add(new ArrayList<>());
        for (var e : freq.entrySet()) buckets.get(e.getValue()).add(e.getKey());

        int[] res = new int[k];
        int idx = 0;
        for (int c = buckets.size() - 1; c > 0 && idx < k; c--) {  // most frequent first
            for (int val : buckets.get(c)) {
                res[idx++] = val;
                if (idx == k) break;                              // stop at k answers
            }
        }
        return res;
    }

    /*
     * Problem  : Product of Array Except Self   LeetCode: product-of-array-except-self
     * Pattern  : Prefix / suffix products (no division)   TC: O(n)   SC: O(1) extra
     * PSEUDOCODE
     *   pass 1: res[i] = product of everything LEFT of i
     *   pass 2: res[i] *= product of everything RIGHT of i
     */
    static int[] productExceptSelf(int[] nums) {
        int n = nums.length;
        int[] res = new int[n];

        int prefix = 1;                             // running product of elements left of i
        for (int i = 0; i < n; i++) {
            res[i] = prefix;
            prefix *= nums[i];
        }
        int suffix = 1;                             // running product of elements right of i
        for (int i = n - 1; i >= 0; i--) {
            res[i] *= suffix;
            suffix *= nums[i];
        }
        return res;
    }

    // ---------------- self-tests ----------------
    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    public static void main(String[] args) {
        int[] ts = twoSum(new int[]{2, 7, 11, 15}, 9);
        Arrays.sort(ts);
        check(Arrays.equals(ts, new int[]{0, 1}), "twoSum");

        var ga = groupAnagrams(new String[]{"eat", "tea", "tan", "ate", "nat", "bat"});
        check(ga.size() == 3, "groupAnagrams count");
        int total = 0; for (var g : ga) total += g.size();
        check(total == 6, "groupAnagrams total");

        int[] tk = topKFrequent(new int[]{1, 1, 1, 2, 2, 3}, 2);
        Arrays.sort(tk);
        check(Arrays.equals(tk, new int[]{1, 2}), "topKFrequent");

        check(Arrays.equals(productExceptSelf(new int[]{1, 2, 3, 4}), new int[]{24, 12, 8, 6}), "product");
        check(Arrays.equals(productExceptSelf(new int[]{-1, 1, 0, -3, 3}), new int[]{0, 0, 9, 0, 0}), "product0");

        System.out.println("01 Arrays & Hashing: all tests passed");
    }
}
