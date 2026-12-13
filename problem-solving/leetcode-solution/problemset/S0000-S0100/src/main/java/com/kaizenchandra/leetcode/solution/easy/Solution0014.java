package com.kaizenchandra.leetcode.solution.easy;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * LeetCode 14. Longest Common Prefix.
 * Finds the longest prefix shared by all input strings.
 *
 * @see <a href="https://leetcode.com/problems/longest-common-prefix/description/">LeetCode problem</a>
 */
public class Solution0014 {

    private static int commonPrefixLength(String first, String second, int limit) {
        int length = 0;
        while (length < limit && first.charAt(length) == second.charAt(length)) {
            length++;
        }
        return length;
    }

    /**
     * <h2>Approach: Incremental Prefix Shrinking</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I use the first string as a reference and initially allow its entire length. For each later string I
     * compare from the front, stopping at the shorter of that string and the current bound. A mismatch
     * shrinks the bound for every remaining comparison. Once the bound reaches zero I can stop. I keep
     * only a length and create the final substring once, so the scan uses constant working space and time
     * bounded by the input scanned.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Adding another string can shorten the common prefix or leave it unchanged.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return an empty string for an empty array.</li>
     *   <li>Set {@code prefixLength} to {@code first.length()} .</li>
     *   <li>For each later string while the bound is positive, recompute it with
     *       {@code commonPrefixLength()} .</li>
     *   <li>Extract the bounded prefix from {@code first} .</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code Math.min(prefixLength, next.length())} keeps each comparison within both strings and
     *       the already-verified prefix.</li>
     *   <li>{@code commonPrefixLength()} stops at the first mismatch or the bound.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: strs = ["stair", "stack", "star"]
     * Start: first = "stair", prefixLength = 5.
     * Compare "stack". Match "sta", then i differs from c. Bound = 3.
     * Compare "star" only through the bound of 3.
     * Output: "sta".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * After each comparison the saved length describes the longest prefix among all processed strings.
     * Intersecting it with the next string's prefix maintains that invariant.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n + S) worst case for n strings of total length S, including substring
     *       construction.</li>
     *   <li><b>Auxiliary space.</b> O(1). Output can occupy O(p) for prefix length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty string collapses the bound to zero.</li>
     *   <li>An array with one string returns that string through {@code substring()} .</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Can stop reading later strings once the common prefix is empty and never builds intermediate
     *       strings.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Can compare long prefixes repeatedly before reaching the shortest input. Vertical scanning can
     *       expose an early mismatch across the collection sooner.</li>
     * </ul>
     */
    public record HorizontalScanning() {
        public String longestCommonPrefix(String[] strs) {
            if (strs.length == 0) {
                return "";
            }

            String first = strs[0];
            int prefixLength = first.length();
            for (int index = 1; index < strs.length && prefixLength > 0; index++) {
                String next = strs[index];
                prefixLength = commonPrefixLength(first, next, Math.min(prefixLength, next.length()));
            }
            return first.substring(0, prefixLength);
        }
    }

    /**
     * <h2>Approach: Column-by-Column Prefix Checking</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I check the first character of every string, then the second character of every string, and so on.
     * The first string supplies the expected character for the column. If another string ends or differs
     * there, I return the first string up to that column. Otherwise I continue until its end. The early
     * mismatch determines the exact answer and the scan needs only a few variables.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * All strings must agree at each position in the prefix. The first column that fails is also the
     * longest valid prefix length.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return an empty string for an empty array.</li>
     *   <li>Take each {@code column} from {@code first} and visit all later {@code row} entries.</li>
     *   <li>Return the preceding prefix on a short string or mismatch.</li>
     *   <li>Return {@code first} if all columns succeed.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code column >= next.length()} short-circuits before character access.</li>
     *   <li>{@code expected} is shared by all comparisons at the current position.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: strs = ["stair", "stack", "star"]
     * Columns 0, 1, and 2 match across every row.
     * Column 3 expects i, and row 1 has c. Return the prefix before column 3.
     * Output: "sta".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * All earlier columns have matched in all rows when the algorithm stops. The stopping column has a
     * witness that prevents any longer common prefix.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n(k + 1)) worst case for n strings and shortest length k. The first
     *       mismatch may take constant time, and a single string still scans its columns.</li>
     *   <li><b>Auxiliary space.</b> O(1). A sliced result may occupy O(p) for prefix length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty first string makes the column loop skip. A later empty string fails at column zero.</li>
     *   <li>Matching all columns returns the original first string.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Stops as soon as any string disproves the current column.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Repeatedly visits the string array by column. Horizontal scanning may have better locality for
     *       long pairwise comparisons.</li>
     * </ul>
     */
    public record VerticalScanning() {
        public String longestCommonPrefix(String[] strs) {
            if (strs.length == 0) {
                return "";
            }

            String first = strs[0];
            for (int column = 0; column < first.length(); column++) {
                char expected = first.charAt(column);
                for (int row = 1; row < strs.length; row++) {
                    String next = strs[row];
                    if (column >= next.length() || next.charAt(column) != expected) {
                        return first.substring(0, column);
                    }
                }
            }
            return first;
        }
    }

    /**
     * <h2>Approach: Divide and Conquer on Prefix Lengths</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I split the string array into halves and ask each half for its longest common prefix length. A
     * single-string range returns its full length. To merge, I compare the representative strings from
     * both halves up to the shorter known prefix. I only pass lengths and original string references,
     * which avoids intermediate substring copies. The total character work is bounded by the input size
     * and the balanced split uses logarithmic stack space.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The prefix of a union is the common prefix of its two groups' prefixes.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Handle an empty array before recursing on {@code [0, strs.length)} .</li>
     *   <li>For one string, return its length. Otherwise split at {@code middle} .</li>
     *   <li>Compute both child lengths, compare their representatives to the minimum length, and return
     *       it.</li>
     *   <li>Slice the final prefix once.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code start} is inclusive and {@code end} exclusive.</li>
     *   <li>{@code strs[start]} and {@code strs[middle]} represent the left and right group prefixes
     *       without new strings.</li>
     *   <li>A zero merge bound makes the helper return immediately.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: strs = ["stone", "stop", "stack", "star"]
     * Split [0,4) at 2. First compute leaves 5 and 4, then left prefix "sto" of length 3.
     * Right leaves 5 and 4 merge to "sta" of length 3.
     * Compare "stone" with "stack" through length 3. First difference is o versus a.
     * Output: "st".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The base case is the prefix of a singleton. Inductively, any common prefix of the whole range must
     * be shared by both child prefixes, and the bounded comparison gives the longest such prefix.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n + S) for n strings of total length S. Each merge's comparisons are
     *       bounded by the length of its right representative, and each split boundary is unique.</li>
     *   <li><b>Auxiliary space.</b> O(log(n + 1) + 1) stack space. Output can occupy O(p) for prefix
     *       length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty array bypasses recursion. An empty member forces each containing range's merge result
     *       to zero.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids copying intermediate prefixes while modeling the divide-and-conquer recurrence
     *       directly.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Visits both halves even if one already has an empty prefix. Horizontal scanning can stop
     *       without inspecting the remainder.</li>
     * </ul>
     */
    public record DivideAndConquer() {
        private static int prefixLength(String[] strs, int start, int end) {
            if (end - start == 1) {
                return strs[start].length();
            }

            int middle = start + (end - start) / 2;
            int leftLength = prefixLength(strs, start, middle);
            int rightLength = prefixLength(strs, middle, end);
            return commonPrefixLength(strs[start], strs[middle], Math.min(leftLength, rightLength));
        }

        public String longestCommonPrefix(String[] strs) {
            if (strs.length == 0) {
                return "";
            }
            return strs[0].substring(0, prefixLength(strs, 0, strs.length));
        }
    }

    /**
     * <h2>Approach: Binary Search on Feasible Prefix Lengths</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I first find the shortest string length, which bounds the answer. Then I binary-search the longest
     * feasible length. A length is feasible if that many leading characters of every string agree with the
     * first one. That property is monotone, so a passing test raises the lower bound and a failure drops
     * the upper bound. I use a region comparison to avoid allocating candidate prefixes. The search
     * reduces the number of lengths tried, though each test can rescan characters.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * If a length works, every shorter one works. If it fails, every longer one fails.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return empty when there are no strings.</li>
     *   <li>Determine {@code high} by scanning the lengths and set {@code low = 0} .</li>
     *   <li>Probe an upper midpoint with {@code hasPrefixOfLength()} . Raise {@code low} on success or
     *       lower {@code high} on failure.</li>
     *   <li>Slice the prefix at the converged length.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code high - (high - low) / 2} chooses the upper midpoint, so success makes progress.</li>
     *   <li>{@code regionMatches(0, first, 0, length)} compares the prefixes without a temporary string.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: strs = ["stair", "stack", "star"]
     * Start: low = 0, high = 4.
     * candidate = 2 passes. low = 2.
     * candidate = 3 passes. low = 3.
     * candidate = 4 fails on "stack". high = 3.
     * Output: "sta".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The true maximum stays inside the search interval because the predicate is monotone. When the bounds
     * agree, they name the longest feasible prefix.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n + nk log(k + 1)) worst case for n strings and shortest length k,
     *       including the initial length pass.</li>
     *   <li><b>Auxiliary space.</b> O(1). Output can occupy O(p) for prefix length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A zero-length member makes the bounds equal immediately.</li>
     *   <li>A singleton passes every probe because there are no other strings to compare.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Performs logarithmically many predicate calls and does not allocate probe strings.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Probes may repeatedly compare the same characters. A column scan performs at most one
     *       comparison per input position visited.</li>
     * </ul>
     */
    public record BinarySearch() {
        private static boolean hasPrefixOfLength(String[] strs, int length) {
            String first = strs[0];
            for (int index = 1; index < strs.length; index++) {
                if (!strs[index].regionMatches(0, first, 0, length)) {
                    return false;
                }
            }
            return true;
        }

        public String longestCommonPrefix(String[] strs) {
            if (strs.length == 0) {
                return "";
            }

            int low = 0;
            int high = strs[0].length();
            for (String str : strs) {
                high = Math.min(high, str.length());
            }
            while (low < high) {
                int candidate = high - (high - low) / 2;
                if (hasPrefixOfLength(strs, candidate)) {
                    low = candidate;
                } else {
                    high = candidate - 1;
                }
            }
            return strs[0].substring(0, low);
        }
    }

    /**
     * <h2>Approach: Lexicographic Extremes after Sorting</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I clone the array and sort the string references lexicographically, preserving the caller's original
     * order. Then I compare only the first and last strings in the sorted order. Any string between them
     * has to share their matched prefix, because all strings with a given prefix occupy a contiguous
     * lexicographic range. This gives a short correctness argument, but the sort costs more than a direct
     * prefix scan for a one-off query.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A lexicographic interval whose endpoints share a prefix stays inside that prefix's range.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return early for an empty array.</li>
     *   <li>Clone {@code strs} and sort the clone.</li>
     *   <li>Choose {@code first} and {@code last} , and compute their common length up to the shorter
     *       endpoint.</li>
     *   <li>Return that prefix of {@code first} .</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code Arrays.sort(sorted)} orders strings by their natural ordering.</li>
     *   <li>{@code commonPrefixLength()} only runs once after sorting.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: strs = ["stair", "stack", "star"]
     * Start: clone the original order.
     * Sort to ["stack", "stair", "star"].
     * Compare "stack" and "star": match "sta", then c differs from r.
     * Output: "sta".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Any prefix common to all strings is shared by the two extremes. Conversely, strings between those
     * extremes must stay within their shared prefix range.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n(1 + L) log(n + 1)) worst case for n strings and longest length L, with
     *       O(1 + L) per comparison.</li>
     *   <li><b>Auxiliary space.</b> O(1 + n) references for the clone and sorting workspace. Output may
     *       occupy O(p) for prefix length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty string sorts first and forces an empty prefix.</li>
     *   <li>One string acts as both extremes.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Only the extreme strings need to be compared after the sort, and the caller's array order is
     *       preserved.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Sort work and the cloned array add cost. Horizontal and vertical scans can answer directly.</li>
     * </ul>
     */
    public record Sorting() {
        public String longestCommonPrefix(String[] strs) {
            if (strs.length == 0) {
                return "";
            }

            String[] sorted = strs.clone();
            Arrays.sort(sorted);
            String first = sorted[0];
            String last = sorted[sorted.length - 1];
            int prefixLength = commonPrefixLength(first, last, Math.min(first.length(), last.length()));
            return first.substring(0, prefixLength);
        }
    }

    /**
     * <h2>Approach: Trie Construction and Single-Branch Traversal</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I insert every string into a trie, marking where each word ends. Then I walk from the root as long
     * as the current node has exactly one child and no word stops there. A branch means that strings
     * disagree on the next character. A word ending means at least one string cannot extend further. This
     * uses expected linear work in the total input size, with a node and child map for each distinct
     * nonempty prefix. For a single query, a scan usually needs less memory.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The shared prefix is the unique trunk before the first branch or terminal marker.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return empty for an empty array.</li>
     *   <li>Insert each string from {@code root} , creating child nodes via {@code computeIfAbsent()} and
     *       setting {@code endOfWord} at its end.</li>
     *   <li>Follow the single-child path while the terminal marker is clear.</li>
     *   <li>Return the prefix of the first string with the path's length.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code TrieNode.children} maps individual character units to continuations.</li>
     *   <li>{@code first.charAt(prefixLength)} selects the only child because the first string uses that
     *       path.</li>
     *   <li>Both {@code endOfWord} and the child count can stop traversal.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: strs = ["star", "stair", "stack"]
     * Build shared path s-t-a. Under a, insert branches r, i, and c.
     * Start: prefixLength = 0 at root. Follow s, t, a because each preceding node has one child and no word end.
     * Stop at a because it has three children.
     * Output: "sta".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every traversed edge is required by every string. A terminal marker or a split supplies a witness
     * against extending the prefix, so the stopping node is optimal.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> Expected O(1 + n + S) for n strings of total length S under expected
     *       constant-time child-map operations.</li>
     *   <li><b>Auxiliary space.</b> O(1 + P) for P distinct nonempty prefixes and their edges. Output may
     *       occupy O(p) for prefix length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty member marks the root terminal. Identical words yield a single chain and stop at the
     *       common end.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Represents shared prefixes explicitly and distinguishes word endings from branching.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Allocates trie nodes, maps, and entries before answering even if the first characters differ.
     *       The trie is local to the call and is rebuilt on each invocation.</li>
     * </ul>
     */
    public record Trie() {
        public String longestCommonPrefix(String[] strs) {
            if (strs.length == 0) {
                return "";
            }

            TrieNode root = new TrieNode();
            for (String str : strs) {
                TrieNode node = root;
                for (int index = 0; index < str.length(); index++) {
                    node = node.children.computeIfAbsent(str.charAt(index), character -> new TrieNode());
                }
                node.endOfWord = true;
            }

            String first = strs[0];
            TrieNode node = root;
            int prefixLength = 0;
            while (!node.endOfWord && node.children.size() == 1) {
                node = node.children.get(first.charAt(prefixLength));
                prefixLength++;
            }
            return first.substring(0, prefixLength);
        }

        /**
         * Represents one trie prefix and tracks its possible next characters and word ending.
         */
        private static final class TrieNode {
            private final Map<Character, TrieNode> children = new HashMap<>();
            private boolean endOfWord;
        }
    }
}
