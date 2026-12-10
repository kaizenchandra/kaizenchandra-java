package com.kaizenchandra.leetcode.solution.medium;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0005;

public class Solution0005 {
    record BruteForce() implements LeetcodeProblem0005 {

        @Override
        public String longestPalindrome(String s) {
            int n = s.length();
            int start = 0;
            int maxLen = 1;
            for (int left = 0; left < n; left++) {
                for (int right = left; right < n; right++) {
                    int len = right - left + 1;
                    if (len > maxLen && isPalindrome(s, left, right)) {
                        start = left;
                        maxLen = len;
                    }
                }
            }
            return s.substring(start, start + maxLen);
        }

        private boolean isPalindrome(String s, int left, int right) {
            while (left < right) {
                if (s.charAt(left++) != s.charAt(right--)) return false;

            }
            return true;
        }
    }

    record DynamicProg() implements LeetcodeProblem0005 {
        @Override
        public String longestPalindrome(String s) {
            int n = s.length();
            boolean[][] dp = new boolean[n][n];

            int start = 0;
            int maxLength = 1;

            for (int left = n - 1; left >= 0; left--) {
                for (int right = left; right < n; right++) {

                    dp[left][right] =
                            s.charAt(left) == s.charAt(right)
                                    && (right - left <= 2
                                    || dp[left + 1][right - 1]);

                    int length = right - left + 1;

                    if (dp[left][right] && length > maxLength) {
                        start = left;
                        maxLength = length;
                    }
                }
            }

            return s.substring(start, start + maxLength);
        }
    }

    record ExpandAroundCenter() implements LeetcodeProblem0005 {
        @Override
        public String longestPalindrome(String s) {
            int start = 0;
            int maxLength = 1;

            for (int i = 0; i < s.length(); i++) {

                int oddLength = expand(s, i, i);
                int evenLength = expand(s, i, i + 1);

                int length = Math.max(oddLength, evenLength);

                if (length > maxLength) {
                    start = i - (length - 1) / 2;
                    maxLength = length;
                }
            }

            return s.substring(start, start + maxLength);
        }

        private int expand(String s, int left, int right) {

            while (left >= 0 && right < s.length()
                    && s.charAt(left) == s.charAt(right)) {

                left--;
                right++;
            }

            return right - left - 1;
        }
    }

    record ManacherAlgo() implements LeetcodeProblem0005 {

        @Override
        public String longestPalindrome(String s) {
            String transformed = transform(s);
            int n = transformed.length();

            int[] palindromeRadii = new int[n];

            int center = 0;
            int rightBoundary = 0;

            for (int i = 0; i < n; i++) {
                int mirror = 2 * center - i;

                // Reuse the previously computed palindrome radius
                if (i < rightBoundary) {
                    palindromeRadii[i] = Math.min(
                            rightBoundary - i,
                            palindromeRadii[mirror]
                    );
                }

                // Expand around the current center
                int left = i - palindromeRadii[i] - 1;
                int right = i + palindromeRadii[i] + 1;

                while (left >= 0 && right < n
                        && transformed.charAt(left) == transformed.charAt(right)) {

                    palindromeRadii[i]++;
                    left--;
                    right++;
                }

                // Update the rightmost-reaching palindrome
                if (i + palindromeRadii[i] > rightBoundary) {
                    center = i;
                    rightBoundary = i + palindromeRadii[i];
                }
            }

            // Find the longest palindrome
            int maxLength = 0;
            int centerIndex = 0;

            for (int i = 0; i < n; i++) {
                if (palindromeRadii[i] > maxLength) {
                    maxLength = palindromeRadii[i];
                    centerIndex = i;
                }
            }

            // Map the transformed index to the original string
            int startIndex = (centerIndex - maxLength) / 2;

            return s.substring(startIndex, startIndex + maxLength);
        }

        private String transform(String s) {
            StringBuilder transformed = new StringBuilder(2 * s.length() + 1);

            transformed.append('#');

            for (int i = 0; i < s.length(); i++) {
                transformed.append(s.charAt(i)).append('#');
            }

            return transformed.toString();
        }
    }
}
