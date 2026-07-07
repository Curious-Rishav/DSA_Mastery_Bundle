import java.util.*;

/*
 * ============================================================
 *  PATTERN 02 - TWO POINTERS
 * ============================================================
 * WHEN TO USE
 *   A (usually sorted) array/string where you compare or converge
 *   from two ends, or advance two indices at different speeds.
 *   Turns many O(n^2) scans into one O(n) pass, O(1) space.
 *
 * GENERIC TEMPLATE (converging pointers, pseudocode)
 *   l, r = 0, n-1
 *   while l < r:
 *       if match(arr[l], arr[r]): record; move both
 *       elif need_bigger: l++
 *       else: r--
 * ============================================================
 */
public class Pattern02TwoPointers {

    /*
     * Problem  : Valid Palindrome   LeetCode: valid-palindrome
     * Pattern  : Two Pointers from both ends   TC: O(n)   SC: O(1)
     */
    static boolean isPalindrome(String s) {
        int l = 0, r = s.length() - 1;
        while (l < r) {
            while (l < r && !Character.isLetterOrDigit(s.charAt(l))) l++;  // skip junk left
            while (l < r && !Character.isLetterOrDigit(s.charAt(r))) r--;  // skip junk right
            if (Character.toLowerCase(s.charAt(l)) != Character.toLowerCase(s.charAt(r)))
                return false;                                              // mismatch
            l++; r--;                                                     // converge
        }
        return true;
    }

    /*
     * Problem  : 3Sum   LeetCode: 3sum
     * Pattern  : Sort + Two Pointers   TC: O(n^2)   SC: O(1) extra
     * PSEUDOCODE
     *   sort; for i (skip dup anchors): two-pointer l=i+1,r=n-1 to hit -nums[i]; skip dup pairs
     */
    static List<List<Integer>> threeSum(int[] nums) {
        Arrays.sort(nums);                          // enables the two-pointer sweep
        List<List<Integer>> res = new ArrayList<>();
        int n = nums.length;
        for (int i = 0; i < n; i++) {
            if (i > 0 && nums[i] == nums[i - 1]) continue;   // skip duplicate first element
            if (nums[i] > 0) break;                          // sorted: can't reach 0 beyond here
            int l = i + 1, r = n - 1;
            while (l < r) {
                int sum = nums[i] + nums[l] + nums[r];
                if (sum < 0) l++;                            // need a bigger left value
                else if (sum > 0) r--;                       // need a smaller right value
                else {
                    res.add(Arrays.asList(nums[i], nums[l], nums[r]));
                    l++; r--;
                    while (l < r && nums[l] == nums[l - 1]) l++;   // skip duplicate lefts
                    while (l < r && nums[r] == nums[r + 1]) r--;   // skip duplicate rights
                }
            }
        }
        return res;
    }

    /*
     * Problem  : Container With Most Water   LeetCode: container-with-most-water
     * Pattern  : Two Pointers, shrink from shorter side   TC: O(n)   SC: O(1)
     */
    static int maxArea(int[] height) {
        int l = 0, r = height.length - 1, best = 0;
        while (l < r) {
            int area = Math.min(height[l], height[r]) * (r - l);  // limited by shorter wall
            best = Math.max(best, area);
            if (height[l] < height[r]) l++;   // discard the shorter wall (only way to improve)
            else r--;
        }
        return best;
    }

    private static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); }

    public static void main(String[] args) {
        check(isPalindrome("A man, a plan, a canal: Panama"), "pal1");
        check(!isPalindrome("race a car"), "pal2");
        check(isPalindrome(" "), "pal3");

        var r = threeSum(new int[]{-1, 0, 1, 2, -1, -4});
        check(r.size() == 2, "3sum count");
        check(r.contains(Arrays.asList(-1, -1, 2)) && r.contains(Arrays.asList(-1, 0, 1)), "3sum vals");
        check(threeSum(new int[]{0, 1, 1}).isEmpty(), "3sum empty");
        check(threeSum(new int[]{0, 0, 0}).equals(List.of(Arrays.asList(0, 0, 0))), "3sum zeros");

        check(maxArea(new int[]{1, 8, 6, 2, 5, 4, 8, 3, 7}) == 49, "maxArea1");
        check(maxArea(new int[]{1, 1}) == 1, "maxArea2");

        System.out.println("02 Two Pointers: all tests passed");
    }
}
