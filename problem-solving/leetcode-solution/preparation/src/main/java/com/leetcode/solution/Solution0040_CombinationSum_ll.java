package com.leetcode.solution;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * LeetCode 40. Given positive integers that may contain duplicates and a target, return
 * every unique combination that sums to the target. Each input position can be used
 * at most once, and combinations can be returned in any order.
 */
public class Solution0040_CombinationSum_ll {

    /**
     * Skips repeated choices at the same depth of a sorted search.
     *
     * <h2>Approach</h2>
     * <p>Sorted backtracking with duplicate skipping.</p>
     * <h3>Interview Explanation</h3>
     * <p>If two equal candidates are offered at the same depth, taking the earlier one
     * already covers the combinations available from the later one. Equal values are
     * still allowed at deeper levels when they come from distinct input positions.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Sort a copy of the candidates and start with an empty path.</li>
     *   <li>At each depth, stop scanning when the current value exceeds the remainder
     *       and skip duplicates after the first occurrence in that range.</li>
     *   <li>Choose a fitting value, recurse from the next index, and undo the choice.
     *       Copy the path when the remainder reaches zero.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * candidates = [1,1,2,5,6], target = 7
     * Starting with the first 1 yields [1,1,5] and [1,6].
     * The second 1 is skipped at the root. Starting with 2 yields [2,5].
     * Return [[1,1,5],[1,6],[2,5]].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n log(n + 1) + n · 2ⁿ + S) worst-case time, where n is the input length and S
     * is the total size of the output. Auxiliary space is O(n) for the copy, path, and
     * recursion stack.</p>
     */
    public class Solution {
        public List<List<Integer>> combinationSum2(int[] candidates, int target) {
            int[] sorted = candidates.clone();
            Arrays.sort(sorted);
            List<List<Integer>> combinations = new ArrayList<>();
            search(sorted, 0, target, new ArrayList<>(), combinations);
            return combinations;
        }

        private void search(int[] candidates, int start, int remaining, List<Integer> path,
                            List<List<Integer>> combinations) {
            if (remaining == 0) {
                combinations.add(new ArrayList<>(path));
                return;
            }

            for (int index = start; index < candidates.length; index++) {
                int candidate = candidates[index];
                if (candidate > remaining) {
                    break;
                }
                if (index > start && candidate == candidates[index - 1]) {
                    continue;
                }

                path.add(candidate);
                search(candidates, index + 1, remaining - candidate, path, combinations);
                path.removeLast();
            }
        }
    }

    /**
     * Chooses how many times each distinct value appears in a combination.
     *
     * <h2>Approach</h2>
     * <p>Backtracking over candidate frequencies.</p>
     * <h3>Interview Explanation</h3>
     * <p>Once equal values form a group, the only decision that matters is how many copies of
     * that value to take. Every unique output has a single sequence of counts, with each count
     * limited by both the group's frequency and the remaining target.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Sort a copy of the candidates so equal values are adjacent.</li>
     *   <li>Find the current value's run and try between zero and the maximum affordable
     *       number of copies. For each choice, recurse at the following run.</li>
     *   <li>Copy completed paths and restore the path to its original length on return.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * candidates = [1,1,2,5,6], target = 7
     * Taking zero copies of 1 yields [2,5].
     * Taking one copy yields [1,6]. Taking both copies yields [1,1,5].
     * Each count choice is visited once.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n log(n + 1) + nP + S) time, where P is the product of {@code frequency + 1}
     * over all distinct values and S is the total size of the output. There are at most
     * O(nP) group visits and group-scanning work in total. Auxiliary space is O(n)
     * for the sorted copy, path, and recursion.</p>
     */
    public record FrequencySolution() {
        public List<List<Integer>> combinationSum2(int[] candidates, int target) {
            int[] sorted = candidates.clone();
            Arrays.sort(sorted);
            List<List<Integer>> combinations = new ArrayList<>();
            search(sorted, 0, target, new ArrayList<>(), combinations);
            return combinations;
        }

        private void search(int[] candidates, int start, int remaining, List<Integer> path,
                            List<List<Integer>> combinations) {
            if (remaining == 0) {
                combinations.add(new ArrayList<>(path));
                return;
            }
            if (start == candidates.length || candidates[start] > remaining) {
                return;
            }

            int value = candidates[start];
            int next = start + 1;
            while (next < candidates.length && candidates[next] == value) {
                next++;
            }

            int originalSize = path.size();
            int maxCopies = Math.min(next - start, remaining / value);
            search(candidates, next, remaining, path, combinations);
            for (int copies = 1; copies <= maxCopies; copies++) {
                path.add(value);
                search(candidates, next, remaining - copies * value, path, combinations);
            }
            path.subList(originalSize, path.size()).clear();
        }
    }
}
