package com.kaizenchandra.leetcode.solution.medium;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0005;

/**
 * Longest Palindromic Substring. Here n is the length of the input string.
 * Auxiliary space excludes the returned substring.
 * Manacher and its legacy alias accept an empty string.
 */
public class Solution0005 {

    /**
     * Checks candidate substrings in O(n^3) time and O(1) auxiliary space.
     */
    public record BruteForce() implements LeetcodeProblem0005 {
        private static boolean isPalindrome(String s, int left, int right) {
            while (left < right) {
                if (s.charAt(left) != s.charAt(right)) {
                    return false;
                }
                left++;
                right--;
            }
            return true;
        }

        @Override
        public String longestPalindrome(String s) {
            int bestStart = 0;
            int bestLength = 1;
            for (int left = 0; left < s.length(); left++) {
                for (int right = left + bestLength; right < s.length(); right++) {
                    if (isPalindrome(s, left, right)) {
                        bestStart = left;
                        bestLength = right - left + 1;
                    }
                }
            }
            return s.substring(bestStart, bestStart + bestLength);
        }
    }

    /**
     * Records whether each interval is a palindrome in O(n^2) time and space.
     */
    public record DynamicProg() implements LeetcodeProblem0005 {
        @Override
        public String longestPalindrome(String s) {
            int length = s.length();
            boolean[][] palindrome = new boolean[length][length];
            int bestStart = 0;
            int bestLength = 1;

            // Process larger left endpoints first so inner intervals are already known.
            for (int left = length - 1; left >= 0; left--) {
                for (int right = left; right < length; right++) {
                    int candidateLength = right - left + 1;
                    palindrome[left][right] = s.charAt(left) == s.charAt(right)
                            && (candidateLength <= 2 || palindrome[left + 1][right - 1]);
                    if (palindrome[left][right] && candidateLength > bestLength) {
                        bestStart = left;
                        bestLength = candidateLength;
                    }
                }
            }
            return s.substring(bestStart, bestStart + bestLength);
        }
    }

    /**
     * Expands odd and even centers in O(n^2) time and O(1) auxiliary space.
     */
    public record ExpandAroundCenter() implements LeetcodeProblem0005 {
        private static int expand(String s, int left, int right) {
            while (left >= 0 && right < s.length() && s.charAt(left) == s.charAt(right)) {
                left--;
                right++;
            }
            return right - left - 1;
        }

        @Override
        public String longestPalindrome(String s) {
            int bestStart = 0;
            int bestLength = 1;

            for (int center = 0; center < s.length(); center++) {
                int oddLength = expand(s, center, center);
                int evenLength = expand(s, center, center + 1);
                int length = Math.max(oddLength, evenLength);
                if (length > bestLength) {
                    bestStart = center - (length - 1) / 2;
                    bestLength = length;
                }
            }
            return s.substring(bestStart, bestStart + bestLength);
        }
    }

    /**
     * Reuses mirrored radii in O(n) time and O(n) auxiliary space.
     */
    public record Manacher() implements LeetcodeProblem0005 {
        @Override
        public String longestPalindrome(String s) {
            // Even indices act as separators, including the two ends.
            int[] radii = new int[2 * s.length() + 1];
            int center = 0;
            int rightBoundary = 0;
            int bestCenter = 0;
            int bestLength = 0;

            for (int index = 0; index < radii.length; index++) {
                int radius = 0;
                if (index < rightBoundary) {
                    int mirror = center - (index - center);
                    radius = Math.min(radii[mirror], rightBoundary - index);
                }

                int left = index - radius - 1;
                int right = index + radius + 1;
                while (left >= 0 && right < radii.length
                        && (left % 2 == 0 || s.charAt(left / 2) == s.charAt(right / 2))) {
                    radius++;
                    left--;
                    right++;
                }
                radii[index] = radius;

                if (index + radius > rightBoundary) {
                    center = index;
                    rightBoundary = index + radius;
                }
                if (radius > bestLength) {
                    bestCenter = index;
                    bestLength = radius;
                }
            }

            int bestStart = (bestCenter - bestLength) / 2;
            return s.substring(bestStart, bestStart + bestLength);
        }
    }

    /**
     * Original implementation name retained for existing callers.
     */
    public record MarcherAlgo() implements LeetcodeProblem0005 {
        private static final Manacher MANACHER = new Manacher();

        @Override
        public String longestPalindrome(String s) {
            return MANACHER.longestPalindrome(s);
        }
    }
}
