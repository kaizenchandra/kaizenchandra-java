package com.leetcode.solution;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * LeetCode 22. Generate Parentheses. Generates all balanced strings made from a given number of
 * parenthesis pairs.
 *
 * <p><a href="https://leetcode.com/problems/generate-parentheses/">LeetCode problem</a></p>
 */
public class Solution0022_GenerateParentheses {

    /**
     * Generates balanced strings by visiting only prefixes that can be completed.
     *
     * <h2>Approach: Depth-First Backtracking With a Shared Builder</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I start with n openings and n closings left. I can append an opening whenever I have one
     * available. I can append a closing only when there is an unmatched opening in the prefix. I
     * use one builder and undo each append after the recursive call, so sibling branches share
     * storage. When both counters reach zero I save a string snapshot. That visits only viable
     * prefixes and leaves the recursion and builder space linear beyond the returned combinations.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * With equal starting quotas, {@code left < right} means the prefix has an unmatched opening.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code combinations} and call {@code backtracking} with an empty builder and
     *       both quotas equal to n.</li>
     *   <li>At {@code left == 0 && right == 0}, save the string and return.</li>
     *   <li>Try an opening when available, then a legal closing. Undo each append after its
     *       branch.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code left} and {@code right} count unused brackets, and
     *       {@code prefix.setLength(prefix.length() - 1)} restores the caller's state.</li>
     *   <li>{@code prefix.toString()} snapshots a complete combination before the builder is
     *       reused.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input n = 2, counters (2,2), prefix "".
     * Try "((" first, then close twice and save "(())".
     * Undo to "(". Close to "()", then open and close to save "()()".
     * Output ["(())","()()"].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The quotas and prefix balance admit every step of any valid string and exclude invalid paths.
     * Distinct branches make distinct strings.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(1 + n C(n)) for n pairs and Catalan count C(n). Each
     *       viable prefix lies on a path to an output.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1 + n) for the stack and builder, plus Theta((n
     *       + 1) C(n)) output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Zero pairs returns a single empty string. Negative n produces an empty result.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Prunes invalid prefixes and snapshots only complete outputs.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Recursive depth grows with n; the output itself grows by the Catalan count.</li>
     * </ul>
     */
    public record Solution() {
        public List<String> generateParenthesis(int n) {
            List<String> combinations = new ArrayList<>();
            backtracking(combinations, new StringBuilder(), n, n);
            return combinations;
        }

        public void backtracking(List<String> combinations, StringBuilder prefix, int left, int right) {
            if (left == 0 && right == 0) {
                combinations.add(prefix.toString());
                return;
            }
            if (left > 0) {
                prefix.append('(');
                backtracking(combinations, prefix, left - 1, right);
                prefix.setLength(prefix.length() - 1);
            }
            if (right > 0 && left < right) {
                prefix.append(')');
                backtracking(combinations, prefix, left, right - 1);
                prefix.setLength(prefix.length() - 1);
            }
        }
    }

    /**
     * Generates every length-2n parenthesis string and validates only completed candidates.
     *
     * <h2>Approach: Exhaustive Binary Generation and Balance Checking</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I use a reusable character buffer and choose either opening or closing at every position. At
     * a leaf I scan the completed buffer with a balance counter. A negative running balance rejects
     * immediately, and a zero final balance accepts. This separates generation from validation and
     * is straightforward to check, but it still generates invalid prefixes and all their suffixes.
     * The runtime is exponential in n, while the buffer and call stack require linear working
     * space.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Each position has two choices, and a candidate is valid exactly when every prefix balance is
     * nonnegative and its final balance is zero.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>For nonnegative n, allocate {@code candidate} of length {@code 2 * n}.</li>
     *   <li>Recursively assign an opening, then a closing, at each {@code index}.</li>
     *   <li>At a leaf, call {@code isBalanced} and snapshot only successful candidates.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>Each sibling overwrites the same slot, so {@code generate} needs no explicit undo.</li>
     *   <li>{@code balance < 0} rejects an invalid prefix during the leaf scan.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input n = 1, buffer length 2.
     * Generate "((" (final balance 2), "()" (final balance 0),
     * ")(" and "))" (negative at index 0).
     * Output ["()"].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The binary recursion visits each possible string exactly once, and the balance test accepts
     * exactly the legal ones.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O((n + 1) 4^n) for n pairs. There are 4^n leaves and each
     *       check costs up to O(n).</li>
     *   <li><b>Auxiliary space complexity</b> is O(1 + n) for the array and recursion, plus
     *       Theta((n + 1) C(n)) output for Catalan count C(n).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Zero pairs yields one empty string. Negative n skips generation.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>A simple reference implementation with one reusable buffer.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Invalid prefixes still incur generation work, and sufficiently large n can overflow
     *       {@code 2 * n} before allocation.</li>
     * </ul>
     */
    public record BruteForce() {
        public List<String> generateParenthesis(int n) {
            List<String> combinations = new ArrayList<>();
            if (n >= 0) {
                generate(new char[2 * n], 0, combinations);
            }
            return combinations;
        }

        private static void generate(char[] candidate, int index, List<String> combinations) {
            if (index == candidate.length) {
                if (isBalanced(candidate)) {
                    combinations.add(new String(candidate));
                }
                return;
            }
            candidate[index] = '(';
            generate(candidate, index + 1, combinations);
            candidate[index] = ')';
            generate(candidate, index + 1, combinations);
        }

        private static boolean isBalanced(char[] candidate) {
            int balance = 0;
            for (char bracket : candidate) {
                balance += bracket == '(' ? 1 : -1;
                if (balance < 0) {
                    return false;
                }
            }
            return balance == 0;
        }
    }

    /**
     * Generates balanced strings by keeping a FIFO queue of viable partial strings.
     *
     * <h2>Approach: Breadth-First Expansion of Valid Prefixes</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I start with the empty prefix and expand the queue one prefix at a time. Each queued state
     * holds its string and both remaining quotas. I enqueue an opening when one remains, and
     * enqueue a closing when the current prefix has an unmatched opening. When no closings remain,
     * the quotas guarantee a complete balanced string. This avoids recursive calls and invalid
     * paths, at the cost of storing many queued states and copying the text at each extension.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The same quota invariant used in backtracking works in breadth-first order, where the queue
     * processes shorter prefixes first.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Enqueue {@code new Prefix("", n, n)} for a nonnegative pair count.</li>
     *   <li>Remove the head of {@code pending}. If {@code prefix.right() == 0}, append its text to
     *       the output.</li>
     *   <li>Otherwise enqueue each valid extension at the tail in opening-then-closing order.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code Prefix} stores the text and remaining quotas together as immutable state.</li>
     *   <li>{@code prefix.left() < prefix.right()} allows a closer only if there is an unmatched
     *       opening.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input n = 2. Initial queue has "" with quotas (2,2).
     * Process "" then "("; queue becomes ["((","()"].
     * Process "((" and "()" to queue ["(()","()("].
     * Extend both with ")" and drain the complete strings.
     * Output ["(())","()()"].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The queue visits each feasible prefix once. A zero right quota forces the left quota to zero
     * because the construction maintains {@code left <= right}.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(1 + n C(n)) for n pairs and Catalan count C(n),
     *       including up to O(n) text copying per viable prefix.</li>
     *   <li><b>Auxiliary space complexity</b> is O((n + 1) C(n)) beyond the returned list. Each
     *       live level has at most C(n) prefixes because each has a distinct completion at a fixed
     *       length.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Zero pairs accepts the initial empty state. Negative n returns an empty list.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Eliminates recursion and makes prefix length layers explicit.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The live frontier and copied strings use more auxiliary space than backtracking with
     *       one builder.</li>
     * </ul>
     */
    public record BreadthFirst() {
        public List<String> generateParenthesis(int n) {
            List<String> combinations = new ArrayList<>();
            if (n < 0) {
                return combinations;
            }

            Deque<Prefix> pending = new ArrayDeque<>();
            pending.addLast(new Prefix("", n, n));
            while (!pending.isEmpty()) {
                Prefix prefix = pending.removeFirst();
                if (prefix.right() == 0) {
                    combinations.add(prefix.text());
                    continue;
                }
                if (prefix.left() > 0) {
                    pending.addLast(new Prefix(prefix.text() + '(', prefix.left() - 1, prefix.right()));
                }
                if (prefix.left() < prefix.right()) {
                    pending.addLast(new Prefix(prefix.text() + ')', prefix.left(), prefix.right() - 1));
                }
            }
            return combinations;
        }

        /**
         * Represents a valid prefix waiting for expansion in the breadth-first queue.
         *
         * @param text parentheses generated so far
         * @param left number of opening parentheses still available
         * @param right number of closing parentheses still available
         */
        private record Prefix(String text, int left, int right) {
        }
    }

    /**
     * Builds all strings of each pair count using the group inside the first pair and the suffix
     * after it.
     *
     * <h2>Approach: Bottom-Up Catalan Decomposition</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I split every nonempty valid string around the closer matching the first opening. The part
     * inside that pair and the part after it are independently balanced. I fill a table of string
     * lists from zero pairs upward, and for each size I combine every valid inside and suffix pair
     * of the required sizes. Each result has a unique split, so I need no deduplication. This turns
     * the combinatorial recurrence into a generator, while retaining the smaller lists until the
     * method returns.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The matching closer of the first opening uniquely determines the inside and suffix sizes.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code bySize} at size zero with a list containing the empty string.</li>
     *   <li>For every {@code size}, choose {@code insidePairs} from zero through size minus
     *       one.</li>
     *   <li>Combine each inside string with each string from
     *       {@code bySize.get(size - insidePairs - 1)}.</li>
     *   <li>Append the completed list and finally return {@code bySize.get(n)}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code "(" + inside + ")" + suffix} wraps one balanced group and adds another
     *       afterward.</li>
     *   <li>The empty group is needed for both empty interiors and empty suffixes.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input n = 2. bySize[0] = [""].
     * size 1, insidePairs = 0 emits "()".
     * size 2, insidePairs = 0 emits "()()".
     * size 2, insidePairs = 1 emits "(())".
     * Output ["()()","(())"].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each construction is balanced, and decomposing any valid string at its first matching closer
     * recovers exactly one construction.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(1 + n C(n)) for n pairs and Catalan count C(n).
     *       Concatenation accounts for the lengths of all generated lists, whose total is dominated
     *       by the largest size.</li>
     *   <li><b>Auxiliary space complexity</b> is O((n + 1) C(n)) including earlier groups and table
     *       references, in addition to Theta((n + 1) C(n)) final output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Zero pairs returns the base list. Negative n returns an empty list.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Reuses smaller combinations and needs no validation pass or recursion.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Retains smaller lists and returns combinations in decomposition order. Backtracking
     *       needs less auxiliary space.</li>
     * </ul>
     */
    public record CatalanDynamicProgramming() {
        public List<String> generateParenthesis(int n) {
            List<String> emptyGroups = new ArrayList<>();
            if (n < 0) {
                return emptyGroups;
            }
            emptyGroups.add("");

            List<List<String>> bySize = new ArrayList<>();
            bySize.add(emptyGroups);
            for (int size = 1; size <= n; size++) {
                List<String> combinations = new ArrayList<>();
                // The first matched pair encloses insidePairs, with the other pairs following it.
                for (int insidePairs = 0; insidePairs < size; insidePairs++) {
                    for (String inside : bySize.get(insidePairs)) {
                        for (String suffix : bySize.get(size - insidePairs - 1)) {
                            combinations.add("(" + inside + ")" + suffix);
                        }
                    }
                }
                bySize.add(combinations);
            }
            return bySize.get(n);
        }
    }
}
