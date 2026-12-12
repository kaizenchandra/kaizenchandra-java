package com.leetcode.solution;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0003;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Longest Substring Without Repeating Characters. Windows use Java char values.
 * A is the size of the char alphabet and n is the input length.
 */
public class Solution0003_LongestSubstringWithoutRepeatingChar {
    private static final int CHAR_RANGE = Character.MAX_VALUE + 1;

    /** Shrinks a window using a boolean table in O(n + A) time and O(A) space. */
    public record BooleanArray() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            boolean[] seen = new boolean[CHAR_RANGE];

            int bestLength = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                while (seen[c]) {
                    seen[s.charAt(left++)] = false;
                }

                seen[c] = true;
                bestLength = Math.max(bestLength, right - left + 1);
            }

            return bestLength;
        }
    }

    /** Jumps past repeats using a last-seen table in O(n + A) time and O(A) space. */
    public record IntegerArray() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            int[] lastSeen = new int[CHAR_RANGE];

            int bestLength = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                left = Math.max(left, lastSeen[c]);
                lastSeen[c] = right + 1;

                bestLength = Math.max(bestLength, right - left + 1);
            }

            return bestLength;
        }
    }

    /** Shrinks a window using a hash set in O(n) expected time and O(min(n, A)) space. */
    public record SetSolution() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            Set<Character> seen = new HashSet<>();

            int bestLength = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                while (seen.contains(c)) {
                    seen.remove(s.charAt(left++));
                }

                seen.add(c);
                bestLength = Math.max(bestLength, right - left + 1);
            }

            return bestLength;
        }
    }

    /** Jumps past repeats using a map in O(n) expected time and O(min(n, A)) space. */
    public record MapSolution() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            Map<Character, Integer> lastSeen = new HashMap<>();

            int bestLength = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                Integer previous = lastSeen.put(c, right + 1);

                if (previous != null) {
                    left = Math.max(left, previous);
                }

                bestLength = Math.max(bestLength, right - left + 1);
            }

            return bestLength;
        }
    }

    /** Tries each start index in O(n^2) expected time and O(min(n, A)) space. */
    public record BruteForce() implements LeetcodeProblem0003 {
        @Override
        public int lengthOfLongestSubstring(String s) {
            int bestLength = 0;
            for (int start = 0; start < s.length(); start++) {
                Set<Character> seen = new HashSet<>();
                int end = start;
                while (end < s.length() && seen.add(s.charAt(end))) {
                    end++;
                }
                bestLength = Math.max(bestLength, end - start);
            }
            return bestLength;
        }
    }
}
