package com.leetcode.solution.besttimetobuysellstock;

import java.util.ArrayDeque;
import java.util.Deque;

/** Longest Valid Parentheses. Finds the length of the longest contiguous balanced substring. */
public class Solution0032_LongestValidParentheses {

    /** Counts unmatched parentheses in both directions in O(n) time and O(1) space. */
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

    /** Tracks unmatched indices in O(n) time and O(n) space. */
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

    /** Stores the valid suffix length ending at each index in O(n) time and O(n) space. */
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

    /** Checks possible start and end positions in O(n^2) time and O(1) space. */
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
