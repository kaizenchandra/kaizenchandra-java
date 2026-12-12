package com.leetcode.solution;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Longest Common Prefix. Here n is the number of strings, k is the shortest
 * length, L is the longest length, and S is the sum of lengths.
 * Space bounds exclude the returned prefix.
 */
public class Solution0014_LongestCommonPrefix {

    private static int commonPrefixLength(String first, String second, int limit) {
        int length = 0;
        while (length < limit && first.charAt(length) == second.charAt(length)) {
            length++;
        }
        return length;
    }

    /**
     * Shrinks the candidate prefix after each string in O(n + S) time and O(1) space.
     */
    public record HorizontalScanning() {
        public String longestCommonPrefix(String[] strs) {
            if (strs.length == 0) {
                return "";
            }

            String first = strs[0];
            int prefixLength = first.length();
            for (int index = 1; index < strs.length && prefixLength > 0; index++) {
                String next = strs[index];
                prefixLength = commonPrefixLength(first, next, Math.min(prefixLength, next.length()));
            }
            return first.substring(0, prefixLength);
        }
    }

    /**
     * Compares one character position at a time in O(n + S) time and O(1) space.
     */
    public record VerticalScanning() {
        public String longestCommonPrefix(String[] strs) {
            if (strs.length == 0) {
                return "";
            }

            String first = strs[0];
            for (int column = 0; column < first.length(); column++) {
                char expected = first.charAt(column);
                for (int row = 1; row < strs.length; row++) {
                    String next = strs[row];
                    if (column >= next.length() || next.charAt(column) != expected) {
                        return first.substring(0, column);
                    }
                }
            }
            return first;
        }
    }

    /**
     * Merges prefixes of halves in O(n + S) time and O(log n) stack space.
     */
    public record DivideAndConquer() {
        /** Keeps the original nested entry point for binary search. */
        public record BinarySearch() {
            public String longestCommonPrefix(String[] strs) {
                return new Solution0014_LongestCommonPrefix.BinarySearch().longestCommonPrefix(strs);
            }
        }

        private static int prefixLength(String[] strs, int start, int end) {
            if (end - start == 1) {
                return strs[start].length();
            }

            int middle = start + (end - start) / 2;
            int leftLength = prefixLength(strs, start, middle);
            int rightLength = prefixLength(strs, middle, end);
            return commonPrefixLength(strs[start], strs[middle], Math.min(leftLength, rightLength));
        }

        public String longestCommonPrefix(String[] strs) {
            if (strs.length == 0) {
                return "";
            }
            return strs[0].substring(0, prefixLength(strs, 0, strs.length));
        }
    }

    /**
     * Searches prefix lengths in O(n + nk log(k + 1)) time and O(1) space.
     */
    public record BinarySearch() {
        private static boolean hasPrefixOfLength(String[] strs, int length) {
            String first = strs[0];
            for (int index = 1; index < strs.length; index++) {
                if (!strs[index].regionMatches(0, first, 0, length)) {
                    return false;
                }
            }
            return true;
        }

        public String longestCommonPrefix(String[] strs) {
            if (strs.length == 0) {
                return "";
            }

            int low = 0;
            int high = strs[0].length();
            for (String str : strs) {
                high = Math.min(high, str.length());
            }
            while (low < high) {
                int candidate = high - (high - low) / 2;
                if (hasPrefixOfLength(strs, candidate)) {
                    low = candidate;
                } else {
                    high = candidate - 1;
                }
            }
            return strs[0].substring(0, low);
        }
    }

    /**
     * Compares the sorted endpoints in O(n + nL log(n + 1)) time and O(n) space.
     */
    public record Sorting() {
        public String longestCommonPrefix(String[] strs) {
            if (strs.length == 0) {
                return "";
            }

            String[] sorted = strs.clone();
            Arrays.sort(sorted);
            String first = sorted[0];
            String last = sorted[sorted.length - 1];
            int prefixLength = commonPrefixLength(first, last, Math.min(first.length(), last.length()));
            return first.substring(0, prefixLength);
        }
    }

    /**
     * Walks a trie to its first branch or word ending in O(n + S) expected time and O(S + 1) space.
     */
    public record Trie() {
        public String longestCommonPrefix(String[] strs) {
            if (strs.length == 0) {
                return "";
            }

            TrieNode root = new TrieNode();
            for (String str : strs) {
                TrieNode node = root;
                for (int index = 0; index < str.length(); index++) {
                    node = node.children.computeIfAbsent(str.charAt(index), character -> new TrieNode());
                }
                node.endOfWord = true;
            }

            String first = strs[0];
            TrieNode node = root;
            int prefixLength = 0;
            while (!node.endOfWord && node.children.size() == 1) {
                node = node.children.get(first.charAt(prefixLength));
                prefixLength++;
            }
            return first.substring(0, prefixLength);
        }

        private static final class TrieNode {
            private final Map<Character, TrieNode> children = new HashMap<>();
            private boolean endOfWord;
        }
    }
}
