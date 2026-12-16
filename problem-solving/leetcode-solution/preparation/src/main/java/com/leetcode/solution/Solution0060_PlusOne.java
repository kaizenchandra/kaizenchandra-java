package com.leetcode.solution;

/**
 * LeetCode 66. Given a nonempty array of decimal digits that represents a nonnegative
 * integer in most-significant-first order, add one and return the resulting digits.
 * The input has no leading zeros except for the number zero.
 */
public class Solution0060_PlusOne {

    /**
     * Propagates a carry in the input digit array.
     *
     * <h2>Approach</h2>
     * <p>In-place carry from right to left.</p>
     * <h3>Interview Explanation</h3>
     * <p>A trailing nine becomes zero and passes a carry left. At the first smaller digit,
     * I increment it and finish. If the carry reaches beyond the first digit, the result
     * needs a new leading one.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Visit the digits from right to left and turn each visited nine into zero.</li>
     *   <li>On the first non-nine, increment it and return the original array.</li>
     *   <li>If all digits carry, return a new array one element longer with a leading one.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * [1,9,9] becomes [1,9,0], then [1,0,0], then [2,0,0].
     * For [9,9], the carry crosses the original array and the result is [1,0,0].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) worst-case time and O(1) auxiliary space, excluding the result allocated
     * when all n digits are nines.</p>
     */
    public record Solution() {
        public int[] plusOne(int[] digits) {
            for (int index = digits.length - 1; index >= 0; index--) {
                if (digits[index] < 9) {
                    digits[index]++;
                    return digits;
                }
                digits[index] = 0;
            }

            int[] result = new int[digits.length + 1];
            result[0] = 1;
            return result;
        }
    }

    /**
     * Produces incremented digits in a fresh array.
     *
     * <h2>Approach</h2>
     * <p>Find the carry destination and copy the unchanged prefix.</p>
     * <h3>Interview Explanation</h3>
     * <p>The carry changes only the rightmost non-nine and the nines after it. I find
     * that position first and build the output from the original prefix, the incremented
     * digit, and the zero-filled suffix. The input stays available to its caller.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Scan backward over trailing nines.</li>
     *   <li>If every digit carries, allocate an extra position and set the leading digit to one.</li>
     *   <li>Otherwise, allocate an array of the original length, copy the prefix before the
     *       carry destination, and write the incremented digit. The suffix stays zero.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * digits = [1,4,9,9]
     * The rightmost non-nine is 4 at index 1. Copy the prefix [1] and write 5.
     * Return [1,5,0,0].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) time for the scan and copy. Auxiliary space is O(1) beyond the O(n) result array.</p>
     */
    public record CopySolution() {
        public int[] plusOne(int[] digits) {
            int carryIndex = digits.length - 1;
            while (carryIndex >= 0 && digits[carryIndex] == 9) {
                carryIndex--;
            }

            if (carryIndex < 0) {
                int[] result = new int[digits.length + 1];
                result[0] = 1;
                return result;
            }

            int[] result = new int[digits.length];
            System.arraycopy(digits, 0, result, 0, carryIndex);
            result[carryIndex] = digits[carryIndex] + 1;
            return result;
        }
    }
}
