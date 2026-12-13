package com.kaizenchandra.leetcode.solution.medium;

/**
 * LeetCode 12. Integer to Roman.
 * Converts an integer from 1 through 3999 into canonical Roman numerals.
 *
 * @see <a href="https://leetcode.com/problems/integer-to-roman/description/">LeetCode problem</a>
 */
public class Solution0012 {

    /**
     * <h2>Approach: Greedy Descending Roman Tokens</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I represent Roman numerals with a descending table that includes both ordinary symbols and
     * subtractive pairs. At each token I emit it as often as it fits and subtract its value. That handles
     * cases like nine hundred directly as CM and lets the remainder flow to the next smaller token. The
     * fixed table and supported range make time and space constant, with a builder keeping the output in
     * canonical order.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Including subtractive pairs lets one descending traversal implement the canonical choices at every
     * place.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start with an empty {@code result} .</li>
     *   <li>Scan {@code TOKENS} from the largest value to the smallest.</li>
     *   <li>While a token fits, append its symbol and reduce {@code num} .</li>
     *   <li>Return the built numeral after the token with value one.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>Each {@code RomanToken} groups a value with its output symbols.</li>
     *   <li>The {@code while} supports repeated tokens such as the three Ms in a valid thousands place.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: num = 944
     * Start: result empty, remaining = 944.
     * Emit CM at 900, leaving 44.
     * Emit XL at 40, leaving 4.
     * Emit IV at 4, leaving 0.
     * Output: "CMXLIV".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * For the supported range, the token order encodes the canonical thousands, hundreds, tens, and ones,
     * with 9 and 4 represented before their smaller constituents. The remaining value reaches zero at the
     * last token.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1) for values 1 through 3999, with a fixed table and bounded emissions.</li>
     *   <li><b>Auxiliary space.</b> O(1) for the fixed table and bounded builder. Output length is bounded
     *       in the supported range.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A place with zero contributes no tokens.</li>
     *   <li>Nonpositive values produce an empty string. Values above 3999 can produce more than three
     *       initial Ms.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Handles all six subtractive cases using the same loop as ordinary symbols.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The table is specific to this numeral convention. Outside the supported range the method does
     *       not validate canonical form and can grow output with the quotient by 1000.</li>
     * </ul>
     */
    public record Solution() {
        private static final RomanToken[] TOKENS = {
                new RomanToken(1000, "M"),
                new RomanToken(900, "CM"),
                new RomanToken(500, "D"),
                new RomanToken(400, "CD"),
                new RomanToken(100, "C"),
                new RomanToken(90, "XC"),
                new RomanToken(50, "L"),
                new RomanToken(40, "XL"),
                new RomanToken(10, "X"),
                new RomanToken(9, "IX"),
                new RomanToken(5, "V"),
                new RomanToken(4, "IV"),
                new RomanToken(1, "I")
        };

        public String intToRoman(int num) {
            StringBuilder result = new StringBuilder();
            for (RomanToken token : TOKENS) {
                while (num >= token.value()) {
                    result.append(token.symbol());
                    num -= token.value();
                }
            }
            return result.toString();
        }

        /**
         * Associates each Roman numeral token with its numeric value.
         *
         * @param value the value consumed when the token is emitted
         * @param symbol the token's Roman spelling
         */
        private record RomanToken(int value, String symbol) {
        }
    }

    /**
     * <h2>Approach: Direct Lookup by Decimal Place</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I split the integer into its thousands, hundreds, tens, and ones. Each digit indexes a table with
     * the canonical Roman fragment for that place, including an empty entry for zero. I concatenate the
     * four fragments from highest to lowest place. The number of lookups is fixed, so it takes constant
     * time and space for the supported range, trading explicit tables for very little control flow.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Each place's canonical fragment depends only on its local decimal digit.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Extract the thousands via integer division and the lower places with division and remainder.</li>
     *   <li>Index {@code THOUSANDS} , {@code HUNDREDS} , {@code TENS} , and {@code ONES} .</li>
     *   <li>Concatenate the fragments in order.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code num / 1000} is in zero through three for valid input.</li>
     *   <li>{@code num / 100 % 10} isolates the hundreds digit, and the tens and ones follow the same
     *       place extraction rule.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: num = 2049
     * Thousands 2 gives "MM". Hundreds 0 gives "".
     * Tens 4 gives "XL". Ones 9 gives "IX".
     * Output: "MMXLIX".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each table spells every digit in the canonical syntax for that place, and their descending
     * concatenation reflects the decimal decomposition of the input.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1) from four lookups and a bounded concatenation for inputs from 1 to 3999.</li>
     *   <li><b>Auxiliary space.</b> O(1) fixed table and concatenation overhead, with bounded output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Zero places vanish from the concatenation.</li>
     *   <li>Input zero returns an empty string. Larger inputs or negatives can result in an out-of-bounds
     *       table index.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Makes the mapping fast and explicit, with no iteration over tokens.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Requires maintaining four tables. Its thousands table enforces the supported range via array
     *       bounds instead of a dedicated check.</li>
     * </ul>
     */
    public record PlaceValueLookup() {
        private static final String[] THOUSANDS = {"", "M", "MM", "MMM"};
        private static final String[] HUNDREDS = {"", "C", "CC", "CCC", "CD", "D", "DC", "DCC", "DCCC", "CM"};
        private static final String[] TENS = {"", "X", "XX", "XXX", "XL", "L", "LX", "LXX", "LXXX", "XC"};
        private static final String[] ONES = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"};

        public String intToRoman(int num) {
            return THOUSANDS[num / 1000] + HUNDREDS[num / 100 % 10] + TENS[num / 10 % 10] + ONES[num % 10];
        }
    }

    /**
     * <h2>Approach: Roman Fragment Construction from Decimal Digits</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I handle the thousands by appending Ms, then reuse the same digit rule for the hundreds, tens, and
     * ones. For each lower place I pass its one, five, and ten symbols. Digits four and nine get their
     * subtractive forms, while the rest use an optional five and a count of ones. This is constant work
     * for the supported range and captures the Roman digit pattern without four lookup tables.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The lower places follow the same symbolic rule with different denominations.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Create {@code result} and emit the thousands.</li>
     *   <li>Extract the three lower digits and call {@code appendDigit()} with each place's symbols.</li>
     *   <li>In the helper handle nine and four explicitly, otherwise append an optional five and repeat
     *       the one symbol.</li>
     *   <li>Return the resulting string.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code digit % 5} counts the trailing ones when the digit is neither four nor nine.</li>
     *   <li>{@code result.repeat('M', num / 1000)} handles the thousands directly.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: num = 596
     * Start: builder empty, repeat M zero times.
     * Hundreds digit 5 appends D and zero Cs.
     * Tens digit 9 appends XC.
     * Ones digit 6 appends V and one I.
     * Output: "DXCVI".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each branch constructs the canonical fragment for its digit. Combining the independently constructed
     * fragments from larger to smaller places gives the standard numeral.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1) for the bounded range 1 through 3999.</li>
     *   <li><b>Auxiliary space.</b> O(1) for the bounded builder, with bounded output length.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Zero places append zero repetitions.</li>
     *   <li>There is no range validation. Negative repetition counts can throw
     *       {@code IllegalArgumentException} , and large positives can emit surplus Ms.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Shares one rule across all lower places and avoids precomputed numeral tables.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Uses {@code StringBuilder.repeat()} , added in Java 21, so this executable approach requires
     *       Java 21 or later. The lookup version can run on Java 17.</li>
     * </ul>
     */
    public record DigitByDigit() {
        private static void appendDigit(StringBuilder result, int digit, char one, char five, char ten) {
            if (digit == 9) {
                result.append(one).append(ten);
            } else if (digit == 4) {
                result.append(one).append(five);
            } else {
                if (digit >= 5) {
                    result.append(five);
                }
                result.repeat(one, digit % 5);
            }
        }

        public String intToRoman(int num) {
            StringBuilder result = new StringBuilder();
            result.repeat('M', num / 1000);
            appendDigit(result, num / 100 % 10, 'C', 'D', 'M');
            appendDigit(result, num / 10 % 10, 'X', 'L', 'C');
            appendDigit(result, num % 10, 'I', 'V', 'X');
            return result.toString();
        }
    }
}
