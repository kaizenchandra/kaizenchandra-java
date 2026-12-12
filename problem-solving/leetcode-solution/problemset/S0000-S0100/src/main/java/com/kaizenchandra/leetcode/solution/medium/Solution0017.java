package com.kaizenchandra.leetcode.solution.medium;

import java.util.ArrayList;
import java.util.List;

/**
 * Letter Combinations of a Phone Number. For n digits with k combinations,
 * each approach takes O(1 + n * k) time on inputs using digits 2 through 9.
 * Space bounds exclude the returned combinations.
 */
public class Solution0017 {

    private static final String[] KEYPAD = {
            "", "", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"
    };

    private static String[] choicesFor(String digits) {
        String[] choices = new String[digits.length()];
        for (int index = 0; index < choices.length; index++) {
            String letters = KEYPAD[digits.charAt(index) - '0'];
            if (letters.isEmpty()) {
                return new String[0];
            }
            choices[index] = letters;
        }
        return choices;
    }

    /**
     * Builds one combination at a time with O(n) space.
     */
    public record Solution() {
        private static void backtrack(String[] choices, int index, char[] combination, List<String> combinations) {
            if (index == choices.length) {
                combinations.add(new String(combination));
                return;
            }

            String letters = choices[index];
            for (int letter = 0; letter < letters.length(); letter++) {
                combination[index] = letters.charAt(letter);
                backtrack(choices, index + 1, combination, combinations);
            }
        }

        public List<String> letterCombinations(String digits) {
            String[] choices = choicesFor(digits);
            List<String> combinations = new ArrayList<>();
            if (choices.length > 0) {
                backtrack(choices, 0, new char[choices.length], combinations);
            }
            return combinations;
        }
    }

    /**
     * Extends all prefixes one digit at a time with O(n * k) space for intermediate prefixes.
     */
    public record BreadthFirst() {
        public List<String> letterCombinations(String digits) {
            String[] choices = choicesFor(digits);
            List<String> combinations = new ArrayList<>();
            if (choices.length == 0) {
                return combinations;
            }

            combinations.add("");
            for (String letters : choices) {
                List<String> next = new ArrayList<>();
                for (String prefix : combinations) {
                    for (int letter = 0; letter < letters.length(); letter++) {
                        next.add(prefix + letters.charAt(letter));
                    }
                }
                combinations = next;
            }
            return combinations;
        }
    }

    /**
     * Enumerates letter indices with O(n) space and no recursion.
     */
    public record MixedRadix() {
        public List<String> letterCombinations(String digits) {
            String[] choices = choicesFor(digits);
            List<String> combinations = new ArrayList<>();
            if (choices.length == 0) {
                return combinations;
            }

            int[] letterIndices = new int[choices.length];
            char[] combination = new char[choices.length];
            for (int index = 0; index < choices.length; index++) {
                combination[index] = choices[index].charAt(0);
            }

            while (true) {
                combinations.add(new String(combination));
                // Advance the rightmost letter and carry left when a position wraps.
                int index = choices.length - 1;
                while (index >= 0) {
                    String letters = choices[index];
                    int nextLetter = letterIndices[index] + 1;
                    if (nextLetter < letters.length()) {
                        letterIndices[index] = nextLetter;
                        combination[index] = letters.charAt(nextLetter);
                        break;
                    }
                    letterIndices[index] = 0;
                    combination[index] = letters.charAt(0);
                    index--;
                }
                if (index < 0) {
                    return combinations;
                }
            }
        }
    }
}
