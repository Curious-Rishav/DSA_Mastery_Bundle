import java.util.*;

/*
 * ============================================================
 *  PATTERN 20 - BIT MANIPULATION
 * ============================================================
 * WHEN TO USE
 *   XOR tricks (pairing/cancellation), counting set bits, encoding
 *   a small set as an integer, or arithmetic without +/-. Often
 *   O(1) space where hashing would use O(n).
 *
 * KEY IDENTITIES
 *   x ^ x = 0, x ^ 0 = x            (XOR cancels pairs)
 *   n & (n-1) clears the lowest set bit
 *   n & (-n)  isolates the lowest set bit
 * ============================================================
 */
public class Pattern20BitManipulation {

    /* Single Number  -  single-number   TC O(n) SC O(1)
       XOR all: duplicates cancel to 0, leaving the unique value. */
    static int singleNumber(int[] nums) {
        int result = 0;
        for (int x : nums) result ^= x;        // pairs cancel; the loner survives
        return result;
    }

    /* Number of 1 Bits  -  number-of-1-bits   TC O(#set bits) SC O(1) */
    static int hammingWeight(int n) {
        int count = 0;
        while (n != 0) { n &= (n - 1); count++; }  // clear lowest set bit each step
        return count;
    }

    /* Counting Bits  -  counting-bits   bits[i]=bits[i>>1]+(i&1)   TC O(n) SC O(n) */
    static int[] countBits(int n) {
        int[] bits = new int[n + 1];
        for (int i = 1; i <= n; i++) bits[i] = bits[i >> 1] + (i & 1);  // drop last bit, add it back
        return bits;
    }

    /* Missing Number  -  missing-number   TC O(n) SC O(1)
       XOR indices with values; everything cancels except the missing index. */
    static int missingNumber(int[] nums) {
        int result = nums.length;              // start with the top index n
        for (int i = 0; i < nums.length; i++) result ^= i ^ nums[i];
        return result;
    }

    /* Reverse Bits  -  reverse-bits   TC O(32) SC O(1) */
    static int reverseBits(int n) {
        int result = 0;
        for (int i = 0; i < 32; i++) {
            result = (result << 1) | (n & 1);  // shift result left, append n's lowest bit
            n >>>= 1;                          // unsigned shift
        }
        return result;
    }

    /* Sum of Two Integers (no + / -)  -  sum-of-two-integers   TC O(32) SC O(1)
       a ^ b = sum without carry; (a & b) << 1 = carry; repeat until no carry. */
    static int getSum(int a, int b) {
        while (b != 0) {
            int carry = (a & b) << 1;          // bits where both are 1 carry over
            a = a ^ b;                         // add without carry
            b = carry;
        }
        return a;
    }

    private static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }

    public static void main(String[] args) {
        check(singleNumber(new int[]{2, 2, 1}) == 1, "single1");
        check(singleNumber(new int[]{4, 1, 2, 1, 2}) == 4, "single2");

        check(hammingWeight(0b1011) == 3, "hw1");
        check(hammingWeight(0x80000000) == 1, "hw2");   // top bit only

        check(Arrays.equals(countBits(5), new int[]{0, 1, 1, 2, 1, 2}), "countBits");

        check(missingNumber(new int[]{3, 0, 1}) == 2, "miss1");
        check(missingNumber(new int[]{9, 6, 4, 2, 3, 5, 7, 0, 1}) == 8, "miss2");

        check(reverseBits(0b00000010100101000001111010011100) == 964176192, "reverse");

        check(getSum(1, 2) == 3, "sum1");
        check(getSum(-2, 3) == 1, "sum2");
        check(getSum(-1, 1) == 0, "sum3");

        System.out.println("20 Bit Manipulation: all tests passed");
    }
}
