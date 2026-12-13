package com.kaizenchandra.leetcode.solution.easy;

import java.util.Map;

/**
 * LeetCode 13. Roman to Integer.
 * Decodes valid Roman numerals into integers.
 *
 * @see <a href="https://leetcode.com/problems/roman-to-integer/description/">LeetCode problem</a>
 */
public class Solution0013 {

    private static int valueOf(char symbol) {
        return switch (symbol) {
            case 'I' -> 1;
            case 'V' -> 5;
            case 'X' -> 10;
            case 'L' -> 50;
            case 'C' -> 100;
            case 'D' -> 500;
            case 'M' -> 1000;
            default -> throw new IllegalArgumentException("Unknown Roman numeral symbol " + symbol);
        };
    }

    /**
     * <h2>Approach: Left-to-Right Scan with One-Symbol Lookahead</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I read each Roman numeral symbol and check the following symbol when it exists. A smaller symbol
     * before a larger one represents subtraction in a valid numeral, so I subtract it from the running
     * total. Otherwise I add it. The larger symbol is processed normally on the next turn. This uses
     * constant storage and linear time, with a compact switch for the symbol values.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * For canonical Roman numerals, a symbol is subtractive precisely when its immediate successor is
     * larger.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code total} to zero.</li>
     *   <li>Read {@code value} at each {@code index} and compute {@code subtract} using one lookahead.</li>
     *   <li>Add the signed contribution and return the total after the last index.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The lookahead bounds test runs before the second {@code charAt()} .</li>
     *   <li>The shared {@code valueOf()} switch supplies fixed values and rejects unknown symbols.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "MCM"
     * Start: total = 0.
     * M before C: add 1000.
     * C before M: subtract 100, giving 900.
     * Final M: add 1000.
     * Output: 1900.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Ordinary symbols contribute positively, and each legal subtractive pair contributes negative small
     * value plus positive large value. Their sum is the numeral's value.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n) for n symbols, with at most two switch lookups per symbol.</li>
     *   <li><b>Auxiliary space.</b> O(1), with scalar output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>The last symbol always adds.</li>
     *   <li>Empty input returns zero. An unknown symbol throws {@code IllegalArgumentException} .</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Directly expresses the subtract-before-larger rule and needs no token allocation.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Decodes a symbol again if it was previously used as lookahead. The right-to-left scan avoids
     *       that repeat. The rule assumes canonical subtractive pairs.</li>
     * </ul>
     */
    public record Solution() {
        public int romanToInt(String s) {
            int total = 0;
            for (int index = 0; index < s.length(); index++) {
                int value = valueOf(s.charAt(index));
                boolean subtract = index + 1 < s.length() && value < valueOf(s.charAt(index + 1));
                total += subtract ? -value : value;
            }
            return total;
        }
    }

    /**
     * <h2>Approach: Right-to-Left Scan with a Retained Neighbor</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I scan from the end so I already know the value of the symbol immediately to the right. A smaller
     * current value is subtractive, and I add the others. After that comparison I store the current value
     * as the neighbor for the next iteration. I start the neighbor at zero so the rightmost symbol adds
     * naturally. This gives one symbol lookup per iteration, constant space, and linear time.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Reversing the scan turns future lookahead into a single saved value.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start {@code total} and {@code nextValue} at zero and set the index to the last symbol.</li>
     *   <li>Compute the current value and add or subtract it using {@code nextValue} .</li>
     *   <li>Replace {@code nextValue} and decrement the index until the string is consumed.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code nextValue} is the immediate neighbor, even after the current symbol was subtracted.</li>
     *   <li>{@code value < nextValue} identifies a subtractive contribution for valid input.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "XIV"
     * Start: index = 2, total = 0, nextValue = 0.
     * V: add 5. nextValue = 5.
     * I: subtract 1, giving 4. nextValue = 1.
     * X: add 10.
     * Output: 14.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The update keeps the actual value of the next symbol to the right. The comparisons assign the same
     * signs as the canonical subtractive rule, and addition order does not change the result within valid
     * bounds.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n) for n Roman symbols.</li>
     *   <li><b>Auxiliary space.</b> O(1), with scalar output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>For a one-symbol string the initial zero neighbor guarantees addition.</li>
     *   <li>Empty input returns zero. Unknown symbols throw {@code IllegalArgumentException} .</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids repeated symbol decoding and immediately knows the latest right-hand value.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The scan direction may be less natural for a parser reading left to right. The arithmetic
     *       accepts some noncanonical symbol sequences.</li>
     * </ul>
     */
    public record RightToLeft() {
        public int romanToInt(String s) {
            int total = 0;
            int nextValue = 0;
            for (int index = s.length() - 1; index >= 0; index--) {
                int value = valueOf(s.charAt(index));
                total += value < nextValue ? -value : value;
                nextValue = value;
            }
            return total;
        }
    }

    /**
     * <h2>Approach: Greedy Parsing of Subtractive Tokens</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I parse left to right and recognize the six allowed subtractive pairs as two-character tokens. When
     * the pair is in the map, I add its value and advance two positions. Otherwise I decode one symbol and
     * advance one. This makes the subtractive rules explicit and keeps time linear with fixed map size,
     * although the implementation can allocate a short substring on each lookahead.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * In a valid numeral, any two-symbol subtractive token can be consumed as one contribution.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code index} and {@code total} to zero.</li>
     *   <li>If two symbols remain, look up their two-character substring in {@code SUBTRACTIVE_VALUES} .</li>
     *   <li>Consume a matched pair immediately, or add one symbol via {@code valueOf()} .</li>
     *   <li>Continue until {@code index} reaches the length.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The {@code continue} after a pair prevents adding its first symbol twice.</li>
     *   <li>A null {@code pairValue} selects the single-symbol path.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "XIX"
     * Start: index = 0, total = 0.
     * "XI" is not a subtractive pair. Add X = 10 and advance to 1.
     * "IX" maps to 9. Add it and advance to 3.
     * Output: 19.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * On a valid numeral the grammar separates ordinary symbols and subtractive pairs in order. Each step
     * consumes exactly one valid contribution, and the running sum equals the value parsed so far.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n) for n symbols, with constant-size lookups and slices.</li>
     *   <li><b>Auxiliary space.</b> O(1) live space for a bounded temporary substring and fixed map, with
     *       O(n) possible cumulative temporary allocation. Output is scalar.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A lone final symbol uses the ordinary-symbol fallback.</li>
     *   <li>An unknown character throws {@code IllegalArgumentException} when decoded as an ordinary
     *       symbol.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Makes allowed subtractive combinations explicit instead of inferring them from any increasing
     *       pair.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Recognizing allowed pairs does not validate full canonical form. The symbol-comparison loops
     *       avoid temporary substring allocations.</li>
     * </ul>
     */
    public record TokenParsing() {
        private static final Map<String, Integer> SUBTRACTIVE_VALUES = Map.of(
                "IV", 4, "IX", 9, "XL", 40, "XC", 90, "CD", 400, "CM", 900
        );

        public int romanToInt(String s) {
            int total = 0;
            int index = 0;
            while (index < s.length()) {
                if (index + 1 < s.length()) {
                    Integer pairValue = SUBTRACTIVE_VALUES.get(s.substring(index, index + 2));
                    if (pairValue != null) {
                        total += pairValue;
                        index += 2;
                        continue;
                    }
                }
                total += valueOf(s.charAt(index));
                index++;
            }
            return total;
        }
    }
}
