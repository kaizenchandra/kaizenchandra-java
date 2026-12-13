package com.leetcode.solution;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * LeetCode 14. Longest Common Prefix. Finds the longest prefix shared by the supplied strings. The
 * implementations compare Java UTF-16 code units.
 *
 * <p><a href="https://leetcode.com/problems/longest-common-prefix/">LeetCode problem</a></p>
 */
public class Solution0014_LongestCommonPrefix {

    private static int commonPrefixLength(String first, String second, int limit) {
        int length = 0;
        while (length < limit && first.charAt(length) == second.charAt(length)) {
            length++;
        }
        return length;
    }

    /**
     * Maintains the length shared by all strings visited so far.
     *
     * <h2>Approach: Horizontal Scan With a Shrinking Prefix</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I start with the first string as the entire candidate. Each additional string can only
     * shorten the common prefix, so I compare it with the first string up to the current bound or
     * the new string's length. I store the surviving length and stop as soon as it falls to zero. I
     * extract the prefix once at the end, which gives me linear work in the number of input
     * characters examined with constant working space.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A prefix shared by the first i strings must also match the next string to remain valid.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return the empty string for an empty array. Set {@code prefixLength} to
     *       {@code first.length()}.</li>
     *   <li>For each remaining string while the length is positive, cap the comparison by
     *       {@code Math.min(prefixLength, next.length())}.</li>
     *   <li>Return {@code first.substring(0, prefixLength)}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code commonPrefixLength} advances until the first different code unit or the supplied
     *       limit.</li>
     *   <li>The loop reuses {@code first} to avoid creating intermediate prefix strings.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input ["crate","crane","crawl"]
     * first = "crate", prefixLength = 5.
     * Compare "crane" through index 3. t differs from n, length = 3.
     * Compare "crawl" only through index 2. All three match.
     * Output "cra".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Inductively, the minimum bound and first mismatch leave exactly the prefix common to the
     * strings already processed.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n + S), with n strings and S total code units, including
     *       output materialization. Earlier mismatches shorten the scan.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1), plus up to O(p) returned string storage for
     *       prefix length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty array returns an empty string. Any examined empty string reduces the bound to
     *       zero.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>No sorting, character index, or intermediate substring allocation is needed.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The scan may fully compare early strings before discovering a mismatch in a later one.
     *       Vertical scanning can find that mismatch earlier.</li>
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
     * Checks the same character position across every string before advancing.
     *
     * <h2>Approach: Column-by-Column Early Exit</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I use the first string as a reference and validate one column at a time. If any string has
     * ended or its character differs, I return the already validated prefix immediately. If all
     * columns of the first string pass, that string is the longest possible prefix and I can return
     * it directly. This approach can save work when a later row disagrees near the start, and it
     * needs only the current row and column as working state.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A later column cannot belong to a common prefix if any string failed at an earlier column.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Handle an empty array, then take {@code first = strs[0]}.</li>
     *   <li>For each {@code column}, compare {@code expected} with every other row after checking
     *       its length.</li>
     *   <li>Return the first string's prefix on failure, or return {@code first} after all columns
     *       pass.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code column >= next.length()} short-circuits before a potentially invalid
     *       {@code charAt} call.</li>
     *   <li>The failing column is the exclusive endpoint passed to {@code substring}.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input ["cart","car","cargo"]
     * Columns 0,1,2 all match c,a,r across the three rows.
     * At column 3, row 1 has length 3, so return before checking row 2.
     * Output "car".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * All earlier columns have passed in every row. The failing column proves that the prefix
     * cannot be extended.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n + S) for n strings and S total code units. A mismatch in
     *       the first comparison can give O(1).</li>
     *   <li><b>Auxiliary space complexity</b> is O(1), plus up to O(p) for a returned prefix of p
     *       code units.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>If the first string is empty it is returned immediately. A one-string array returns the
     *       original string.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Can quickly reject a common prefix when any row has an early mismatch.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Across-row access may be less localized than horizontal scanning on long inputs.</li>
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
     * Recursively summarizes each half with its common-prefix length and merges the two summaries.
     *
     * <h2>Approach: Divide and Conquer on String Ranges</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I recursively split the string array and treat one string as a segment whose prefix is the
     * whole string. Each half returns a length identifying its prefix in the first string of that
     * half. To join the halves, I compare their two representatives only up to the shorter returned
     * length. This avoids allocating intermediate strings. The recursion visits the full split
     * tree, which gives a clean merge argument but uses more stack space than a scan and cannot
     * skip the rest of the tree after an early mismatch.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The prefix shared by a union of two groups is exactly the common prefix of their individual
     * prefixes.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return an empty string for an empty input. Call
     *       {@code prefixLength(strs, 0, strs.length)} otherwise.</li>
     *   <li>Split the half-open range at {@code middle}. A range of length one returns its string's
     *       length.</li>
     *   <li>Compare {@code strs[start]} and {@code strs[middle]} up to the smaller child length,
     *       then return that common length to the caller.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code leftLength} and {@code rightLength} describe prefixes by length only.</li>
     *   <li>The root materializes the answer with a single {@code substring} call.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input ["table","tablet","tag","tan"], root range [0,4).
     * Leaf lengths are 5,6,3,3.
     * Merge [0,2): table/tablet agree for all 5 characters.
     * Merge [2,4): tag/tan agree for 2 characters.
     * Merge [0,4): table/tag match through the bound 2.
     * Output "ta".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each representative shares its prefix with its entire subtree. The shorter bound and exact
     * comparison therefore retain all and only the common prefix of the parent.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n + S) for n strings and S total code units. Charge each
     *       merge's comparisons to its right representative, each of which is used at most once as
     *       a right representative.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1 + log(n + 1)) for the recursion stack, plus up
     *       to O(p) returned space for length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Single-string input takes the base case. An empty prefix in a child makes the parent
     *       comparison length zero.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Produces constant-size summaries that merge without copying strings.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Recursion visits every leaf even if the answer is empty. A scanning variant can
     *       terminate sooner.</li>
     * </ul>
     */
    public record DivideAndConquer() {
        /**
         * Preserves the nested binary-search entry point and forwards the original array to the
         * outer binary-search implementation.
         *
         * <h2>Approach: Delegated Binary Search on Prefix Length</h2>
         *
         * <h3>Interview Explanation</h3>
         * <p>
         * This entry point delegates to the outer binary-search record. I first bound the answer by
         * the shortest input string. Then I try the upper middle length and ask whether that many
         * initial characters match in every string. A successful probe raises the lower bound and a
         * failed probe lowers the upper bound. When the bounds agree, I slice the first string. The
         * forwarding record has no separate prefix state or recursive merge.
         * </p>
         *
         * <h3>Intuition</h3>
         * <p>
         * Shared lengths form an initial interval starting at zero, which makes length search
         * possible.
         * </p>
         *
         * <h3>Algorithm</h3>
         * <ol>
         *   <li>Create a {@link Solution0014_LongestCommonPrefix.BinarySearch} and forward
         *       {@code strs}.</li>
         *   <li>The delegate computes the minimum input length and tests candidates with
         *       {@code regionMatches}.</li>
         *   <li>Return the delegate's result directly.</li>
         * </ol>
         *
         * <h3>Code Walkthrough</h3>
         * <ul>
         *   <li>{@code longestCommonPrefix} performs only construction and delegation at this entry
         *       point.</li>
         *   <li>In the delegate, {@code low} is feasible and {@code high} bounds the remaining
         *       candidates.</li>
         * </ul>
         *
         * <h3>Dry Run</h3>
         * <pre>
         * Input ["space","spare","span"]
         * Delegate starts low = 0, high = 4.
         * Probe length 2 succeeds for "sp", so low = 2.
         * Probe length 3 succeeds for "spa", so low = 3.
         * Probe length 4 fails on "spare", so high = 3.
         * Output "spa".
         * </pre>
         *
         * <h3>Why This Approach Works</h3>
         * <p>
         * Delegation preserves the exact input and return value. The monotone predicate keeps the
         * maximum feasible length inside the remaining range.
         * </p>
         *
         * <h3>Complexity Analysis</h3>
         * <ul>
         *   <li><b>Time complexity</b> is O(1 + n + nk log(k + 1)) for n strings and shortest
         *       length k.</li>
         *   <li><b>Auxiliary space complexity</b> is O(1), plus up to O(p) output space for prefix
         *       length p.</li>
         * </ul>
         *
         * <h3>Edge Cases</h3>
         * <ul>
         *   <li>Empty arrays are handled by the delegate. Any empty string reduces the maximum
         *       length to zero.</li>
         * </ul>
         *
         * <h3>Advantages</h3>
         * <ul>
         *   <li>Keeps both existing call paths tied to one search implementation.</li>
         * </ul>
         *
         * <h3>Limitations and Trade-offs</h3>
         * <ul>
         *   <li>Shares the delegate's repeated comparisons and non-null string assumption.</li>
         * </ul>
         */
        public record BinarySearch() {
            public String longestCommonPrefix(String[] strs) {
                return new Solution0014_LongestCommonPrefix.BinarySearch().longestCommonPrefix(strs);
            }
        }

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
     * Searches the feasible prefix lengths using direct region comparisons.
     *
     * <h2>Approach: Binary Search on Common Prefix Length</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I bound the answer by the shortest input and binary-search prefix length. A probe compares
     * that prefix of the first string against each other string using regionMatches. If every row
     * agrees, the length is feasible and I keep it as my lower bound. If any comparison fails, I
     * discard that length and everything longer. I use the upper midpoint to ensure the bounds
     * shrink even when only two choices remain. The method needs constant working storage but can
     * recheck the same prefix characters across probes.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Every prefix shorter than a known shared prefix is also shared.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Handle an empty array and compute {@code high}, the shortest length. Set
     *       {@code low = 0}.</li>
     *   <li>While the bounds differ, compute {@code candidate = high - (high - low) / 2}.</li>
     *   <li>Use {@code hasPrefixOfLength} to keep the candidate as the lower bound or remove it
     *       from the upper bound.</li>
     *   <li>Return {@code strs[0].substring(0, low)}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code regionMatches(0, first, 0, length)} performs a case-sensitive comparison without
     *       constructing candidate strings.</li>
     *   <li>The predicate returns false at the first mismatching row.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input ["throw","throne","thrive"]
     * low = 0, high = 5.
     * Probe 3 ("thr") succeeds, low = 3.
     * Probe 4 ("thro") fails on "thrive", high = 3.
     * Output "thr".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The bound updates preserve the best possible length and make progress on both branches.
     * Equality of bounds identifies the answer.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(1 + n + nk log(k + 1)) for n strings and shortest length k.
     *       Each of O(log(k + 1)) probes compares up to k code units per row.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1), plus up to O(p) for output length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A shortest length of zero skips the search loop. One string makes every probe
     *       feasible.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses no prefix buffer and terminates failed probes at the first mismatching row.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Equal strings trigger repeated prefix comparisons. A horizontal or vertical scan has a
     *       tighter linear worst-case bound.</li>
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
     * Sorts a shallow copy of the array and compares only its first and last strings.
     *
     * <h2>Approach: Lexicographic Extreme Comparison</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I order the strings lexicographically because all strings starting with a given prefix occupy
     * one consecutive range. Once the array is sorted, any prefix shared by the first and last
     * strings must belong to everything between them. I clone the reference array before sorting to
     * preserve the caller's order, compare the extremes up to the shorter one, and return the
     * matching slice. The endpoint check is simple, but sorting makes this a more expensive one-off
     * query.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A string that diverges from a shared prefix must sort before both matching extremes or after
     * both.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return an empty string for an empty array. Clone {@code strs} into {@code sorted} and
     *       sort the clone.</li>
     *   <li>Take its first and last strings and call {@code commonPrefixLength} with the shorter
     *       length.</li>
     *   <li>Use the result to slice {@code first}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The shallow clone copies references, which is sufficient for immutable strings.</li>
     *   <li>{@code compareTo} ordering and the helper both compare UTF-16 code units.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input ["zebra","zen","zero"]
     * Clone and sort to ["zebra","zen","zero"].
     * Compare "zebra" and "zero". z,e match, b differs from r.
     * Output "ze".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every common prefix must match both extremes. Conversely, every string between those extremes
     * shares their common prefix by lexicographic order.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n + nL log(n + 1)) worst case for n strings and maximum
     *       length L. A string comparison can inspect O(1 + L) positions. For L = 0, all keys are
     *       equal and the sort scans a single run.</li>
     *   <li><b>Auxiliary space complexity</b> is O(n) for clone and sort storage, plus up to O(p)
     *       for a prefix of length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Identical endpoints imply every sorted string is equal. An empty string sorts first and
     *       gives an empty prefix.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Cuts the final prefix comparison down to two strings and preserves the original array
     *       order.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Copies and sorts a whole array to answer one query. A linear scan typically uses less
     *       work and memory.</li>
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
     * Inserts all strings into a trie and follows the common path until a branch or word ending.
     *
     * <h2>Approach: Trie Construction and Single-Branch Walk</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I build a trie whose edges are Java characters. Insertion shares the path where strings
     * already agree and marks where each word ends. The answer is the path from the root while
     * there is one child and no word ends at the current node. A branch means the strings diverge,
     * and an ending means at least one string cannot extend. The expected work is linear in input
     * size, but the per-node hash maps cost more than a direct scan for a single query.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A trie node represents a prefix. Every input can extend that prefix only when there is no
     * ending and exactly one outgoing child.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Insert each string from {@code root} and mark its terminal node with
     *       {@code endOfWord}.</li>
     *   <li>Start back at the root with {@code prefixLength = 0}.</li>
     *   <li>While there is exactly one child and no word ends, follow the next code unit of
     *       {@code first} and increment the length.</li>
     *   <li>Return the corresponding slice of {@code first}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code children.computeIfAbsent} creates a node only for a missing edge.</li>
     *   <li>An {@code endOfWord} flag is needed even when the node also has one child.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input ["tea","team","teal"]
     * Start with an empty root. Insert all words, marking the t-e-a node and its m and l children.
     * Walk root -> t -> e -> a. At a, endOfWord is true, so stop.
     * Output "tea".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * At each accepted step the entered child contains every input. A branch or a terminal node
     * makes any longer prefix impossible.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n + S) expected for n strings and S total code units,
     *       including traversal.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1 + S) for nodes, maps, and edges, plus up to
     *       O(p) returned storage for prefix length p.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty word marks the root terminal. Duplicate words reuse the same path.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>The data structure also represents all shared prefixes and word endings.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>This implementation builds a fresh trie per call. Node allocation and boxed map keys
     *       make it heavier than a linear scan.</li>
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
         * Represents a prefix in the trie. Child keys are the next UTF-16 code units.
         * The end-of-word flag also marks a stopping point when the node has a single child.
         */
        private static final class TrieNode {
            private final Map<Character, TrieNode> children = new HashMap<>();
            private boolean endOfWord;
        }
    }
}
