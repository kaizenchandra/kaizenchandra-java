package com.kaizenchandra.leetcode.solution.medium;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * LeetCode 8. String to Integer (atoi).
 * Parses a signed decimal prefix and clamps the result to the int range.
 *
 * @see <a href="https://leetcode.com/problems/string-to-integer-atoi/description/">LeetCode problem</a>
 */
public class Solution0008 {

    private static int skipLeadingSpaces(String s) {
        int index = 0;
        while (index < s.length() && s.charAt(index) == ' ') {
            index++;
        }
        return index;
    }

    private static boolean isSign(char character) {
        return character == '+' || character == '-';
    }

    /**
     * <h2>Approach: Negative Accumulation with Prechecked Overflow</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I parse only the numeric prefix after leading spaces and an optional sign. I accumulate the digits
     * as a negative number because the signed int range has room for one more negative magnitude. Before
     * multiplying or subtracting, I check whether the result would pass the appropriate bound. That lets
     * me clamp immediately and represent the minimum int exactly. It takes constant space and a single
     * pass over the part of the string that determines the answer.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Both sign cases can share negative arithmetic. A sign-specific lower bound guarantees that the final
     * conversion is safe.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Skip leading spaces and consume at most one sign.</li>
     *   <li>Set {@code limit} , {@code multiplicationLimit} , and a zero accumulator.</li>
     *   <li>Convert successive ASCII digits, breaking on the first nondigit.</li>
     *   <li>Clamp on overflow risk or return the accumulator with the requested sign.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code limit} is {@code Integer.MIN_VALUE} for negative input and {@code -Integer.MAX_VALUE}
     *       otherwise.</li>
     *   <li>{@code result < multiplicationLimit} prevents multiplication overflow.</li>
     *   <li>{@code result * 10 < limit + digit} detects whether the next subtraction would cross the
     *       bound.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = " -2147483649x"
     * Skip the space and sign. index = 2, negative = true, limit = -2147483648.
     * After nine digits: result = -214748364.
     * Next digit 9: -2147483640 is less than limit + 9 (-2147483639). Clamp.
     * Output: -2147483648.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The accumulator is the exact negative value of the parsed digits before each iteration. Each guard
     * either permits an in-range update or proves the magnitude can only remain out of range as digits are
     * appended.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n) worst case for n input units, with early termination on nondigit or
     *       overflow.</li>
     *   <li><b>Auxiliary space.</b> O(1), with scalar output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>No digits yields zero. The exact minimum int is accepted.</li>
     *   <li>Leading spaces mean ASCII spaces, and digit recognition is ASCII.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses only {@code int} arithmetic and can stop before processing a long overflowing suffix.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The two guards require care around the asymmetric int range. The wider-accumulator version
     *       uses a single guard. Null input is dereferenced.</li>
     * </ul>
     */
    public record Optimize() {
        public int myAtoi(String s) {
            int index = skipLeadingSpaces(s);
            boolean negative = index < s.length() && s.charAt(index) == '-';
            if (index < s.length() && isSign(s.charAt(index))) {
                index++;
            }

            // The negative range can represent the magnitude of Integer.MIN_VALUE.
            int limit = negative ? Integer.MIN_VALUE : -Integer.MAX_VALUE;
            int multiplicationLimit = limit / 10;
            int result = 0;
            for (; index < s.length(); index++) {
                int digit = s.charAt(index) - '0';
                if (digit < 0 || digit > 9) {
                    break;
                }
                if (result < multiplicationLimit || result * 10 < limit + digit) {
                    return negative ? Integer.MIN_VALUE : Integer.MAX_VALUE;
                }
                result = result * 10 - digit;
            }
            return negative ? result : -result;
        }
    }

    /**
     * <h2>Approach: Positive Magnitude with a Long Overflow Guard</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I skip spaces, record the sign, and build a nonnegative decimal magnitude in a long. The limit is
     * 2,147,483,648 for negative input and 2,147,483,647 for positive input. After every digit I compare
     * the new magnitude with that limit and clamp immediately if it is too large. This keeps the parsing
     * logic straightforward, and the per-digit check also ensures the long itself cannot overflow. The
     * algorithm needs one pass and constant working space.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A wider accumulator can safely hold one more decimal digit than the largest accepted int magnitude.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start after leading spaces and optionally advance past one sign.</li>
     *   <li>Compute the sign-specific {@code limit} and initialize {@code magnitude = 0} .</li>
     *   <li>Append ASCII digits and stop at the first nondigit or once the limit is crossed.</li>
     *   <li>Apply the sign and cast when parsing ends.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code -(long) Integer.MIN_VALUE} widens before negation.</li>
     *   <li>After a successful update {@code magnitude} is at most {@code limit} , so the next
     *       multiplication and addition fit in a long.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "  +42xyz"
     * Start parsing at index 3, negative = false, magnitude = 0.
     * Read 4: magnitude = 4. Read 2: magnitude = 42.
     * Read x: nondigit, break.
     * Output: 42.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The loop accumulates exactly the numeric prefix. If an update crosses the chosen limit, subsequent
     * digits could only increase the magnitude, so early clamping is correct.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n) worst case for n input units, with early termination.</li>
     *   <li><b>Auxiliary space.</b> O(1), with scalar output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A sign with no digits returns zero. The negative limit allows the exact minimum int.</li>
     *   <li>Tabs are treated as nondigits at the start.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Makes overflow detection a direct comparison and handles both limits explicitly.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Requires wider arithmetic. The int-only version avoids that dependency. Null input is
     *       dereferenced.</li>
     * </ul>
     */
    public record LongAccumulator() {
        public int myAtoi(String s) {
            int index = skipLeadingSpaces(s);
            boolean negative = index < s.length() && s.charAt(index) == '-';
            if (index < s.length() && isSign(s.charAt(index))) {
                index++;
            }

            long limit = negative ? -(long) Integer.MIN_VALUE : Integer.MAX_VALUE;
            long magnitude = 0;
            for (; index < s.length(); index++) {
                int digit = s.charAt(index) - '0';
                if (digit < 0 || digit > 9) {
                    break;
                }
                magnitude = magnitude * 10 + digit;
                if (magnitude > limit) {
                    return negative ? Integer.MIN_VALUE : Integer.MAX_VALUE;
                }
            }
            return (int) (negative ? -magnitude : magnitude);
        }
    }

    /**
     * <h2>Approach: Anchored Prefix Matching and Range Parsing</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I use a compiled regex to isolate the optional sign and the run of ASCII digits at the beginning of
     * the input. The matcher returns offsets, so I can pass the original character sequence and the
     * numeric range to the integer parser. A missing match means zero, and a parsing exception on the
     * already-validated digit sequence signals overflow. This keeps the lexical rules compact, though it
     * generally reads the whole run before clamping and an overflow exception can allocate a message.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Anchoring at the start enforces the permitted prefix, and the capture isolates exactly the
     * characters that belong to the numeric value.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Build a matcher for {@code NUMERIC_PREFIX} and call {@code lookingAt()} .</li>
     *   <li>Return zero on failure. On success, take the start and end of group one.</li>
     *   <li>Parse that range in base ten and clamp based on the sign if {@code NumberFormatException} is
     *       thrown.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code " *([+-]?[0-9]+)"} allows only literal leading spaces, an optional sign, and at least
     *       one ASCII digit.</li>
     *   <li>{@code matcher.end(1)} is exclusive and excludes trailing junk.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "  -2147483649x"
     * lookingAt() succeeds. Group 1 spans [2,13) and ends before x.
     * parseInt on that range raises NumberFormatException.
     * s.charAt(2) is '-', so clamp to the minimum.
     * Output: -2147483648.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The group contains a syntactically valid signed integer token. Any parse failure on that token is
     * out of range, and the captured sign determines the appropriate bound.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n) for n input units. The fixed regex takes linear work and the parser
     *       scans at most the matched range.</li>
     *   <li><b>Auxiliary space.</b> O(1) on normal matching and parsing paths for the fixed pattern. A
     *       range parse failure can allocate an O(n) message. Output is a scalar.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An isolated sign or an initial nonspace nondigit gives zero.</li>
     *   <li>Long leading-zero sequences can still parse successfully if the effective magnitude is small.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Declares the input grammar in one pattern and uses range-based parsing without explicitly
     *       slicing the input.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Overflow uses an exception and the regex usually scans the full digit run first. An arithmetic
     *       parser can clamp as soon as it identifies the overflow.</li>
     * </ul>
     */
    public record RegexParsing() {
        private static final Pattern NUMERIC_PREFIX = Pattern.compile(" *([+-]?[0-9]+)");

        public int myAtoi(String s) {
            Matcher matcher = NUMERIC_PREFIX.matcher(s);
            if (!matcher.lookingAt()) {
                return 0;
            }

            int start = matcher.start(1);
            try {
                return Integer.parseInt(s, start, matcher.end(1), 10);
            } catch (NumberFormatException overflow) {
                return s.charAt(start) == '-' ? Integer.MIN_VALUE : Integer.MAX_VALUE;
            }
        }
    }
}
