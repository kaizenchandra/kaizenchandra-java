package com.leetcode.solution;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * LeetCode 49. Group the lowercase English strings in an array so that each group contains
 * exactly the strings that are anagrams of one another. Return the groups in any order.
 */
public class Solution0049_GroupAnagram {

    /**
     * Groups strings by the sorted order of their characters.
     *
     * <h2>Approach</h2>
     * <p>Hash map keyed by a sorted character signature.</p>
     * <h3>Interview Explanation</h3>
     * <p>Anagrams have the same multiset of letters. Sorting the letters gives that multiset
     * a canonical order, so two strings enter the same bucket exactly when their keys match.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Copy each word into a character array and sort the array.</li>
     *   <li>Create a key from the sorted characters and append the original word to its group.</li>
     *   <li>Return the groups stored in the map.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * ["eat","tea","tan","ate"] produces keys ["aet","aet","ant","aet"].
     * One valid result is [["eat","tea","ate"],["tan"]].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n(1 + k log(k + 1))) expected time and O(n(k + 1)) auxiliary space, where
     * n is the number of words and k is their maximum length. The space bound covers
     * the map and its signature keys, excluding the returned group lists.</p>
     */
    public record Solution() {
        public List<List<String>> groupAnagrams(String[] strs) {
            Map<String, List<String>> groups = new HashMap<>();
            for (String word : strs) {
                char[] letters = word.toCharArray();
                Arrays.sort(letters);
                String signature = new String(letters);
                groups.computeIfAbsent(signature, key -> new ArrayList<>()).add(word);
            }
            return new ArrayList<>(groups.values());
        }
    }

    /**
     * Groups strings by the number of occurrences of each English letter.
     *
     * <h2>Approach</h2>
     * <p>Hash map keyed by a 26-letter frequency signature.</p>
     * <h3>Interview Explanation</h3>
     * <p>The counts capture exactly what matters for anagrams. I encode them in alphabet
     * order and put a separator between counts so adjacent multi-digit counts remain distinct.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Count the occurrences of each letter in the word.</li>
     *   <li>Encode all counts in alphabet order with a separator before each field.</li>
     *   <li>Append the original word to the map bucket for that key and return all buckets.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * ["eat","tea","tan","ate"]
     * "eat", "tea", and "ate" share the nonzero counts a=1,e=1,t=1.
     * "tan" has a=1,n=1,t=1 and gets its own bucket.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n + L) expected time and O(n) auxiliary space for n words and L total characters,
     * excluding the returned group lists. The alphabet has 26 letters and each count fits
     * in a Java int, so the individual signatures have bounded size.</p>
     */
    public record FrequencySolution() {
        private static final int ALPHABET_SIZE = 26;

        public List<List<String>> groupAnagrams(String[] strs) {
            Map<String, List<String>> groups = new HashMap<>();
            for (String word : strs) {
                groups.computeIfAbsent(signatureOf(word), key -> new ArrayList<>()).add(word);
            }
            return new ArrayList<>(groups.values());
        }

        private String signatureOf(String word) {
            int[] counts = new int[ALPHABET_SIZE];
            for (int index = 0; index < word.length(); index++) {
                counts[word.charAt(index) - 'a']++;
            }

            StringBuilder signature = new StringBuilder();
            for (int count : counts) {
                signature.append('#').append(count);
            }
            return signature.toString();
        }
    }
}
