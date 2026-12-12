package com.leetcode.solution;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Generate Parentheses. C(n) is the number of balanced strings of n pairs. */
public class Solution0022_GenerateParentheses {

    /** Extends only valid prefixes in O(1 + n * C(n)) time and O(n) space beyond the output. */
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

    /** Generates all bracket strings and tests each in O(1 + n * 4^n) time and O(n) extra space. */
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

    /** Expands valid prefixes by length in O(1 + n * C(n)) time and space. */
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

        private record Prefix(String text, int left, int right) {
        }
    }

    /** Builds strings from smaller groups in O(1 + n * C(n)) time and space. */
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
