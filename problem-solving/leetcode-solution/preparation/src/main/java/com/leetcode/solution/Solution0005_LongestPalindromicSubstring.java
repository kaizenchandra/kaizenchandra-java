package com.leetcode.solution;

/**
 * LeetCode 5. Given a string, return a longest contiguous substring that reads the same forward
 * and backward. Any longest palindrome is valid when several have the same length.
 */
public class Solution0005_LongestPalindromicSubstring {

    /**
     * Finds a longest palindrome by expanding around each character and each gap.
     *
     * <h2>Approach</h2>
     * <p>Expand around odd and even centers.</p>
     * <h3>Interview Explanation</h3>
     * <p>Every palindrome has a center. I test both possible center types at each index and
     * expand as long as the characters match. The longest expansion covers the answer.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>At each index, expand from that character and from the gap immediately after it.</li>
     *   <li>For the longer expansion, update the best start and length if it improves the answer.</li>
     *   <li>Return the substring at the recorded bounds.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * s = "cbbd"
     * At index 1, the odd center gives "b" and the even center gives "bb".
     * Later centers do not improve the length of 2. Return "bb".
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n²) time and O(1) auxiliary space for n characters, excluding the returned substring.</p>
     */
    public record TwoPointer() {
        public String longestPalindrome(String s) {
            int bestStart = 0;
            int bestLength = 0;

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
     * Finds a longest palindrome by expanding outward from runs of equal characters.
     *
     * <h2>Approach</h2>
     * <p>Expand around maximal runs.</p>
     * <h3>Interview Explanation</h3>
     * <p>When equal characters form a run at the center of a palindrome that extends beyond
     * the run, they must extend equally on both sides of the center. The run itself also forms
     * a palindrome. I can therefore examine the whole run in a single expansion.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Find the last character in the equal-character run beginning at the current index.</li>
     *   <li>Expand from both ends of the run and record any longer palindrome.</li>
     *   <li>Resume at the first index after the original run.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * s = "abbbac"
     * The run "a" gives length 1. The run "bbb" expands to "abbba".
     * The trailing runs do not improve that result. Return "abbba".
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n²) worst-case time and O(1) auxiliary space, excluding the result. A single run
     * of n identical characters is scanned in O(n) time.</p>
     */
    public static class Solution {
        public String longestPalindrome(String s) {
            int bestStart = 0;
            int bestLength = 0;
            int runStart = 0;

            while (runStart < s.length()) {
                int runEnd = runStart;
                while (runEnd + 1 < s.length() && s.charAt(runEnd + 1) == s.charAt(runStart)) {
                    runEnd++;
                }

                int length = expand(s, runStart, runEnd);
                if (length > bestLength) {
                    int runLength = runEnd - runStart + 1;
                    bestStart = runStart - (length - runLength) / 2;
                    bestLength = length;
                }
                runStart = runEnd + 1;
            }

            return s.substring(bestStart, bestStart + bestLength);
        }
    }

    /**
     * Checks candidate substrings from longest to shortest.
     *
     * <h2>Approach</h2>
     * <p>Brute-force enumeration with inward comparisons.</p>
     * <h3>Interview Explanation</h3>
     * <p>I try candidate lengths in descending order. The first substring whose outer pairs
     * all match is a longest palindrome because every greater length has already been checked.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>For each length from n down to 1, visit every valid start.</li>
     *   <li>Compare characters from both ends toward the middle until they differ or meet.</li>
     *   <li>Return the first passing substring, or the empty string for empty input.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * s = "cbbd"
     * Length 4 fails. At length 3, "cbb" and "bbd" fail.
     * At length 2, "cb" fails and "bb" passes. Return "bb".
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n³) worst-case time across O(n²) candidates and O(1) auxiliary space,
     * excluding the result.</p>
     */
    public record BruteForceSolution() {
        public String longestPalindrome(String s) {
            for (int length = s.length(); length > 0; length--) {
                for (int start = 0; start <= s.length() - length; start++) {
                    int end = start + length - 1;
                    if (isPalindrome(s, start, end)) {
                        return s.substring(start, end + 1);
                    }
                }
            }
            return "";
        }

        private boolean isPalindrome(String s, int left, int right) {
            while (left < right) {
                if (s.charAt(left) != s.charAt(right)) {
                    return false;
                }
                left++;
                right--;
            }
            return true;
        }
    }

    /**
     * Stores whether each substring is a palindrome in a boolean table.
     *
     * <h2>Approach</h2>
     * <p>Bottom-up dynamic programming over substring lengths.</p>
     * <h3>Interview Explanation</h3>
     * <p>Matching endpoints form a palindrome when the characters inside them already form
     * one. I solve shorter ranges first and treat the empty and one-character interiors as
     * palindromes.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate a table indexed by inclusive start and end positions.</li>
     *   <li>Visit ranges in ascending length. A range is valid when its endpoints match and
     *       either its length is at most two or its interior is valid.</li>
     *   <li>Record the first valid start at each new length and return the longest range.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * s = "abba"
     * All length-1 ranges pass. At length 2, [1,2] stores true for "bb".
     * At length 4, both 'a' endpoints match and [1,2] is true. Return "abba".
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n²) time and O(n²) auxiliary space.</p>
     */
    public record DynamicProgrammingSolution() {
        public String longestPalindrome(String s) {
            int length = s.length();
            boolean[][] palindrome = new boolean[length][length];
            int bestStart = 0;
            int bestLength = 0;

            for (int size = 1; size <= length; size++) {
                for (int start = 0; start <= length - size; start++) {
                    int end = start + size - 1;
                    if (s.charAt(start) == s.charAt(end)
                            && (size <= 2 || palindrome[start + 1][end - 1])) {
                        palindrome[start][end] = true;
                        if (size > bestLength) {
                            bestStart = start;
                            bestLength = size;
                        }
                    }
                }
            }

            return s.substring(bestStart, bestStart + bestLength);
        }
    }

    /**
     * Uses palindrome symmetry to reuse previously computed expansion radii.
     *
     * <h2>Approach</h2>
     * <p>Manacher's algorithm with virtual separators.</p>
     * <h3>Interview Explanation</h3>
     * <p>I place virtual gaps between characters so odd and even palindromes use the same
     * radius calculation. Inside the palindrome that reaches farthest right, a center can
     * reuse its mirror's radius up to that boundary. Further successful comparisons extend
     * the rightmost boundary, so the total expansion work is linear.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Treat even virtual indices as gaps and odd indices as original characters.</li>
     *   <li>Seed each radius from its mirror when it lies inside the current right boundary.</li>
     *   <li>Expand, update the rightmost boundary, and record the largest radius seen.</li>
     *   <li>Map the virtual bounds back to the original string.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * s = "abba", virtual positions = [gap,a,gap,b,gap,b,gap,a,gap]
     * At virtual center 4 the radius reaches 4 and the right boundary becomes 8.
     * The original bounds are [0,4). Return "abba".
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) time and O(n) auxiliary space for the radius array.</p>
     */
    public record ManacherSolution() {
        public String longestPalindrome(String s) {
            int[] radii = new int[2 * s.length() + 1];
            int rightmostCenter = 0;
            int rightBoundary = 0;
            int bestCenter = 0;

            for (int center = 0; center < radii.length; center++) {
                int radius = 0;
                if (center < rightBoundary) {
                    int mirror = 2 * rightmostCenter - center;
                    radius = Math.min(radii[mirror], rightBoundary - center);
                }

                int left = center - radius - 1;
                int right = center + radius + 1;
                while (left >= 0 && right < radii.length && matches(s, left, right)) {
                    radius++;
                    left--;
                    right++;
                }

                radii[center] = radius;
                if (center + radius > rightBoundary) {
                    rightmostCenter = center;
                    rightBoundary = center + radius;
                }
                if (radius > radii[bestCenter]) {
                    bestCenter = center;
                }
            }

            int bestRadius = radii[bestCenter];
            return s.substring((bestCenter - bestRadius) / 2, (bestCenter + bestRadius) / 2);
        }

        private boolean matches(String s, int left, int right) {
            return left % 2 == 0 || s.charAt(left / 2) == s.charAt(right / 2);
        }
    }

    private static int expand(String s, int left, int right) {
        while (left >= 0 && right < s.length() && s.charAt(left) == s.charAt(right)) {
            left--;
            right++;
        }
        return right - left - 1;
    }
}
