package com.kaizenchandra.leetcode.solution.medium;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0003;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Solution0003 {

    private static final int CHAR_RANGE = Character.MAX_VALUE + 1;

    public record BooleanArray() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            boolean[] seen = new boolean[CHAR_RANGE];

            int maxLen = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                while (seen[c]) {
                    seen[s.charAt(left++)] = false;
                }

                seen[c] = true;
                maxLen = Math.max(maxLen, right - left + 1);
            }

            return maxLen;
        }
    }

    public record IntegerArray() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            int[] lastSeen = new int[CHAR_RANGE];

            int maxLen = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                left = Math.max(left, lastSeen[c]);
                lastSeen[c] = right + 1;

                maxLen = Math.max(maxLen, right - left + 1);
            }

            return maxLen;
        }
    }

    public record SetSolution() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            Set<Character> seen = new HashSet<>();

            int maxLen = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                while (seen.contains(c)) {
                    seen.remove(s.charAt(left++));
                }

                seen.add(c);
                maxLen = Math.max(maxLen, right - left + 1);
            }

            return maxLen;
        }
    }

    public record MapSolution() implements LeetcodeProblem0003 {

        @Override
        public int lengthOfLongestSubstring(String s) {
            Map<Character, Integer> lastSeen = new HashMap<>();

            int maxLen = 0;
            int left = 0;

            for (int right = 0; right < s.length(); right++) {
                char c = s.charAt(right);

                Integer previous = lastSeen.put(c, right + 1);

                if (previous != null) {
                    left = Math.max(left, previous);
                }

                maxLen = Math.max(maxLen, right - left + 1);
            }

            return maxLen;
        }
    }
}