package com.leetcode.solution;

import java.util.*;

public class S0127_WordLadder {
    public int ladderLength(String beginWord, String endWord, List<String> wordList) {
        Set<String> set = new HashSet<>(wordList);

        if (!set.contains(endWord)) {
            return 0;
        }

        Set<String> forward = new HashSet<>();
        Set<String> backward = new HashSet<>();

        forward.add(beginWord);
        backward.add(endWord);

        set.remove(beginWord);
        set.remove(endWord);

        int count = 1;

        while (!forward.isEmpty() && !backward.isEmpty()) {

            if (forward.size() > backward.size()) {
                Set<String> temp = forward;
                forward = backward;
                backward = temp;
            }

            Set<String> nextLevel = new HashSet<>();

            for (String word : forward) {

                StringBuilder sb = new StringBuilder(word);

                for (int i = 0; i < word.length(); i++) {
                    for (char c = 'a'; c <= 'z'; c++) {

                        if (c == word.charAt(i)) {
                            continue;
                        }

                        sb.setCharAt(i, c);

                        String newWord = sb.toString();

                        if (backward.contains(newWord)) {
                            return count + 1;
                        }

                        if (set.remove(newWord)) {
                            nextLevel.add(newWord);
                        }
                    }

                    sb.setCharAt(i, word.charAt(i));
                }
            }

            forward = nextLevel;
            count++;
        }

        return 0;
    }
    class Solution {
        public int ladderLength(String beginWord, String endWord, List<String> wordList) {

            // Create a set of all words in the word list for quick lookup.
            Set<String> wordSet = new HashSet<>(wordList);

            // If endWord is not in the word set, no valid transformation exists.
            if (!wordSet.contains(endWord)) {
                return 0;
            }

            // Use a queue to perform BFS (Breadth-First Search).
            Queue<String> wordQueue = new LinkedList<>();

            // Start BFS with the beginWord.
            wordQueue.add(beginWord);

            // Distance from the beginWord (initially 1 since beginWord is counted).
            int distance = 1;

            // BFS loop: continue until the queue is empty.
            while (!wordQueue.isEmpty()) {
                int size = wordQueue.size();

                // Process each word in the current level.
                for (int i = 0; i < size; i++) {
                    String currWord = wordQueue.poll();

                    // If the current word is the endWord, return the distance.
                    if (Objects.requireNonNull(currWord).equals(endWord)) {
                        return distance;
                    }

                    // Try changing each character in the current word.
                    for (int j = 0; j < currWord.length(); j++) {
                        char[] temp = currWord.toCharArray();

                        // Replace the character at index j with every letter from 'a' to 'z'.
                        for (char c = 'a'; c <= 'z'; c++) {
                            temp[j] = c;
                            String newWord = new String(temp);

                            // If the new word is in the word set, add it to the queue.
                            if (wordSet.contains(newWord)) {
                                wordQueue.add(newWord);
                                wordSet.remove(newWord); // Remove to prevent revisiting.
                            }
                        }
                    }
                }

                // Increment distance after processing the current level.
                distance++;
            }

            // If no transformation sequence leads to the endWord, return 0.
            return 0;
        }
    }
}
