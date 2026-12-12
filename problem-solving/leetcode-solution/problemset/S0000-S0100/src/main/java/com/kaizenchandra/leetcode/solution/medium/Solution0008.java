package com.kaizenchandra.leetcode.solution.medium;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * String to Integer (atoi). Here n is the length of the input string.
 */
public class Solution0008 {

    private static int skipLeadingSpaces(String s) {
        int index = 0;
        while (index < s.length() && s.charAt(index) == ' ') {
            index++;
        }
        return index;
    }

    private static boolean isSign(char character) {
        return character == '+' || character == '-';
    }

    /**
     * Accumulates in an int in O(n) time and O(1) auxiliary space.
     */
    public record Optimize() {
        public int myAtoi(String s) {
            int index = skipLeadingSpaces(s);
            boolean negative = index < s.length() && s.charAt(index) == '-';
            if (index < s.length() && isSign(s.charAt(index))) {
                index++;
            }

            // The negative range can represent the magnitude of Integer.MIN_VALUE.
            int limit = negative ? Integer.MIN_VALUE : -Integer.MAX_VALUE;
            int multiplicationLimit = limit / 10;
            int result = 0;
            for (; index < s.length(); index++) {
                int digit = s.charAt(index) - '0';
                if (digit < 0 || digit > 9) {
                    break;
                }
                if (result < multiplicationLimit || result * 10 < limit + digit) {
                    return negative ? Integer.MIN_VALUE : Integer.MAX_VALUE;
                }
                result = result * 10 - digit;
            }
            return negative ? result : -result;
        }
    }

    /**
     * Checks a wider accumulator after each digit in O(n) time and O(1) space.
     */
    public record LongAccumulator() {
        public int myAtoi(String s) {
            int index = skipLeadingSpaces(s);
            boolean negative = index < s.length() && s.charAt(index) == '-';
            if (index < s.length() && isSign(s.charAt(index))) {
                index++;
            }

            long limit = negative ? -(long) Integer.MIN_VALUE : Integer.MAX_VALUE;
            long magnitude = 0;
            for (; index < s.length(); index++) {
                int digit = s.charAt(index) - '0';
                if (digit < 0 || digit > 9) {
                    break;
                }
                magnitude = magnitude * 10 + digit;
                if (magnitude > limit) {
                    return negative ? Integer.MIN_VALUE : Integer.MAX_VALUE;
                }
            }
            return (int) (negative ? -magnitude : magnitude);
        }
    }

    /**
     * Finds the numeric prefix with a regex and parses it in O(n) time.
     * A parse error can use O(n) space for the exception message.
     */
    public record RegexParsing() {
        private static final Pattern NUMERIC_PREFIX = Pattern.compile(" *([+-]?[0-9]+)");

        public int myAtoi(String s) {
            Matcher matcher = NUMERIC_PREFIX.matcher(s);
            if (!matcher.lookingAt()) {
                return 0;
            }

            int start = matcher.start(1);
            try {
                return Integer.parseInt(s, start, matcher.end(1), 10);
            } catch (NumberFormatException overflow) {
                return s.charAt(start) == '-' ? Integer.MIN_VALUE : Integer.MAX_VALUE;
            }
        }
    }
}
