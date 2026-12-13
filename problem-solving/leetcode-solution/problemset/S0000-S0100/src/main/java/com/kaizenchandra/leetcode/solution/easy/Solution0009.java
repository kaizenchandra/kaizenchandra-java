package com.kaizenchandra.leetcode.solution.easy;

/**
 * LeetCode 9. Palindrome Number.
 * Tests whether an integer reads the same in both directions in decimal.
 *
 * @see <a href="https://leetcode.com/problems/palindrome-number/description/">LeetCode problem</a>
 */
public class Solution0009 {

    /**
     * <h2>Approach: Full Decimal Reversal</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I compare the input with its full decimal reversal. A negative input is rejected immediately, and a
     * long accumulator safely holds the reversal of any int. I strip one digit at a time with remainder
     * and division, append it to the reversal, and compare the finished value with the original. This
     * gives linear work in the digit count and constant space, with a simple equality test at the end.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A nonnegative integer is a decimal palindrome exactly when reversing its digits leaves its value
     * unchanged.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Reject negatives through the short-circuit in {@code isPalindrome()} .</li>
     *   <li>In {@code reverseDigits()} , start from zero and append remainders until the input is
     *       exhausted.</li>
     *   <li>Compare the computed long to the original int.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code number /= 10} consumes the trailing digit.</li>
     *   <li>The cast in {@code reverseNumber()} is a separate public helper path that narrows the same
     *       computed result.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: x = 1221
     * Start: number = 1221, reversed = 0.
     * Number/reversed after each step: (122,1), (12,12), (1,122), (0,1221).
     * The reversed value equals x.
     * Output: true.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * After each iteration the accumulator contains the processed suffix in reverse order. Comparing the
     * full reversal against a nonnegative input checks symmetry, including the impossibility of matching a
     * nonzero input ending in zero.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(d) for d digits, or O(1) on negative inputs.</li>
     *   <li><b>Auxiliary space.</b> O(1), with scalar output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Zero is a palindrome. Negatives short-circuit before reversal.</li>
     *   <li>{@code reverseNumber()} can wrap on narrowing even though {@code isPalindrome()} compares the
     *       full long safely.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Digit extraction avoids conversion to text and keeps the equality test simple.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Reverses every digit on nonnegative inputs. Half reversal does less arithmetic and stays
     *       within an int.</li>
     * </ul>
     */
    public record Solution() {
        private static long reverseDigits(int number) {
            long reversed = 0;
            while (number != 0) {
                reversed = reversed * 10 + number % 10;
                number /= 10;
            }
            return reversed;
        }

        public boolean isPalindrome(int x) {
            return x >= 0 && reverseDigits(x) == x;
        }

        /**
         * Reverses the digits and narrows the result to an int.
         */
        public int reverseNumber(int number) {
            return (int) reverseDigits(number);
        }
    }

    /**
     * <h2>Approach: Decimal String with Opposing Pointers</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I turn the nonnegative number into decimal text and compare the outer characters. Each match lets
     * the pointers move inward, while a mismatch gives an immediate false result. When the pointers meet
     * or cross, every pair has matched. This is straightforward to present in an interview and uses linear
     * time and space in the digit count because the whole representation is allocated first.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A palindrome consists of equal pairs at opposite positions in the decimal representation.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Reject negative numbers.</li>
     *   <li>Convert {@code x} to {@code digits} , then initialize pointers at the ends.</li>
     *   <li>Compare and move inward until a mismatch or the pointers meet.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code left < right} skips the unpaired middle digit.</li>
     *   <li>The first unequal {@code digits.charAt()} pair returns false.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: x = 1231
     * Start: digits = "1231", left = 0, right = 3.
     * Compare '1' and '1', then move to positions 1 and 2.
     * Compare '2' and '3', a mismatch.
     * Output: false.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every pair compared is a necessary condition for a palindrome. Reaching the center means all
     * necessary pairs have matched.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(d) for d digits, including conversion even if the first pair mismatches.
     *       Negatives return in O(1).</li>
     *   <li><b>Auxiliary space.</b> O(d) for the decimal string. Output is a boolean.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A one-digit value, including zero, skips the loop.</li>
     *   <li>Negatives are rejected before formatting.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Has a direct symmetry check with no numeric reversal or overflow handling.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Allocates a string. Arithmetic alternatives use constant auxiliary space.</li>
     * </ul>
     */
    public record StringComparison() {
        public boolean isPalindrome(int x) {
            if (x < 0) {
                return false;
            }

            String digits = Integer.toString(x);
            for (int left = 0, right = digits.length() - 1; left < right; left++, right--) {
                if (digits.charAt(left) != digits.charAt(right)) {
                    return false;
                }
            }
            return true;
        }
    }

    /**
     * <h2>Approach: Arithmetic Comparison of Outermost Digits</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I find the highest decimal place and compare the leading and trailing digits using quotient and
     * remainder. When they match, I remove both and reduce the place by two decimal positions. The place
     * tracks the intended width even when the remaining middle digits begin with zeros. This gives linear
     * digit work and constant space, with no full reversal or string allocation.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The place value identifies the ends of the current digit interval even if its numeric value lost
     * leading zeros.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Reject negatives and grow {@code place} from one until its quotient is a single digit.</li>
     *   <li>While there are at least two positions, compare both outer digits.</li>
     *   <li>Strip both ends and divide {@code place} by 100 after each match.</li>
     *   <li>Return true when no pair remains.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code x / place} selects the leading position, and {@code x % 10} selects the trailing one.</li>
     *   <li>{@code x = (x % place) / 10} removes the compared pair.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: x = 1001
     * Start: place = 1. Grow it to 1000.
     * Compare 1 and 1. Strip both, so x = 0 and place = 10.
     * Compare the conceptual middle 0 and 0. place becomes 0.
     * Output: true.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The current width is encoded in the decimal place. Each iteration tests and removes one symmetric
     * pair while preserving the interpretation of the remaining positions.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(d) for d digits on nonnegative inputs, including place discovery.</li>
     *   <li><b>Auxiliary space.</b> O(1), with scalar output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Zero and single digits skip pair comparison.</li>
     *   <li>For int inputs the leading place is at most one billion, so the place multiplication fits.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Can exit on the first mismatched pair after finding the leading place and requires no widened
     *       value.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The place-discovery loop adds an initial pass. Half reversal avoids this preparation.</li>
     * </ul>
     */
    public record DigitComparison() {
        public boolean isPalindrome(int x) {
            if (x < 0) {
                return false;
            }

            int place = 1;
            while (x / place >= 10) {
                place *= 10;
            }
            while (place > 1) {
                if (x / place != x % 10) {
                    return false;
                }
                x = (x % place) / 10;
                place /= 100;
            }
            return true;
        }
    }

    /**
     * <h2>Approach: Reversal of the Trailing Half</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I reject negatives and any nonzero value ending in zero. Then I move digits into a reversed trailing
     * half until it meets or exceeds the remaining prefix. If the length is even, I compare the halves
     * directly. If it is odd, dividing the reversed half by ten drops the middle digit. I handle only
     * roughly half the digits, stay within int arithmetic, and keep constant space.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Once trailing zeros are excluded, the reversed part grows by one decimal place per iteration and
     * eventually catches the shrinking prefix.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Apply the sign and trailing-zero guards.</li>
     *   <li>Start {@code reversed} at zero and append digits while {@code x > reversed} .</li>
     *   <li>Return the equality of the halves, either directly or with the extra digit discarded.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code x} shrinks by decimal division after each append.</li>
     *   <li>{@code x == reversed / 10} skips the middle digit when one side has it.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: x = 12321
     * Start: x = 12321, reversed = 0.
     * Digit moves give (x, reversed) = (1232,1), (123,12), (12,123).
     * Stop since 12 &lt;= 123. The odd-length comparison is 12 == 123 / 10.
     * Output: true.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * A palindrome reaches two matching halves, apart from the middle digit in odd-length cases.
     * Conversely, either equality means the two outer halves mirror one another.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(d) for d digits, with O(1) rejection for negatives and nonzero trailing zeros.</li>
     *   <li><b>Auxiliary space.</b> O(1), with scalar output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Zero bypasses the trailing-zero rejection and returns true.</li>
     *   <li>The precheck rejects 10, which cannot have a matching leading zero.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Reduces digit operations and keeps the reversal comfortably in the int range.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The stopping rule and odd-length comparison need a separate explanation. Full reversal has a
     *       simpler final check.</li>
     * </ul>
     */
    public record HalfReversal() {
        public boolean isPalindrome(int x) {
            if (x < 0 || (x != 0 && x % 10 == 0)) {
                return false;
            }

            int reversed = 0;
            while (x > reversed) {
                reversed = reversed * 10 + x % 10;
                x /= 10;
            }

            // Divide by ten to ignore the middle digit for odd-length inputs.
            return x == reversed || x == reversed / 10;
        }
    }
}
