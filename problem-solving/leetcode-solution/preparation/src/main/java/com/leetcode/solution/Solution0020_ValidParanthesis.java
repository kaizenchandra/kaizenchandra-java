package com.leetcode.solution;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Valid Parentheses. Here n is the length of the input string.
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
     * Stores expected closing brackets in a primitive array in O(n) time and O(n) space.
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
     * Parses nested groups in O(n) time and O(n) space, using an array stack for long strings.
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
     * Repeatedly removes adjacent matching pairs in O(n^2) time and O(n) space.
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

    /** Validates standard bracket pairs with a deque in O(n) time and O(n) space. */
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
}
