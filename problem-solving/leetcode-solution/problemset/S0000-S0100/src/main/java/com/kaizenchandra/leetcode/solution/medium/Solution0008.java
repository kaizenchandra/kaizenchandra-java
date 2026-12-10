package com.kaizenchandra.leetcode.solution.medium;

public class Solution0008 {
    record Solution() {
        public int myAtoi(String s){
            int index = 0;
            int result = 0;
            boolean negative = false;
            // skip leading ascii spaces
            while (index < s.length() && s.charAt(index) == ' ') index++;

            // read optional sign
            if (index < s.length()) {
                char sign = s.charAt(index);
                if (sign == '+' || sign == '-') {
                    negative = sign == '-';
                    index++;
                }
            }
            while (index < s.length()) {
                char currentChar = s.charAt(index);
                if (currentChar < '0' || currentChar > '9') break;
                int digit = currentChar - '0';
                if (result > (Integer.MAX_VALUE - digit) / 10) {
                    return negative ? Integer.MIN_VALUE : Integer.MAX_VALUE;
                }
                result = result * 10 + digit;
                index++;
            }
            return negative ? -result : result;
        }
    }
}
