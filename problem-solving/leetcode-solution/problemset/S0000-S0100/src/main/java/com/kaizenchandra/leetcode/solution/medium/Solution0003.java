package com.kaizenchandra.leetcode.solution.medium;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0003;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * LeetCode 3. Longest Substring Without Repeating Characters.
 * Finds the length of the longest contiguous span of unique characters.
 *
 * @see <a href="https://leetcode.com/problems/longest-substring-without-repeating-characters/description/">LeetCode problem</a>
 */
public class Solution0003 {

    private static final int CHAR_RANGE = Character.MAX_VALUE + 1;

    /**
     * <h2>Approach: Sliding Window with Direct-Address Membership</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I scan for the longest contiguous span with unique characters. A boolean array records exactly which
     * UTF-16 code units are inside the current window. When the new unit is already present, I advance the
     * left boundary and clear entries until the duplicate is gone. Each index enters and leaves the window
     * at most once, so the scan is linear. The trade-off is allocating a slot for every possible Java char
     * even for a short input.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Only the newly arriving code unit can make an otherwise unique window invalid.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate {@code seen} and initialize {@code left} and {@code maxLen} to zero.</li>
     *   <li>For each {@code right} , clear entries at the left edge while {@code seen[c]} is true.</li>
     *   <li>Mark {@code c} and update the maximum with the repaired window length.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code CHAR_RANGE} covers all 65,536 Java {@code char} values.</li>
     *   <li>{@code seen[s.charAt(left++)] = false} removes the current leftmost unit and advances the
     *       boundary.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "abcb"
     * Start: left = 0, seen empty, maxLen = 0.
     * right = 0, 1, 2: add a, b, c. maxLen = 3.
     * right = 3: remove a, then b. left = 2.
     * Add b. Window "cb" has length 2.
     * Output: 3.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * After each insertion the window contains no repeats. Since shrinking stops as soon as the old
     * occurrence leaves, this is the longest valid window that ends at the current right index.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(n + A), including initialization of A slots, for n UTF-16 code units and A =
     *       65,536.</li>
     *   <li><b>Auxiliary space.</b> O(A) for membership and constant scalar output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty string returns zero after allocation. A run of one repeated unit keeps a window of
     *       length one.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses direct lookup with no boxing and a deterministic bound on scan work.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The integer-array version can jump over an entire invalid prefix.</li>
     *   <li>A supplementary Unicode character occupies two units. The result measures units.</li>
     * </ul>
     */
    public record BooleanArray() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            boolean[] seen = new boolean[CHAR_RANGE];

            int maxLen = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                while (seen[c]) {
                    seen[s.charAt(left++)] = false;
                }

                seen[c] = true;
                maxLen = Math.max(maxLen, right - left + 1);
            }

            return maxLen;
        }
    }

    /**
     * <h2>Approach: Sliding Window with Direct-Address Last Positions</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I keep the last position of each UTF-16 unit so I can repair the window in one step. The table
     * stores positions plus one, which makes zero mean unseen. At each character I take the maximum of the
     * existing boundary and the stored position. This discards the previous occurrence when needed and
     * prevents an older occurrence from reopening a discarded prefix. The scan is linear after allocating
     * the fixed-size integer table.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A repeat at position p only requires moving the window start to at least p + 1.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate the zero-initialized {@code lastSeen} table and start with {@code left = 0} and
     *       {@code maxLen = 0} .</li>
     *   <li>Update {@code left} from the old table entry, then write {@code right + 1} .</li>
     *   <li>Record the longest window ending at the current index and return the overall maximum.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code Math.max(left, lastSeen[c])} handles both unseen and out-of-window occurrences.</li>
     *   <li>{@code right - left + 1} is measured after the boundary update.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "abba"
     * Start: left = 0, table all zeros, maxLen = 0.
     * right = 0 (a): store 1, maxLen = 1. right = 1 (b): store 2, maxLen = 2.
     * right = 2 (b): jump left to 2, store 3.
     * right = 3 (a): old entry 1 stays behind left. Store 4, window "ba".
     * Output: 2.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The old occurrence of the new unit is the only possible conflict. The maximum moves past it when it
     * is inside the window and preserves the current longest valid suffix otherwise.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(n + A) for n UTF-16 units and A = 65,536 initialized slots.</li>
     *   <li><b>Auxiliary space.</b> O(A) integers, with constant output space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Returns zero for an empty input. A repeated unit outside the window leaves {@code left}
     *       unchanged.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>A repeat takes one indexed boundary update even when it invalidates many preceding units.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Allocates more primitive storage than the boolean table.</li>
     *   <li>Java {@code char} indexing measures UTF-16 units, including separate surrogates.</li>
     * </ul>
     */
    public record IntegerArray() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            int[] lastSeen = new int[CHAR_RANGE];

            int maxLen = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                left = Math.max(left, lastSeen[c]);
                lastSeen[c] = right + 1;

                maxLen = Math.max(maxLen, right - left + 1);
            }

            return maxLen;
        }
    }

    /**
     * <h2>Approach: Sliding Window with Hash-Set Membership</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I track the current window in a hash set. Each character is admitted only after I remove enough
     * characters from the left to clear its earlier occurrence. I update the maximum when the resulting
     * window is valid. This gives expected linear time because both boundaries advance at most the string
     * length. The set grows with the current span, which can save memory compared with allocating a full
     * UTF-16 table for a small input.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A set can represent the current window because every admitted code unit is unique within it.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start with an empty {@code seen} set and zero boundaries and maximum.</li>
     *   <li>For each {@code c} at {@code right} , remove the leftmost code units while the set already
     *       contains {@code c} .</li>
     *   <li>Insert {@code c} , record the window length, and continue.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code seen.contains(c)} is checked after every eviction because the old copy may be inside
     *       the window.</li>
     *   <li>{@code left++} makes each removed position permanently leave the candidate span.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "pwwk"
     * Start: seen = {}, left = 0, maxLen = 0.
     * p, w: seen = {p,w}, maxLen = 2.
     * Next w: remove p, then w. left = 2. Reinsert w.
     * k: seen = {w,k}, length = 2.
     * Output: 2.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * After evictions the set matches the window and the first index that yields a unique suffix has been
     * reached. Taking the maximum over all endpoints covers an optimal substring.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> Expected O(1 + n) for n UTF-16 units, with amortized window operations and
     *       expected constant-time hashing.</li>
     *   <li><b>Auxiliary space.</b> O(1 + w) for maximum window length w. Output is a scalar.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Returns zero for empty input. An all-distinct string retains every unit until the end.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Storage follows the largest live window, with no full-alphabet initialization.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Individual iterations can perform several removals. Hashing and boxing add overhead.</li>
     *   <li>The result measures UTF-16 units.</li>
     * </ul>
     */
    public record SetSolution() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            Set<Character> seen = new HashSet<>();

            int maxLen = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                while (seen.contains(c)) {
                    seen.remove(s.charAt(left++));
                }

                seen.add(c);
                maxLen = Math.max(maxLen, right - left + 1);
            }

            return maxLen;
        }
    }

    /**
     * <h2>Approach: Sliding Window with Hashed Last Positions</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I store the most recent position of each UTF-16 unit in a map. Inserting the current position gives
     * me the previous one in the same call. If the old position is still in the window, I jump past it,
     * and I use a maximum to make sure the boundary never moves backwards. This keeps expected linear time
     * with one update per unit. The map retains distinct units seen throughout the scan.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A latest-position map supplies the one fact needed to repair a new duplicate, even when the
     * duplicate is far from the left edge.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code lastSeen} and set {@code left} and {@code maxLen} to zero.</li>
     *   <li>Insert the one-past index for the arriving unit and capture the old one.</li>
     *   <li>On a prior occurrence, advance {@code left} as needed, then compare the window length with the
     *       best.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code lastSeen.put(c, right + 1)} returns {@code null} on first occurrence.</li>
     *   <li>{@code Math.max(left, previous)} prevents a stale position from causing the window to grow
     *       backwards.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "abba"
     * Start: map empty, left = 0, maxLen = 0.
     * a then b: store a = 1, b = 2. maxLen = 2.
     * Next b: replace b with 3, previous = 2, left = 2.
     * Next a: replace a with 4, previous = 1, left stays 2.
     * Output: 2.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The latest prior occurrence bounds all earlier copies of that code unit. Excluding it, if necessary,
     * restores the longest valid suffix of the processed prefix.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> Expected O(1 + n) for n UTF-16 units under constant-time hash operations.</li>
     *   <li><b>Auxiliary space.</b> O(1 + u) for u distinct seen units. Output is a scalar.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input returns zero. A stale entry before the boundary can remain in the map safely.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Jumps over invalid prefixes and allocates entries only for units that occur.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Can retain more entries than the live-window set and boxes both keys and positions.</li>
     *   <li>The result measures UTF-16 units.</li>
     * </ul>
     */
    public record MapSolution() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            Map<Character, Integer> lastSeen = new HashMap<>();

            int maxLen = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                Integer previous = lastSeen.put(c, right + 1);

                if (previous != null) {
                    left = Math.max(left, previous);
                }

                maxLen = Math.max(maxLen, right - left + 1);
            }

            return maxLen;
        }
    }
}