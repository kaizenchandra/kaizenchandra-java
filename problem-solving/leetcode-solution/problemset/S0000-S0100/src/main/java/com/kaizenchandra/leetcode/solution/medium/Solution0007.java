package com.kaizenchandra.leetcode.solution.medium;

/**
 * LeetCode 7. Reverse Integer.
 * Reverses the decimal digits of a signed int and returns zero when the result is out of range.
 *
 * @see <a href="https://leetcode.com/problems/reverse-integer/description/">LeetCode problem</a>
 */
public class Solution0007 {
    /**
     * <h2>Approach: Arithmetic Reversal with a Wider Accumulator</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I reverse the decimal digits by popping the last digit and appending it to an accumulator. Java's
     * remainder keeps the sign of a negative dividend, so I can handle either sign with the same
     * arithmetic. I use a long for the temporary value and check the 32-bit range before returning. The
     * loop takes one iteration per digit and keeps constant state. This implementation relies on wider
     * arithmetic, which the original problem's stated environment disallows.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Taking the remainder modulo ten extracts the next digit in reverse order, and multiplying the result
     * by ten makes room for it.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code result} to zero.</li>
     *   <li>While {@code x != 0} , append {@code x % 10} and discard that digit with {@code x /= 10} .</li>
     *   <li>Return zero if the reversed value falls outside the signed int range, otherwise cast and
     *       return it.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code x} is the unprocessed signed prefix.</li>
     *   <li>{@code result = result * 10 + x % 10} grows the reversed suffix in {@code long} arithmetic.</li>
     *   <li>The final check compares both endpoints before narrowing.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: x = -120
     * Start: result = 0.
     * Digit 0: result = 0, x = -12.
     * Digit -2: result = -2, x = -1.
     * Digit -1: result = -21, x = 0. Range check passes.
     * Output: -21.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each step appends the least significant remaining decimal digit with its original sign. Integer
     * division approaches zero, so the accumulator encodes the complete reversal when the loop ends.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(d) for d decimal digits, treating zero as one digit.</li>
     *   <li><b>Auxiliary space.</b> O(1), with scalar output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Zero skips the loop. Trailing zeros in the input become insignificant leading zeros.</li>
     *   <li>Reversing 1,534,236,469 exceeds {@code Integer.MAX_VALUE} and returns zero.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Handles both signs uniformly and avoids overflow before the final range check.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Uses {@code long} , contrary to LeetCode's no-64-bit-storage requirement. An int-only solution
     *       would need guards before each update.</li>
     * </ul>
     */
    record OptimizeSolution() {
        public int reverse(int x) {
            long result = 0;
            while (x != 0) {
                result = result * 10 + x % 10;
                x /= 10;
            }
            if (result > Integer.MAX_VALUE || result < Integer.MIN_VALUE) {
                return 0;
            }
            return (int) result;
        }
    }
}
