package com.kaizenchandra.leetcode.solution.medium;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0005;

/**
 * LeetCode 5. Longest Palindromic Substring.
 * Finds a longest palindromic substring. Manacher and its legacy alias accept an empty string.
 *
 * @see <a href="https://leetcode.com/problems/longest-palindromic-substring/description/">LeetCode problem</a>
 */
public class Solution0005 {

    /**
     * <h2>Approach: Length-Pruned Exhaustive Substring Search</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I start with the first character as a known palindrome and try substrings that can beat it. For each
     * left endpoint I begin with a length one greater than the current best. I verify candidates by
     * comparing their outer characters, stopping a check as soon as a pair differs. I only slice the
     * string once, after locating the winner. This keeps auxiliary space constant, but repeated character
     * comparisons can make the scan cubic.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Candidates at or below the best length cannot improve the answer, so their contents do not need to
     * be checked.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize the best to the first single character.</li>
     *   <li>For each {@code left} , start {@code right} at {@code left + bestLength} and grow it.</li>
     *   <li>Use {@code isPalindrome()} on each candidate, and update the saved range on success.</li>
     *   <li>Extract the saved substring once.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code isPalindrome()} compares inward until a mismatch or meeting point.</li>
     *   <li>The inner loop's starting position uses the best length at entry. Subsequent right endpoints
     *       are longer than any candidate just accepted for that left endpoint.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "abac"
     * Start: bestStart = 0, bestLength = 1.
     * left = 0: "ab" fails, "aba" passes and updates length to 3, "abac" fails.
     * Later left endpoints cannot start a candidate longer than 3.
     * Output: "aba".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every skipped candidate is already too short. Every longer candidate is checked exactly by its
     * symmetric character pairs, so the best update preserves a longest verified palindrome.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(n³) worst case for n code units, with up to O(n²) candidates and O(n) checks
     *       per candidate. Pruning can leave a single O(n²) pass of comparisons on an all-equal string.</li>
     *   <li><b>Auxiliary space.</b> O(1). The returned substring can take up to O(p) space and copy time
     *       for length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>One character is returned directly via the substring call.</li>
     *   <li>Empty input fails because the saved range has length one.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Provides a simple baseline and allocates no candidate substrings during the search.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Rechecks inner spans that the DP and center-based approaches can reuse. The bounds and
     *       comparisons are in UTF-16 units.</li>
     * </ul>
     */
    public record BruteForce() implements LeetcodeProblem0005 {
        private static boolean isPalindrome(String s, int left, int right) {
            while (left < right) {
                if (s.charAt(left) != s.charAt(right)) {
                    return false;
                }
                left++;
                right--;
            }
            return true;
        }

        @Override
        public String longestPalindrome(String s) {
            int bestStart = 0;
            int bestLength = 1;
            for (int left = 0; left < s.length(); left++) {
                for (int right = left + bestLength; right < s.length(); right++) {
                    if (isPalindrome(s, left, right)) {
                        bestStart = left;
                        bestLength = right - left + 1;
                    }
                }
            }
            return s.substring(bestStart, bestStart + bestLength);
        }
    }

    /**
     * <h2>Approach: Bottom-Up Interval Dynamic Programming</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I store a boolean for each inclusive substring interval. A candidate is a palindrome if the
     * endpoints match and the inside is a palindrome, with one- and two-character ranges handled directly.
     * I fill rows from right to left so the inner interval already exists when I need it. Each cell takes
     * constant work, giving quadratic time and space. The table avoids repeated checks, and the method
     * keeps just a start and length to produce the final substring. I use inclusive indices so the
     * interior is exactly one position in from each end. When the endpoints differ, I can reject the
     * entire interval immediately. With a match, the table already contains the one interior decision I
     * need. Strict updates also make the returned range deterministic when multiple palindromes tie.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Removing a matching pair from the ends reduces a palindrome test to a strictly smaller interior.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate {@code palindrome} and save the first character as the initial best.</li>
     *   <li>Iterate {@code left} backwards and {@code right} from {@code left} to the end.</li>
     *   <li>Set each entry using endpoint equality and the base case or table lookup.</li>
     *   <li>Track only strict length improvements and return the saved substring.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code candidateLength <= 2} short-circuits the table access for base cases.</li>
     *   <li>{@code palindrome[left + 1][right - 1]} belongs to a row completed earlier.</li>
     *   <li>{@code bestStart} may keep the rightmost of equally long maxima discovered by the scan.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "baba"
     * Start: all table cells false, bestStart = 0, bestLength = 1.
     * left = 3 and 2: singletons true, "ba" false.
     * left = 1: "ab" false, "aba" true using cell [2][2]. Save (1,3).
     * left = 0: "bab" is true using cell [1][1], but ties the best.
     * Output: "aba".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The base cases follow directly from endpoint equality. For longer intervals the recurrence is
     * equivalent to palindrome symmetry, and the iteration fills every dependency before its use.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(n²) for n UTF-16 units and the table initialization and traversal.</li>
     *   <li><b>Auxiliary space.</b> O(n²) for the table. Output may occupy O(p) for palindrome length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A one-character string needs one cell.</li>
     *   <li>An empty string still requests a length-one substring and fails.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Provides an explicit recurrence and constant-time access to each already-computed inner
     *       result.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Allocates a full square table, including cells below the diagonal that are never used. Center
     *       expansion uses constant working space.</li>
     * </ul>
     */
    public record DynamicProg() implements LeetcodeProblem0005 {
        @Override
        public String longestPalindrome(String s) {
            int length = s.length();
            boolean[][] palindrome = new boolean[length][length];
            int bestStart = 0;
            int bestLength = 1;

            // Process larger left endpoints first so inner intervals are already known.
            for (int left = length - 1; left >= 0; left--) {
                for (int right = left; right < length; right++) {
                    int candidateLength = right - left + 1;
                    palindrome[left][right] = s.charAt(left) == s.charAt(right)
                            && (candidateLength <= 2 || palindrome[left + 1][right - 1]);
                    if (palindrome[left][right] && candidateLength > bestLength) {
                        bestStart = left;
                        bestLength = candidateLength;
                    }
                }
            }
            return s.substring(bestStart, bestStart + bestLength);
        }
    }

    /**
     * <h2>Approach: Odd and Even Center Expansion</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * Every palindrome grows out from either a single character or a gap. I test both centers at each
     * position and compare symmetric characters until I hit a mismatch or an edge. I keep the longer
     * expansion and update the overall best only when it improves the answer. This gets rid of the
     * interval table and uses constant working space. A repetitive string can still cause quadratic time
     * because neighboring centers revisit many of the same characters.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The first mismatch blocks all larger palindromes sharing that center.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code bestStart} and {@code bestLength} to the first singleton.</li>
     *   <li>Call {@code expand(s, center, center)} and {@code expand(s, center, center + 1)} at every
     *       center.</li>
     *   <li>Take the larger length, convert it to a start index on improvement, and return the saved
     *       substring.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code expand()} leaves its cursors just outside the matched span and returns
     *       {@code right - left - 1} .</li>
     *   <li>{@code center - (length - 1) / 2} maps both parity cases to the left endpoint using integer
     *       division.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "abba"
     * Start: bestStart = 0, bestLength = 1.
     * center = 0: odd gives 1, even gives 0.
     * center = 1: odd gives 1, even expands through "bb" and "abba" to length 4. Save (0,4).
     * Centers 2 and 3 do not improve length 4.
     * Output: "abba".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each palindrome has exactly one center of one of the two kinds tested. The maximal expansion at that
     * center contains it, so taking the longest expansion gives an optimal substring.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(n²) worst case for n UTF-16 units, attained on all-equal input. O(n) when
     *       expansions fail after constant work at each center.</li>
     *   <li><b>Auxiliary space.</b> O(1). Output may occupy O(p) for palindrome length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A final even center has an out-of-range right endpoint, so its length is zero.</li>
     *   <li>Empty input fails on the saved length-one substring.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Tests both parities without a transformed string or an interval table.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Overlapping expansions may repeat work. Manacher's approach retains radii so it can reuse
     *       symmetry across centers.</li>
     * </ul>
     */
    public record ExpandAroundCenter() implements LeetcodeProblem0005 {
        private static int expand(String s, int left, int right) {
            while (left >= 0 && right < s.length() && s.charAt(left) == s.charAt(right)) {
                left--;
                right++;
            }
            return right - left - 1;
        }

        @Override
        public String longestPalindrome(String s) {
            int bestStart = 0;
            int bestLength = 1;

            for (int center = 0; center < s.length(); center++) {
                int oddLength = expand(s, center, center);
                int evenLength = expand(s, center, center + 1);
                int length = Math.max(oddLength, evenLength);
                if (length > bestLength) {
                    bestStart = center - (length - 1) / 2;
                    bestLength = length;
                }
            }
            return s.substring(bestStart, bestStart + bestLength);
        }
    }

    /**
     * <h2>Approach: Manacher's Algorithm with Virtual Separators</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I treat gaps as virtual separator positions so even and odd palindromes can share one expansion
     * rule. For each position I track its radius, along with the center and right edge of the palindrome
     * that reaches farthest right. If I'm inside that edge, the mirrored radius tells me how much is
     * already known. I clip it at the edge, then try to expand farther if needed. The boundary can only
     * move right, so the total number of successful comparisons beyond known coverage is linear. I store
     * linear-size radii and convert the winning virtual center and radius back to a substring. When the
     * mirrored palindrome is entirely inside the known boundary, symmetry also explains where its first
     * mismatch occurs. If it reaches the boundary, I only inherit the part that fits and test unfamiliar
     * characters. One transformed radius serves as the answer length in the original string.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A palindrome guarantees symmetry inside its boundary. Mirroring a known center supplies the part of
     * the new radius that lies inside that boundary.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate {@code radii} for positions zero through twice the input length, with characters on
     *       odd positions.</li>
     *   <li>Seed each radius from its mirror if {@code index < rightBoundary} .</li>
     *   <li>Expand using virtual bounds and parity, save the radius, and update the rightmost palindrome
     *       on extension.</li>
     *   <li>Track the longest radius and map it back to the original string.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code Math.min(radii[mirror], rightBoundary - index)} prevents relying on symmetry outside
     *       the established span.</li>
     *   <li>Matching even virtual indices represent two separators, and odd indices use
     *       {@code s.charAt(left / 2)} and the opposite character.</li>
     *   <li>{@code bestLength} is both the virtual radius and the number of original characters in the
     *       winner.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "abba". Virtual sequence: # a # b # b # a #
     * Start: center = rightBoundary = bestCenter = bestLength = 0.
     * index  0  1  2  3  4  5  6  7  8
     * radius 0  1  0  1  4  1  0  1  0
     * At index 4, expansion reaches boundary 8. Save bestCenter = 4, bestLength = 4.
     * At index 5, mirror 3 seeds radius 1. The next character comparison fails.
     * Output: start = (4 - 4) / 2 = 0, substring "abba".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * A mirror that ends before the right boundary gives an exact internal radius. When the mirror reaches
     * the boundary, expansion checks the unknown portion. The largest recorded radius therefore describes
     * a longest palindrome.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n) for n UTF-16 units. Each successful extension beyond the known boundary
     *       advances it, with only constant failed-check work per center.</li>
     *   <li><b>Auxiliary space.</b> O(1 + n) for radii. Output may occupy O(p) for palindrome length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input creates one separator position and returns the empty string.</li>
     *   <li>A strict longest-radius update keeps the first winning center on ties.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Linear running time handles inputs where center expansion repeatedly scans long palindromes.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Requires transformed index arithmetic and a radii table. Extremely large strings can overflow
     *       {@code 2 * s.length() + 1} .</li>
     * </ul>
     */
    public record Manacher() implements LeetcodeProblem0005 {
        @Override
        public String longestPalindrome(String s) {
            // Even indices act as separators, including the two ends.
            int[] radii = new int[2 * s.length() + 1];
            int center = 0;
            int rightBoundary = 0;
            int bestCenter = 0;
            int bestLength = 0;

            for (int index = 0; index < radii.length; index++) {
                int radius = 0;
                if (index < rightBoundary) {
                    int mirror = center - (index - center);
                    radius = Math.min(radii[mirror], rightBoundary - index);
                }

                int left = index - radius - 1;
                int right = index + radius + 1;
                while (left >= 0 && right < radii.length
                        && (left % 2 == 0 || s.charAt(left / 2) == s.charAt(right / 2))) {
                    radius++;
                    left--;
                    right++;
                }
                radii[index] = radius;

                if (index + radius > rightBoundary) {
                    center = index;
                    rightBoundary = index + radius;
                }
                if (radius > bestLength) {
                    bestCenter = index;
                    bestLength = radius;
                }
            }

            int bestStart = (bestCenter - bestLength) / 2;
            return s.substring(bestStart, bestStart + bestLength);
        }
    }

    /**
     * <h2>Approach: Manacher's Algorithm via Compatibility Entry Point</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I keep this original entry point for callers and forward the input to the shared Manacher
     * implementation. The delegate represents gaps as virtual separators and uses the mirrored radius
     * inside the current rightmost palindrome to avoid repeated comparisons. It verifies any unknown
     * extension and returns the substring associated with the largest radius. The delegate uses linear
     * time and space. Its state belongs to the individual call, so reusing the same delegate does not
     * share scan state.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The wrapper relies on symmetry reuse in {@link Manacher} and centralizes the palindrome algorithm in
     * one implementation.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Reuse the static {@code MANACHER} instance.</li>
     *   <li>Forward {@code s} to its {@code longestPalindrome()} method.</li>
     *   <li>Return the delegate's result directly.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code MANACHER} is a stateless record instance.</li>
     *   <li>This entry point creates no candidate substrings, radii array, or pointers of its own.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "aba"
     * Wrapper forwards s. Delegate starts with zero bounds and best length.
     * Virtual indices 0 through 6 have radii [0, 1, 0, 3, 0, 1, 0].
     * At center 3, the delegate saves radius 3 and maps it to start 0.
     * Output: the wrapper returns "aba".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Forwarding passes the original input unchanged. The delegate expands each center to its exact
     * radius, using verified mirror information only within the known boundary.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n) for n UTF-16 units through the delegate.</li>
     *   <li><b>Auxiliary space.</b> O(1 + n) for the delegate's radii and constant wrapper overhead.
     *       Output may occupy O(p) for palindrome length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>The delegate returns an empty string for empty input.</li>
     *   <li>Null input fails when the delegate evaluates its length.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Maintains the legacy call path with a single implementation of Manacher's algorithm.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Has the delegate's linear allocation and the same transformed-length overflow limit. Direct
     *       callers can use {@link Manacher} .</li>
     * </ul>
     */
    public record MarcherAlgo() implements LeetcodeProblem0005 {
        private static final Manacher MANACHER = new Manacher();

        @Override
        public String longestPalindrome(String s) {
            return MANACHER.longestPalindrome(s);
        }
    }
}
