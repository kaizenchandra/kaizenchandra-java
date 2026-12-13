package com.leetcode.solution.besttimetobuysellstock;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * LeetCode 32. Longest Valid Parentheses. Finds the length of the longest contiguous balanced
 * parenthesis substring.
 *
 * <p><a href="https://leetcode.com/problems/longest-valid-parentheses/">LeetCode problem</a></p>
 */
public class Solution0032_LongestValidParentheses {

    /**
     * Measures balanced spans in two directions using counters and failure boundaries.
     *
     * <h2>Approach: Bidirectional Balance Scan</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I scan left to right treating '(' as the opener and reset the current segment whenever a
     * closer cannot be matched. Returning to zero tells me that the segment since the last reset is
     * balanced. Extra openings may hide a valid suffix in this pass, so I also scan right to left
     * with ')' as the opener. That pass exposes the spans hidden by the opposite imbalance. I take
     * the larger result and use constant working memory for both scans.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Excess closers are visible in the forward pass and excess openings are visible with the roles
     * reversed.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return zero for null or empty input.</li>
     *   <li>Run {@code scan} forward with step 1 and backward with step -1, swapping the
     *       opener.</li>
     *   <li>In each direction, increment on an opener, decrement on a match, and reset on an
     *       unmatched closer or a non-parenthesis.</li>
     *   <li>When balance returns to zero, score {@code Math.abs(index - boundary)}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code boundary = start - step} places the initial boundary just outside the scan.</li>
     *   <li>{@code step} controls both traversal direction and that initial boundary.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input "(()".
     * Forward begins boundary = -1. Balances 1,2,1, so forward = 0.
     * Backward begins boundary = 3. At indices 2,1 balance goes 1,0. Score 2.
     * Index 0 is an unmatched closer in this direction. Reset boundary to 0.
     * Output max(0,2) = 2.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * A reset discards a position that cannot be crossed by a valid span in that direction. Zero
     * balance marks complete matches. A maximal span masked by unmatched opens in the forward pass
     * is exposed after reversing roles and direction.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n) for n input code units in two scans.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Non-parenthesis characters act as separators. All-open, all-close, null, and empty
     *       inputs return zero.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Finds the best length without stack nodes or indexing arrays.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Requires two passes and retains only the length. The stack gives a candidate start at
     *       each matched closer.</li>
     * </ul>
     */
    public record ScanSolution() {
        public int longestValidParentheses(String input) {
            if (input == null || input.isEmpty()) {
                return 0;
            }
            int forward = scan(input, 0, input.length(), 1, '(');
            int backward = scan(input, input.length() - 1, -1, -1, ')');
            return Math.max(forward, backward);
        }

        private static int scan(String input, int start, int end, int step, char opener) {
            int best = 0;
            int balance = 0;
            int boundary = start - step;
            for (int index = start; index != end; index += step) {
                char bracket = input.charAt(index);
                if (bracket == opener) {
                    balance++;
                } else if (isParenthesis(bracket) && balance > 0) {
                    balance--;
                    if (balance == 0) {
                        best = Math.max(best, Math.abs(index - boundary));
                    }
                } else {
                    boundary = index;
                    balance = 0;
                }
            }
            return best;
        }
    }

    /**
     * Finds the longest balanced suffix at each matched closing parenthesis.
     *
     * <h2>Approach: Stack of Unmatched Opening Indices</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I keep the indices of unmatched openings on a stack. On a matching close I pop one opening,
     * then the top remaining opening blocks any valid suffix from extending farther left. If the
     * stack is empty, the last unmatched closer is the boundary instead. I subtract that boundary
     * from the current index to get the maximal suffix length. This handles both nested and
     * adjacent groups in one pass, with memory proportional to the outstanding openings.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * After a match, the nearest unmatched position immediately precedes the longest valid suffix
     * ending here.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start with an empty {@code openings} deque, {@code boundary = -1}, and
     *       {@code best = 0}.</li>
     *   <li>Push each opening index. For a matching closer, pop then score against the nearest
     *       unmatched index.</li>
     *   <li>On an unmatched closer or another character, clear the stack and set {@code boundary}
     *       to that index.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code openings.element()} retrieves the nearest unresolved opening after a pop.</li>
     *   <li>{@code index - unmatched} counts the matched suffix without including the blocking
     *       position.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input ")()()(".
     * Initially boundary = -1. At 0, unmatched ')' sets boundary = 0.
     * Push 1, pop at 2. Stack empty, length = 2.
     * Push 3, pop at 4. Stack empty, length = 4.
     * Push 5. Output 4.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * An unmatched index or separator cannot belong to the valid suffix. Everything between that
     * blocker and the current matched closer has been paired by the stack.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n) for n code units; each opening is pushed and removed
     *       at most once, including clears.</li>
     *   <li><b>Auxiliary space complexity</b> is O(d + 1) for peak outstanding opens d, up to
     *       n.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Null and empty input return zero. A separator clears pending openings.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Computes the best suffix at each successful close in a single scan.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Stores boxed indices and can grow to linear space on runs of opens. Bidirectional
     *       scanning saves that space.</li>
     * </ul>
     */
    public record StackBased() {
        public int longestValidParentheses(String input) {
            if (input == null) {
                return 0;
            }

            Deque<Integer> openings = new ArrayDeque<>();
            int best = 0;
            int boundary = -1;
            for (int index = 0; index < input.length(); index++) {
                char bracket = input.charAt(index);
                if (bracket == '(') {
                    openings.push(index);
                } else if (bracket == ')' && !openings.isEmpty()) {
                    openings.pop();
                    int unmatched = openings.isEmpty() ? boundary : openings.element();
                    best = Math.max(best, index - unmatched);
                } else {
                    openings.clear();
                    boundary = index;
                }
            }
            return best;
        }
    }

    /**
     * Stores the length of the longest valid substring ending at each index.
     *
     * <h2>Approach: Dynamic Programming on Valid Suffix Lengths</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * When I reach a closing parenthesis, I first skip the balanced suffix ending immediately
     * before it. The position before that suffix is the only possible matching opening for a longer
     * suffix. If it holds an opening, I wrap the inner suffix in that pair and add any balanced
     * suffix ending just before the opening. This recurrence handles nesting and adjacent groups in
     * the same update. The indexed table gives a one-pass linear solution with linear storage.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Any new balanced suffix must match its final closer and may concatenate a preceding balanced
     * group.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code lengths} to zeros. Skip positions that do not contain a closer.</li>
     *   <li>Compute {@code opening = index - lengths[index - 1] - 1} and check it is a valid
     *       opening.</li>
     *   <li>Set the new length to the inner suffix plus two, then add {@code lengths[opening - 1]}
     *       if a preceding index exists.</li>
     *   <li>Track the maximum appended length.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>A zero {@code lengths[index - 1]} makes the immediate neighbor the opening
     *       candidate.</li>
     *   <li>Entries at invalid closers or non-closers stay zero and cannot bridge a separator.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input "()(())", lengths all zero.
     * index 1 matches opening 0, lengths[1] = 2.
     * index 4 matches opening 3, lengths[4] = 2.
     * index 5 skips that inner pair, matches opening 2,
     * and adds lengths[1]. lengths[5] = 2 + 2 + 2 = 6.
     * Output 6.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The previous maximal suffix consumes the entire innermost valid block before this closer.
     * Matching immediately before it wraps that block, and adjoining the longest earlier suffix
     * gives the maximal valid ending here.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n) for n input units.</li>
     *   <li><b>Auxiliary space complexity</b> is O(n) for the suffix table.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Null and empty input return zero. The first index cannot end a nonempty valid
     *       pair.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Unifies nested and adjacent cases without a stack.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Past indices may be needed after a long inner group, so a few rolling scalars cannot
     *       directly replace this table.</li>
     * </ul>
     */
    public record DynamicProgramming() {
        public int longestValidParentheses(String input) {
            if (input == null) {
                return 0;
            }

            int[] lengths = new int[input.length()];
            int best = 0;
            for (int index = 1; index < input.length(); index++) {
                if (input.charAt(index) != ')') {
                    continue;
                }
                int opening = index - lengths[index - 1] - 1;
                if (opening >= 0 && input.charAt(opening) == '(') {
                    lengths[index] = lengths[index - 1] + 2;
                    if (opening > 0) {
                        lengths[index] += lengths[opening - 1];
                    }
                    best = Math.max(best, lengths[index]);
                }
            }
            return best;
        }
    }

    /**
     * Tests substrings by extending each start while its running balance remains possible.
     *
     * <h2>Approach: Balance Scan From Every Start</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I treat each index as a possible beginning and start its balance at zero. An opening raises
     * the balance and a closing lowers it. If I see a separator or a negative balance, no extension
     * from that start can become valid, so I stop. Whenever the balance hits zero, the substring
     * from the current start through this end is valid and I score its length. This uses constant
     * storage and provides a simple baseline, but it reprocesses the same suffixes.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The balance test characterizes well-formed parentheses for a fixed start.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>For each {@code start}, reset {@code balance} and advance {@code end}.</li>
     *   <li>Break on a non-parenthesis or after the balance becomes negative.</li>
     *   <li>On a zero balance, update {@code best} from the inclusive length.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code isParenthesis} makes other characters hard boundaries.</li>
     *   <li>{@code best} survives between starts, but each balance is local to one substring
     *       scan.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input "())()"; best = 0.
     * start 0 balances 1,0,-1. Score 2, then break.
     * Starts 1 and 2 break on the first closer.
     * start 3 balances 1,0. Score 2. start 4 breaks.
     * Output 2.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every valid substring survives the checks from its starting index and is scored at its
     * endpoint. A failed prefix cannot be repaired by appending characters.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n^2) worst case for n code units, reached on all openings.
     *       Immediate breaks can give Theta(n).</li>
     *   <li><b>Auxiliary space complexity</b> is O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Null input returns zero. An all-closing string breaks immediately at every start.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Useful as a direct reference that works with separators.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Repeats scans across starts and scales worse than the stack, DP, or bidirectional
     *       variants.</li>
     * </ul>
     */
    public record BruteForce() {
        public int longestValidParentheses(String input) {
            if (input == null) {
                return 0;
            }

            int best = 0;
            for (int start = 0; start < input.length(); start++) {
                int balance = 0;
                for (int end = start; end < input.length(); end++) {
                    char bracket = input.charAt(end);
                    if (!isParenthesis(bracket)) {
                        break;
                    }
                    balance += bracket == '(' ? 1 : -1;
                    if (balance < 0) {
                        break;
                    }
                    if (balance == 0) {
                        best = Math.max(best, end - start + 1);
                    }
                }
            }
            return best;
        }
    }

    private static boolean isParenthesis(char bracket) {
        return bracket == '(' || bracket == ')';
    }
}
