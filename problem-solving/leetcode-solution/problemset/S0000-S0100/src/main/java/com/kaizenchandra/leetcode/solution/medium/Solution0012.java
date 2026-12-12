package com.kaizenchandra.leetcode.solution.medium;

/**
 * Integer to Roman for values from 1 through 3999.
 */
public class Solution0012 {

    /**
     * Greedily emits the largest available token in O(1) time and space for the given range.
     */
    public record Solution() {
        private static final RomanToken[] TOKENS = {
                new RomanToken(1000, "M"),
                new RomanToken(900, "CM"),
                new RomanToken(500, "D"),
                new RomanToken(400, "CD"),
                new RomanToken(100, "C"),
                new RomanToken(90, "XC"),
                new RomanToken(50, "L"),
                new RomanToken(40, "XL"),
                new RomanToken(10, "X"),
                new RomanToken(9, "IX"),
                new RomanToken(5, "V"),
                new RomanToken(4, "IV"),
                new RomanToken(1, "I")
        };

        public String intToRoman(int num) {
            StringBuilder result = new StringBuilder();
            for (RomanToken token : TOKENS) {
                while (num >= token.value()) {
                    result.append(token.symbol());
                    num -= token.value();
                }
            }
            return result.toString();
        }

        private record RomanToken(int value, String symbol) {
        }
    }

    /**
     * Looks up each decimal place in O(1) time and space.
     */
    public record PlaceValueLookup() {
        private static final String[] THOUSANDS = {"", "M", "MM", "MMM"};
        private static final String[] HUNDREDS = {"", "C", "CC", "CCC", "CD", "D", "DC", "DCC", "DCCC", "CM"};
        private static final String[] TENS = {"", "X", "XX", "XXX", "XL", "L", "LX", "LXX", "LXXX", "XC"};
        private static final String[] ONES = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"};

        public String intToRoman(int num) {
            return THOUSANDS[num / 1000] + HUNDREDS[num / 100 % 10] + TENS[num / 10 % 10] + ONES[num % 10];
        }
    }

    /**
     * Builds each place from its one, five, and ten symbols in O(1) time and space.
     */
    public record DigitByDigit() {
        private static void appendDigit(StringBuilder result, int digit, char one, char five, char ten) {
            if (digit == 9) {
                result.append(one).append(ten);
            } else if (digit == 4) {
                result.append(one).append(five);
            } else {
                if (digit >= 5) {
                    result.append(five);
                }
                result.repeat(one, digit % 5);
            }
        }

        public String intToRoman(int num) {
            StringBuilder result = new StringBuilder();
            result.repeat('M', num / 1000);
            appendDigit(result, num / 100 % 10, 'C', 'D', 'M');
            appendDigit(result, num / 10 % 10, 'X', 'L', 'C');
            appendDigit(result, num % 10, 'I', 'V', 'X');
            return result.toString();
        }
    }
}
