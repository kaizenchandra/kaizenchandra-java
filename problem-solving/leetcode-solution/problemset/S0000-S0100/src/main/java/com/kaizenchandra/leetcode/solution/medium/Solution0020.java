package com.kaizenchandra.leetcode.solution.medium;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * LeetCode 20. Valid Parentheses.
 * Checks that brackets are paired and properly nested.
 *
 * @see <a href="https://leetcode.com/problems/valid-parentheses/description/">LeetCode problem</a>
 */
public class Solution0020 {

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
     * <h2>Approach: Primitive Stack of Expected Closing Brackets</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I scan from left to right, pushing the closing bracket I expect for each opener. When I see a
     * closer, I can compare it directly against the top expectation. An empty stack or different closer
     * invalidates the string. After the scan, a nonempty stack means some openers never closed. This uses
     * linear time and a preallocated primitive array for the stack.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Proper nesting is last-in, first-out, so only the latest unresolved opener determines the next
     * acceptable closer.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate {@code expected} with capacity {@code s.length()} and set {@code size = 0} .</li>
     *   <li>Map each opener to its closer with {@code closingFor()} and push it.</li>
     *   <li>For other characters, reject underflow or a mismatched pop.</li>
     *   <li>Accept if the stack is empty at the end.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code expected[size++]} stores the next pending closer.</li>
     *   <li>The left side of {@code size == 0 || expected[--size] != bracket} prevents an out-of-bounds
     *       pop.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "([)]"
     * Start: size = 0.
     * Read '(' and '[', so expected from bottom to top is [')', ']'].
     * Read ')', pop ']'. Mismatch, so stop before the final ']'.
     * Output: false.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The stack records exactly the closing symbols required for unfinished groups, ordered by recency. A
     * valid closer must resolve the top, and ending with an empty stack resolves every group.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n) for n characters, including array allocation even when a mismatch is
     *       early.</li>
     *   <li><b>Auxiliary space.</b> O(1 + n) for the primitive stack. Output is boolean.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input returns true. A closer without an opener fails immediately.</li>
     *   <li>Characters outside the standard bracket alphabet also fail.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids boxing and matches a closer with one direct array comparison.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Allocates the whole input length even for shallow nesting. A deque can grow only as far as the
     *       maximum depth encountered.</li>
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
     * <h2>Approach: Recursive Group Parsing with an Iterative Length Fallback</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I treat each opener as the start of a nested group and recurse with the closer it must eventually
     * see. A successful group returns the index just past its closer, which lets the caller continue with
     * the following group. An unexpected closer or unfinished inner group returns a failure sentinel. At
     * the root I require the full string to be consumed. For strings over the configured length, I switch
     * to the primitive array stack to avoid unbounded recursion.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The bracket grammar is a sequence of groups, and each group is valid only when its interior is valid
     * and its closing character matches.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Use {@code ArrayStack} for lengths above {@code MAX_RECURSIVE_LENGTH} .</li>
     *   <li>Otherwise start {@code parseGroups()} at zero with the root sentinel.</li>
     *   <li>On an opener, recurse with its expected closer. On a closer, check it against the current
     *       expectation.</li>
     *   <li>Propagate {@code -1} on failure and accept only when the root parser returns the string
     *       length.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code index++} consumes the current bracket before recursion or the closer check.</li>
     *   <li>{@code NO_CLOSER} marks the top-level call, where any closer is unexpected.</li>
     *   <li>Reaching the end succeeds only for that root call.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "([]){}"
     * Start: parseGroups(0, NO_CLOSER). Read '(' and recurse at 1 expecting ')'.
     * Read '[' and recurse at 2 expecting ']'. Match ']' and return 3.
     * Match ')' and return 4. Root reads '{', then the child reads '}' and returns 6.
     * Root reaches the end and returns 6.
     * Output: true.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each call consumes a sequence of valid nested groups and checks exactly its own closing symbol. The
     * root accepts only a complete top-level sequence, and the fallback maintains the equivalent
     * pending-closer stack.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n) worst case for n characters on either path.</li>
     *   <li><b>Auxiliary space.</b> O(1 + d) recursion frames for nested depth d on strings of at most 512
     *       units. Longer inputs allocate O(n) primitive stack space. Output is boolean.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input succeeds in the root call. Missing, mismatched, and unexpected closers fail.</li>
     *   <li>The fallback threshold is based on length, even for a shallow input.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Mirrors the nesting grammar, with capped recursive input length.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The recursive path spends a stack frame per nested group. The fallback trades frame depth for
     *       a full-size array.</li>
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
     * <h2>Approach: Repeated Elimination of Adjacent Matching Pairs</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I simplify the string by removing adjacent matching pairs. I remove parentheses first, then square
     * brackets, then braces for each pass. Removing an inner pair may expose an outer pair for this pass
     * or a later one. If a pass makes no progress while characters remain, I reject. If the string
     * disappears completely, every pair was resolved. The rule is concise, though deeply nested strings
     * can require quadratic time.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * An innermost valid group is an adjacent matching pair, and removing such a pair preserves validity.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Set {@code remaining} to the input.</li>
     *   <li>Build {@code reduced} by applying the three replacements in order.</li>
     *   <li>Return false if its length did not decrease. Otherwise repeat until empty, then return true.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>Each {@code replace()} acts on literal pairs and may remove several occurrences.</li>
     *   <li>The same-length condition means no stage removed any pair.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "([[]])"
     * Start: remaining = "([[]])".
     * Pass 1 removes the innermost [] during the square-bracket step. remaining = "([])".
     * Pass 2 reduces it to "()".
     * Pass 3 removes "()".
     * Output: true.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Removing an adjacent matched pair preserves balanced nesting in either direction. A nonempty valid
     * string always has an innermost pair, so stopping with an irreducible string proves failure.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n²) worst case for n characters, with linear scans per pass and O(n) passes
     *       on deep nesting.</li>
     *   <li><b>Auxiliary space.</b> O(1 + n) live space for intermediate strings and replace buffers.
     *       Cumulative allocation can be quadratic. Output is boolean.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input returns true. A string with no adjacent pair returns false after one pass.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses one simple reduction rule and no explicit stack.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Repeated scans and string allocation can dominate nested inputs. Stack-based approaches
     *       process each character only once.</li>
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
    public class Solution {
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
