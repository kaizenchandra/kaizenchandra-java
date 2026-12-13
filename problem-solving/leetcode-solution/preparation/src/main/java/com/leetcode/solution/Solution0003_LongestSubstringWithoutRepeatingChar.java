package com.leetcode.solution;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0003;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * LeetCode 3. Longest Substring Without Repeating Characters. Finds the longest contiguous
 * substring with unique Java UTF-16 code units. Each approach returns a length.
 *
 * <p><a href="https://leetcode.com/problems/longest-substring-without-repeating-characters/">LeetCode problem</a></p>
 */
public class Solution0003_LongestSubstringWithoutRepeatingChar {
    private static final int CHAR_RANGE = Character.MAX_VALUE + 1;

    /**
     * Finds a longest unique substring by removing characters from the left until the next
     * character can enter.
     *
     * <h2>Approach: Sliding Window With a Boolean Membership Table</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I keep a window ending immediately before the next character and use a boolean table to tell
     * me which characters it contains. If the next character is already present, I evict from the
     * left in order, clearing each evicted character's slot. As soon as the previous copy is gone,
     * I can append the new copy and score this window. Both endpoints only move forward, so the
     * total number of evictions is linear. The fixed-size table gives direct lookups and allocates
     * space for the full Java character range on every call.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Only the pending character can create a duplicate because the current window is already
     * unique.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate an all-false {@code seen} table and start {@code left} and {@code bestLength}
     *       at zero.</li>
     *   <li>Read each {@code c} at {@code right}. Clear and advance across leftmost characters
     *       while {@code seen[c]} is true.</li>
     *   <li>Set {@code seen[c]} and update the best length using the inclusive endpoints.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code seen[s.charAt(left++)] = false} evicts exactly one character before the next
     *       membership test.</li>
     *   <li>{@code right - left + 1} scores the window after the new character enters.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input s = "abcb"
     * Initially left = 0, bestLength = 0, seen is empty.
     * right = 0,1,2 inserts a,b,c. bestLength = 3.
     * right = 3 reads b. Evict a, then b. left = 2.
     * Insert b. Window "cb" has length 2.
     * Output 3.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The first permissible left boundary is just after the old copy if it was present. The
     * repaired window is therefore the longest unique suffix at this right index.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n + A) for n code units and a table of size A = 65,536.
     *       Each position enters and leaves at most once.</li>
     *   <li><b>Auxiliary space complexity</b> is O(A) for the boolean table.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty string returns zero after allocating the table.</li>
     *   <li>A string of one repeated code unit yields one.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Direct indexing avoids boxing and hash lookups during the scan.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The table initializes all A entries even for short inputs. A supplementary Unicode
     *       character occupies two Java code units.</li>
     * </ul>
     */
    public record BooleanArray() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            boolean[] seen = new boolean[CHAR_RANGE];

            int bestLength = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                while (seen[c]) {
                    seen[s.charAt(left++)] = false;
                }

                seen[c] = true;
                bestLength = Math.max(bestLength, right - left + 1);
            }

            return bestLength;
        }
    }

    /**
     * Finds a longest unique substring by jumping over the previous position of a repeated
     * character.
     *
     * <h2>Approach: Sliding Window With Direct Last-Seen Indices</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I store where each Java character most recently appeared. For each new position, the old
     * occurrence tells me how far the left boundary must move. I take the maximum of that boundary
     * and the current one because a previous occurrence may already be outside the window. Storing
     * the position plus one gives zero a useful meaning for unseen characters and lets me use the
     * stored value directly as the next start. The scan is linear after allocating the fixed-size
     * index table, and each duplicate takes one update.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The only conflicting position is the latest occurrence of the character being appended.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate zero-filled {@code lastSeen} and initialize {@code left} and
     *       {@code bestLength} to zero.</li>
     *   <li>For each {@code right}, raise {@code left} to at least the saved
     *       {@code lastSeen[c]}.</li>
     *   <li>Write {@code right + 1} into that slot and score the repaired window.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code Math.max(left, lastSeen[c])} preserves a stricter boundary established by
     *       another character.</li>
     *   <li>The write occurs after the read, so the current position cannot conflict with
     *       itself.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input s = "abba"
     * Initially all lastSeen entries, left and bestLength are zero.
     * At a then b, store 1 then 2. bestLength = 2.
     * At the second b use lastSeen[b] = 2. left = 2, store 3.
     * At the final a use lastSeen[a] = 1. left stays 2, store 4.
     * Output 2.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The maximum of the old boundary and the previous index plus one excludes every duplicate
     * while keeping the largest valid suffix.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n + A) for n code units and A = 65,536 table entries.</li>
     *   <li><b>Auxiliary space complexity</b> is O(A) for the integer table.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input yields zero. Repeats outside the window leave {@code left} unchanged.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>A repeated character always requires a constant number of array operations, even when
     *       the boundary jumps far.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The integer table costs more space than the boolean table. Both index UTF-16
     *       units.</li>
     * </ul>
     */
    public record IntegerArray() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            int[] lastSeen = new int[CHAR_RANGE];

            int bestLength = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                left = Math.max(left, lastSeen[c]);
                lastSeen[c] = right + 1;

                bestLength = Math.max(bestLength, right - left + 1);
            }

            return bestLength;
        }
    }

    /**
     * Uses a hash set to keep only the characters in the current unique window.
     *
     * <h2>Approach: Sliding Window With a Hash Set</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I use a set because the scan only needs to know which characters belong to the window. When I
     * encounter a repeat, I remove the oldest characters until its prior copy has left. Then I
     * insert the current character and update the maximum length. A position can enter and leave
     * only once, so the while loop is linear in total under ordinary hash behavior. The set grows
     * with the window, which is useful for small inputs, and Java boxes the keys.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Keeping only active membership makes duplicates outside the window irrelevant.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize an empty {@code seen} set with {@code left = 0} and
     *       {@code bestLength = 0}.</li>
     *   <li>For each right endpoint, remove leftmost characters while
     *       {@code seen.contains(c)}.</li>
     *   <li>Insert {@code c}, score the current window, and return the best length after the
     *       scan.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code seen.remove(s.charAt(left++))} updates membership and window boundaries
     *       together.</li>
     *   <li>{@code seen.add(c)} is reached only when no earlier occurrence remains active.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input s = "cabac"
     * Initially seen = {}, left = 0, bestLength = 0.
     * Read c,a,b. seen = {a,b,c}, bestLength = 3.
     * Read a. Remove c then a, left = 2. Reinsert a.
     * Read c. No eviction. Window "bac" has length 3.
     * Output 3.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * After each insertion the set equals the distinct characters between the endpoints. The
     * eviction loop stops at the first valid start for this end, which gives the longest suffix.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n) expected and amortized for n code units. The two
     *       endpoints advance at most n times each.</li>
     *   <li><b>Auxiliary space complexity</b> is O(min(n, A)) where A = 65,536. Set storage tracks
     *       the largest window.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input returns zero. All distinct input grows the set without any removals.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids initializing a full alphabet table on short strings.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Uses boxed keys and hash-table storage. The map variant can jump over repeats in one
     *       update. Character identity uses UTF-16 units.</li>
     * </ul>
     */
    public record SetSolution() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            Set<Character> seen = new HashSet<>();

            int bestLength = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                while (seen.contains(c)) {
                    seen.remove(s.charAt(left++));
                }

                seen.add(c);
                bestLength = Math.max(bestLength, right - left + 1);
            }

            return bestLength;
        }
    }

    /**
     * Keeps the last position of each encountered character and jumps to the next valid boundary on
     * a repeat.
     *
     * <h2>Approach: Sliding Window With a Last-Seen Hash Map</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I store each character's most recent index plus one in a map. When I read a character, the
     * same map operation writes the new offset and gives me the old offset. I raise the left edge
     * only if that offset is more restrictive than the current start. Then I can measure the
     * largest valid suffix at this position. This takes one expected constant-time map update per
     * character and stores only the encountered alphabet, including characters that have left the
     * window.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The most recent conflicting occurrence determines the minimum legal boundary, and stale
     * entries can be ignored by comparing indices.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start with an empty {@code lastSeen} map and zero {@code left} and
     *       {@code bestLength}.</li>
     *   <li>At each {@code right}, put {@code right + 1} and retrieve {@code previous}.</li>
     *   <li>When {@code previous != null}, update the boundary with
     *       {@code Math.max(left, previous)}.</li>
     *   <li>Measure the new suffix and return the maximum.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code lastSeen.put(c, right + 1)} combines the lookup with replacement.</li>
     *   <li>{@code previous == null} means the character has never appeared in the input
     *       prefix.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input s = "abba"
     * Initially map = {}, left = 0, bestLength = 0.
     * First a,b write {a=1,b=2}. bestLength = 2.
     * Next b returns 2 and writes 3. left = 2.
     * Final a returns 1 and writes 4. left stays 2.
     * Output 2.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Moving past the latest occurrence removes all conflicts involving the new character.
     * Preserving an existing later boundary also maintains uniqueness among the older characters.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n) expected and amortized for n UTF-16 code units.</li>
     *   <li><b>Auxiliary space complexity</b> is O(min(n, A)) for A = 65,536 possible keys.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input returns zero. A repeat preceding the window changes the map only.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Provides the jump strategy without allocating a full last-seen array up front.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Unlike the active-window set, the map retains all encountered characters. Boxed keys
     *       and positions increase storage overhead, and the unit of comparison is a Java
     *       {@code char}.</li>
     * </ul>
     */
    public record MapSolution() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            Map<Character, Integer> lastSeen = new HashMap<>();

            int bestLength = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                Integer previous = lastSeen.put(c, right + 1);

                if (previous != null) {
                    left = Math.max(left, previous);
                }

                bestLength = Math.max(bestLength, right - left + 1);
            }

            return bestLength;
        }
    }

    /**
     * Tests the longest unique substring that begins at each possible start index.
     *
     * <h2>Approach: Start-by-Start Expansion With a Hash Set</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I take each start index in turn and reset a set. I extend the end index while I can add a new
     * character. When the set rejects a duplicate, I already have the longest valid substring for
     * that start, since extending farther can only keep the duplicate. I compare that length with
     * my global best. This is a useful baseline because each start is independent, but it rechecks
     * many of the same characters when the input contains long unique runs.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * For a fixed start, uniqueness holds up to the first repeated character and fails for all
     * longer prefixes.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Set {@code bestLength} to zero.</li>
     *   <li>For each {@code start}, create a fresh set and put {@code end} at {@code start}.</li>
     *   <li>Advance while the end is in bounds and the next insertion succeeds.</li>
     *   <li>Compare {@code end - start} with the global best and try the next start.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code seen.add(s.charAt(end))} checks uniqueness and inserts on success.</li>
     *   <li>{@code end} is exclusive, so the repeated character is omitted from the length.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input s = "aba"
     * Initially bestLength = 0.
     * start = 0 inserts a,b. The next a fails, end = 2, bestLength = 2.
     * start = 1 inserts b,a and reaches end = 3, length = 2.
     * start = 2 inserts a and reaches end = 3, length = 1.
     * Output 2.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every unique substring is bounded by the maximal valid substring at its start, and the code
     * visits every start.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n(1 + min(n, A))) expected for n code units and alphabet
     *       size A = 65,536. All-equal input takes Theta(n).</li>
     *   <li><b>Auxiliary space complexity</b> is O(min(n, A)) peak live storage for one set, with
     *       fresh allocations per start.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input takes no iterations. All-equal nonempty input returns one.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>The early repeat check avoids enumerating extensions already known to be invalid.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Rebuilds sets and repeats work between starts. Sliding windows reuse that work. The set
     *       checks UTF-16 units.</li>
     * </ul>
     */
    public record BruteForce() implements LeetcodeProblem0003 {
        @Override
        public int lengthOfLongestSubstring(String s) {
            int bestLength = 0;
            for (int start = 0; start < s.length(); start++) {
                Set<Character> seen = new HashSet<>();
                int end = start;
                while (end < s.length() && seen.add(s.charAt(end))) {
                    end++;
                }
                bestLength = Math.max(bestLength, end - start);
            }
            return bestLength;
        }
    }
}
