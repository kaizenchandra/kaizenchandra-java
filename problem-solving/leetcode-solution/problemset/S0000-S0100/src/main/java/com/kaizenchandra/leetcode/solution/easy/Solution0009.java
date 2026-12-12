package com.kaizenchandra.leetcode.solution.easy;

/**
 * Palindrome Number. Here d is the number of decimal digits.
 */
public class Solution0009 {

    /**
     * Reverses every digit in O(d) time and O(1) auxiliary space.
     */
    public record Solution() {
        private static long reverseDigits(int number) {
            long reversed = 0;
            while (number != 0) {
                reversed = reversed * 10 + number % 10;
                number /= 10;
            }
            return reversed;
        }

        public boolean isPalindrome(int x) {
            return x >= 0 && reverseDigits(x) == x;
        }

        /**
         * Reverses the digits and narrows the result to an int.
         */
        public int reverseNumber(int number) {
            return (int) reverseDigits(number);
        }
    }

    /**
     * Compares digits of the decimal string in O(d) time and O(d) space.
     */
    public record StringComparison() {
        public boolean isPalindrome(int x) {
            if (x < 0) {
                return false;
            }

            String digits = Integer.toString(x);
            for (int left = 0, right = digits.length() - 1; left < right; left++, right--) {
                if (digits.charAt(left) != digits.charAt(right)) {
                    return false;
                }
            }
            return true;
        }
    }

    /**
     * Compares the outermost digits arithmetically in O(d) time and O(1) space.
     */
    public record DigitComparison() {
        public boolean isPalindrome(int x) {
            if (x < 0) {
                return false;
            }

            int place = 1;
            while (x / place >= 10) {
                place *= 10;
            }
            while (place > 1) {
                if (x / place != x % 10) {
                    return false;
                }
                x = (x % place) / 10;
                place /= 100;
            }
            return true;
        }
    }

    /**
     * Reverses only the lower half in O(d) time and O(1) space.
     */
    public record HalfReversal() {
        public boolean isPalindrome(int x) {
            if (x < 0 || (x != 0 && x % 10 == 0)) {
                return false;
            }

            int reversed = 0;
            while (x > reversed) {
                reversed = reversed * 10 + x % 10;
                x /= 10;
            }

            // Divide by ten to ignore the middle digit for odd-length inputs.
            return x == reversed || x == reversed / 10;
        }
    }
}
