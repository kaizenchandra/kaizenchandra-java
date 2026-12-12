package com.kaizenchandra.leetcode.solution.easy;

import java.util.Map;

/**
 * Roman to Integer for valid Roman numerals. Here n is the input length.
 */
public class Solution0013 {

    private static int valueOf(char symbol) {
        return switch (symbol) {
            case 'I' -> 1;
            case 'V' -> 5;
            case 'X' -> 10;
            case 'L' -> 50;
            case 'C' -> 100;
            case 'D' -> 500;
            case 'M' -> 1000;
            default -> throw new IllegalArgumentException("Unknown Roman numeral symbol " + symbol);
        };
    }

    /**
     * Scans left to right with one-symbol lookahead in O(n) time and O(1) space.
     */
    public record Solution() {
        public int romanToInt(String s) {
            int total = 0;
            for (int index = 0; index < s.length(); index++) {
                int value = valueOf(s.charAt(index));
                boolean subtract = index + 1 < s.length() && value < valueOf(s.charAt(index + 1));
                total += subtract ? -value : value;
            }
            return total;
        }
    }

    /**
     * Scans right to left using the value already read in O(n) time and O(1) space.
     */
    public record RightToLeft() {
        public int romanToInt(String s) {
            int total = 0;
            int nextValue = 0;
            for (int index = s.length() - 1; index >= 0; index--) {
                int value = valueOf(s.charAt(index));
                total += value < nextValue ? -value : value;
                nextValue = value;
            }
            return total;
        }
    }

    /**
     * Reads subtractive pairs as tokens in O(n) time and O(1) auxiliary space.
     */
    public record TokenParsing() {
        private static final Map<String, Integer> SUBTRACTIVE_VALUES = Map.of(
                "IV", 4, "IX", 9, "XL", 40, "XC", 90, "CD", 400, "CM", 900
        );

        public int romanToInt(String s) {
            int total = 0;
            int index = 0;
            while (index < s.length()) {
                if (index + 1 < s.length()) {
                    Integer pairValue = SUBTRACTIVE_VALUES.get(s.substring(index, index + 2));
                    if (pairValue != null) {
                        total += pairValue;
                        index += 2;
                        continue;
                    }
                }
                total += valueOf(s.charAt(index));
                index++;
            }
            return total;
        }
    }
}
