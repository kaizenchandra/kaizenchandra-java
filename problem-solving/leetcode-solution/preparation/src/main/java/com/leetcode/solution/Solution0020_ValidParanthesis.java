package com.leetcode.solution;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * LeetCode 20. Valid Parentheses. Checks whether round, square, and curly brackets are correctly
 * paired and nested.
 *
 * <p><a href="https://leetcode.com/problems/valid-parentheses/">LeetCode problem</a></p>
 */
public class Solution0020_ValidParanthesis {

    private static final char NO_CLOSER = '\0';

    private static char closingFor(char bracket) {
        return switch (bracket) {
            case '(' -> ')';
            case '[' -> ']';
            case '{' -> '}';
            default -> NO_CLOSER;
        };
    }

    /**
     * Validates bracket nesting with a preallocated character stack.
     *
     * <h2>Approach: Primitive Stack of Expected Closers</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I translate each opening bracket into the closing bracket it needs and push that expected
     * character. When a closing bracket arrives it must match the top expectation, so I can reject
     * as soon as the stack is empty or the top differs. Success means that all expectations have
     * been matched by the end. The scan is linear and the primitive buffer avoids boxing, with room
     * allocated up front for the full input.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Only the most recent unmatched opening can be closed next.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate an {@code expected} array of input length and set {@code size = 0}.</li>
     *   <li>Use {@code closingFor(bracket)} to identify openings. Push their closers.</li>
     *   <li>For any other character, pop and compare if possible. Return false on failure, or test
     *       {@code size == 0} at the end.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code expected[size++] = closing} writes into the next free slot.</li>
     *   <li>The left side of {@code size == 0 || expected[--size] != bracket} protects the
     *       decrement and array access.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input s = "([{}])"
     * size = 0. Push ')', ']', '}' in that order.
     * '}', ']', ')' pop and match in reverse order. size = 0.
     * Output true. For "([)]" the ')' mismatches the top ']'.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The active array prefix records the required closers in reverse arrival order. A mismatch or
     * leftover opening cannot form a valid nesting.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n) for n code units, including buffer initialization even
     *       if validation exits early.</li>
     *   <li><b>Auxiliary space complexity</b> is O(n) for the primitive array.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input succeeds. Unexpected characters fail because no valid expectation can match
     *       them.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Predictable storage and constant-time push and pop without boxing.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Allocates n slots even when the actual nesting depth is small. The deque grows with
     *       observed depth.</li>
     * </ul>
     */
    public record ArrayStack() {
        public boolean isValid(String s) {
            char[] expected = new char[s.length()];
            int size = 0;
            for (int index = 0; index < s.length(); index++) {
                char bracket = s.charAt(index);
                char closing = closingFor(bracket);
                if (closing != NO_CLOSER) {
                    expected[size++] = closing;
                } else if (size == 0 || expected[--size] != bracket) {
                    return false;
                }
            }
            return size == 0;
        }
    }

    /**
     * Parses bracket groups by returning the index immediately after each matched closer.
     *
     * <h2>Approach: Recursive Group Parsing With an Array-Stack Fallback</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I let each call parse the contents of one bracket group. On an opener, I recurse with the
     * closer that must end that group. When a recursive call succeeds it tells the parent exactly
     * where to resume. A wrong closer or a missing closer returns a failure index that propagates
     * outward. The top-level call can only succeed at the end of the input. To avoid unbounded Java
     * recursion, the entry point uses a primitive array stack for inputs longer than 512
     * characters.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Balanced groups are nested and may be followed by siblings. A call frame records the one
     * closer that can end its own group.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>For {@code s.length() > MAX_RECURSIVE_LENGTH}, delegate to {@link ArrayStack}.</li>
     *   <li>Otherwise start {@code parseGroups(s, 0, NO_CLOSER)}.</li>
     *   <li>Scan until an opener recurses, a matching closer returns the next index, or an error
     *       returns {@code -1}.</li>
     *   <li>Accept only if the top-level return equals {@code s.length()}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code index++} consumes a character before the recursive or closing decision.</li>
     *   <li>With no expected closer, any non-opening character is rejected. At end of input only
     *       the top level can succeed.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input s = "([]){}"
     * Top-level index = 0, expectedClose = NO_CLOSER.
     * '(' starts a ')' frame at 1, '[' starts a ']' frame at 2.
     * ']' returns 3, ')' returns 4. Top level starts a '}' frame at 5.
     * '}' returns 6. Top level finishes at 6.
     * Output true. If the final '}' is missing, its frame returns -1.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * A frame returns success only after each nested group succeeds and its own closer is reached.
     * The top level thereby validates the entire sequence of groups.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n) worst case for n code units. Short-input recursion can
     *       reject early.</li>
     *   <li><b>Auxiliary space complexity</b> is O(d + 1) for recursive depth d when n is at most
     *       512. The fallback uses O(n) array space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input succeeds. A stray or wrong closer fails immediately.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>The recursive framing mirrors bracket nesting and makes group boundaries explicit.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The short-input path uses Java call frames, and the long-input path always allocates an
     *       array of input length.</li>
     * </ul>
     */
    public record Recursive() {
        private static final int MAX_RECURSIVE_LENGTH = 512;

        private static int parseGroups(String s, int index, char expectedClose) {
            while (index < s.length()) {
                char bracket = s.charAt(index++);
                char closing = closingFor(bracket);
                if (closing == NO_CLOSER) {
                    return expectedClose != NO_CLOSER && bracket == expectedClose ? index : -1;
                }

                index = parseGroups(s, index, closing);
                if (index < 0) {
                    return -1;
                }
            }
            return expectedClose == NO_CLOSER ? index : -1;
        }

        public boolean isValid(String s) {
            if (s.length() > MAX_RECURSIVE_LENGTH) {
                return new ArrayStack().isValid(s);
            }
            return parseGroups(s, 0, NO_CLOSER) == s.length();
        }
    }

    /**
     * Removes adjacent matching bracket pairs until nothing remains or no progress is possible.
     *
     * <h2>Approach: Repeated Literal Pair Removal</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I repeatedly remove adjacent pairs of each bracket type. Those are the innermost groups, so
     * deleting them leaves the validity of the surrounding sequence unchanged. I run the
     * replacements for round, square, and curly pairs in that order. If the string empties it was
     * balanced. If a complete round cannot shorten it, the remaining text cannot be balanced. This
     * gives a short implementation and can repeatedly scan and copy long nested strings.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A nonempty valid bracket string always has an adjacent matching pair. Its removal preserves
     * whether the rest can be balanced.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code remaining} from the input.</li>
     *   <li>Apply literal {@code replace} operations for {@code ()}, {@code []}, and {@code {}} in
     *       order.</li>
     *   <li>Return false if the length stays constant. Otherwise repeat until empty and return
     *       true.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code reduced.length() == remaining.length()} detects a fixed point.</li>
     *   <li>A later replacement in a round can expose a pair handled by an earlier replacement,
     *       which waits until the next round.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input s = "({[]})"
     * First round removes [] and then {}, leaving "()".
     * Second round removes (), leaving "".
     * Output true. For "([)]", a full round makes no change and returns false.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every successful replacement deletes a valid complete group, whose reinsertion preserves
     * nesting. A nonempty fixed point lacks the innermost pair a valid string must contain.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n^2) worst case for length n. Repeated same-type nesting
     *       can remove only one pair per round. One full round scans O(n) characters.</li>
     *   <li><b>Auxiliary space complexity</b> is O(n) peak live string storage, with up to O(n^2)
     *       total copied characters.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>The empty string succeeds without a round. Non-bracket characters survive and
     *       eventually force failure.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Expresses the innermost-pair argument directly with literal operations.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Repeated scans and transient strings cost more than a single stack pass on deeply
     *       nested input.</li>
     * </ul>
     */
    public record Reduction() {
        public boolean isValid(String s) {
            String remaining = s;
            while (!remaining.isEmpty()) {
                String reduced = remaining.replace("()", "")
                        .replace("[]", "").replace("{}", "");
                if (reduced.length() == remaining.length()) {
                    return false;
                }
                remaining = reduced;
            }
            return true;
        }
    }

    /**
     * Validates nesting with a growable deque of closing characters.
     *
     * <h2>Approach: Deque Stack of Expected Closers</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I scan once and push the expected closing character whenever I read an opener. From there,
     * any non-opening character must match the latest expectation. I pop that expectation only when
     * one exists, and I fail immediately on a mismatch. At the end, an empty deque means every
     * opener has closed. The deque can grow with actual nesting depth, although its Character
     * elements add boxing overhead compared with a primitive stack.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The last unmatched opening determines which character can appear as the next closer.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start with an empty {@code ArrayDeque}.</li>
     *   <li>Map openings with {@code closingFor} and push the expected closer.</li>
     *   <li>Reject if a non-opening character finds an empty deque or differs from the popped
     *       value.</li>
     *   <li>Return {@code expected.isEmpty()} after scanning the full input.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code expected.push} and {@code expected.pop} operate on the same end.</li>
     *   <li>{@code isOpenTerm} and {@code matches} expose bracket classification and matching. The
     *       main scan calls {@code closingFor} directly.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input s = "{[]}["
     * Start with an empty deque. Push '}', then ']'.
     * ']' then '}' empty the deque. The final '[' pushes ']'.
     * Output false because ']' is pending.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each successful pop matches the innermost unresolved group. Rejecting underflow, mismatches,
     * and leftover entries enforces every nesting rule.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n) worst case for n code units with amortized deque growth.
     *       A leading invalid closer fails in O(1).</li>
     *   <li><b>Auxiliary space complexity</b> is O(d + 1) for peak nesting depth d.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty string succeeds. A leading closer or an unexpected character fails.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Capacity grows on demand, so shallow inputs need little working storage.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Uses boxed {@code Character} slots. A preallocated primitive array trades a larger
     *       upfront allocation for direct storage.</li>
     * </ul>
     */
    public record Solution() {
        public boolean isOpenTerm(char ch) {
            return closingFor(ch) != NO_CLOSER;
        }

        public boolean matches(char openTerm, char closeTerm) {
            return isOpenTerm(openTerm) && closingFor(openTerm) == closeTerm;
        }

        public boolean isValid(String s) {
            Deque<Character> expected = new ArrayDeque<>();
            for (int index = 0; index < s.length(); index++) {
                char bracket = s.charAt(index);
                char closing = closingFor(bracket);
                if (closing != NO_CLOSER) {
                    expected.push(closing);
                } else if (expected.isEmpty() || expected.pop() != bracket) {
                    return false;
                }
            }
            return expected.isEmpty();
        }
    }

    /**
     * <h2>Approach: Deque Stack with Configurable Bracket Pairs</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I use the configured token pairs to classify openers, then push their actual symbols onto a deque.
     * When I encounter another character, I pop the most recent opener and check whether the pair is
     * allowed. The scan succeeds only when neither mismatch nor underflow occurs and the deque is empty at
     * the end. With the default three pairs the time is linear, and the deque's storage follows nesting
     * depth.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Each closer must match the most recent unresolved opener regardless of which configured bracket pair
     * is used.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Create an empty {@code openings} deque.</li>
     *   <li>At each character, use {@code isOpenTerm()} to check the opener column in {@code TOKENS} .</li>
     *   <li>Push recognized openers. For non-openers, reject an empty stack or a pair that fails
     *       {@code matches()} .</li>
     *   <li>Return whether the deque is empty.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code openings.pop()} executes only when the deque is nonempty.</li>
     *   <li>{@code matches()} stops at the first configured entry for an opener, so repeated opener
     *       definitions use that first match.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "{[()]}", default TOKENS
     * Start: openings empty.
     * Read '{', '[', '('. Stack top first: ['(', '[', '{'].
     * Read ')', ']', '}' and pop the corresponding matching opener each time.
     * Output: true.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Under the standard token table, the deque tracks exactly the unresolved openers. Only the top can be
     * closed without breaking nesting, and acceptance requires every opener to be resolved.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + nt) worst case for n characters and t well-formed token pairs. The default
     *       t is three.</li>
     *   <li><b>Auxiliary space.</b> O(1 + d) deque references for deepest nesting d, excluding the
     *       configured token table. Output is boolean.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty strings are valid. A leading closer fails without popping.</li>
     *   <li>Malformed or null token rows can cause runtime errors if the public table is modified.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Supports caller-supplied pairs and allocates stack storage on demand.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Boxing and token scans add overhead. The public mutable table permits ambiguous opener/closer
     *       roles and malformed entries. The array stack has fixed standard-bracket semantics.</li>
     * </ul>
     */
    public class DequeBucketPair {
        public char[][] TOKENS = {{'(', ')'}, {'[', ']'}, {'{', '}'}};

        public boolean isOpenTerm(char ch) {
            for (char[] token : TOKENS) {
                if (ch == token[0]) {
                    return true;
                }
            }
            return false;
        }

        public boolean matches(char openTerm, char closeTerm) {
            for (char[] token : TOKENS) {
                if (openTerm == token[0]) {
                    return closeTerm == token[1];
                }
            }
            return false;
        }

        public boolean isValid(String s) {
            Deque<Character> openings = new ArrayDeque<>();
            for (int index = 0; index < s.length(); index++) {
                char bracket = s.charAt(index);
                if (isOpenTerm(bracket)) {
                    openings.push(bracket);
                } else if (openings.isEmpty() || !matches(openings.pop(), bracket)) {
                    return false;
                }
            }
            return openings.isEmpty();
        }
    }

}
