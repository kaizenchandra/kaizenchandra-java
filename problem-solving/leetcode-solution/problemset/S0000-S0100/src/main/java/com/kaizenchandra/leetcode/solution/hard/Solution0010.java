package com.kaizenchandra.leetcode.solution.hard;

/**
 * Regular Expression Matching. Here m is the text length and n is the pattern length.
 */
public class Solution0010 {

    private static boolean hasStar(String pattern, int index) {
        return index + 1 < pattern.length() && pattern.charAt(index + 1) == '*';
    }

    private static boolean matchesCharacter(char textCharacter, char patternCharacter) {
        return patternCharacter == '.' || patternCharacter == textCharacter;
    }

    private static void matchEmptyText(String pattern, boolean[] row) {
        row[0] = true;
        for (int length = 2; length <= pattern.length(); length++) {
            row[length] = pattern.charAt(length - 1) == '*' && row[length - 2];
        }
    }

    private static void fillRow(String pattern, char textCharacter, boolean[] previous,
                                boolean[] current) {
        current[0] = false;
        for (int length = 1; length <= pattern.length(); length++) {
            char patternCharacter = pattern.charAt(length - 1);
            if (patternCharacter == '*') {
                // Skip the atom and star, or consume one character with the same pattern.
                current[length] = length >= 2 && (current[length - 2]
                        || (previous[length] && matchesCharacter(textCharacter, pattern.charAt(length - 2))));
            } else {
                current[length] = previous[length - 1] && matchesCharacter(textCharacter, patternCharacter);
            }
        }
    }

    /**
     * Delegates full-string matching to the Java regex engine.
     */
    public record BruteForce() {
        public boolean isMatch(String text, String pattern) {
            return text.matches(pattern);
        }
    }

    /**
     * Explores both choices at each star in O(2^(m+n)) time and O(m+n) stack space.
     */
    public record Backtracking() {
        private static boolean match(String text, String pattern, int textIndex, int patternIndex) {
            if (patternIndex == pattern.length()) {
                return textIndex == text.length();
            }

            boolean firstMatches = textIndex < text.length()
                    && matchesCharacter(text.charAt(textIndex), pattern.charAt(patternIndex));
            if (hasStar(pattern, patternIndex)) {
                return match(text, pattern, textIndex, patternIndex + 2)
                        || (firstMatches && match(text, pattern, textIndex + 1, patternIndex));
            }
            return firstMatches && match(text, pattern, textIndex + 1, patternIndex + 1);
        }

        public boolean isMatch(String text, String pattern) {
            return match(text, pattern, 0, 0);
        }
    }

    /**
     * Memoizes suffix matches in O((m + 1) * (n + 1)) time and space.
     */
    public record DynamicProg() {
        public boolean isMatch(String text, String pattern) {
            Boolean[][] memo = new Boolean[text.length() + 1][pattern.length() + 1];
            return backtrack(text, pattern, 0, 0, memo);
        }

        public boolean backtrack(String text, String pattern, int textIndex, int patternIndex,
                                 Boolean[][] memo) {
            Boolean cached = memo[textIndex][patternIndex];
            if (cached != null) {
                return cached;
            }

            boolean matches;
            if (patternIndex == pattern.length()) {
                matches = textIndex == text.length();
            } else {
                boolean firstMatches = textIndex < text.length()
                        && matchesCharacter(text.charAt(textIndex), pattern.charAt(patternIndex));
                if (hasStar(pattern, patternIndex)) {
                    matches = backtrack(text, pattern, textIndex, patternIndex + 2, memo)
                            || (firstMatches && backtrack(text, pattern, textIndex + 1, patternIndex, memo));
                } else {
                    matches = firstMatches && backtrack(text, pattern, textIndex + 1, patternIndex + 1, memo);
                }
            }

            memo[textIndex][patternIndex] = matches;
            return matches;
        }
    }

    /**
     * Fills a table of prefix matches in O((m + 1) * (n + 1)) time and space.
     */
    public record BottomUpDynamicProgramming() {
        public boolean isMatch(String text, String pattern) {
            boolean[][] matches = new boolean[text.length() + 1][pattern.length() + 1];
            matchEmptyText(pattern, matches[0]);

            for (int length = 1; length <= text.length(); length++) {
                fillRow(pattern, text.charAt(length - 1), matches[length - 1], matches[length]);
            }
            return matches[text.length()][pattern.length()];
        }
    }

    /**
     * Uses two rows of prefix matches in O((m + 1) * (n + 1)) time and O(n + 1) space.
     */
    public record OptimizeSolution() {
        public boolean isMatch(String text, String pattern) {
            boolean[] previous = new boolean[pattern.length() + 1];
            boolean[] current = new boolean[pattern.length() + 1];
            matchEmptyText(pattern, previous);

            for (int index = 0; index < text.length(); index++) {
                fillRow(pattern, text.charAt(index), previous, current);
                boolean[] completed = current;
                current = previous;
                previous = completed;
            }
            return previous[pattern.length()];
        }
    }
}
