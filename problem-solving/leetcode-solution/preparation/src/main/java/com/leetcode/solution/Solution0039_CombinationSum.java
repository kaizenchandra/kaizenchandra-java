package com.leetcode.solution;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * LeetCode 39. Given distinct positive integers and a target, return every unique combination
 * that sums to the target. A candidate can be used any number of times, and combinations can
 * be returned in any order.
 */
public class Solution0039_CombinationSum {

    /**
     * Builds combinations by keeping candidate indices in nondecreasing order.
     *
     * <h2>Approach</h2>
     * <p>Backtracking with a start index.</p>
     * <h3>Interview Explanation</h3>
     * <p>I only choose from the current candidate index onward, so every combination has one
     * search order. I pass the chosen index back into the search to allow that value to repeat.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Begin with the full target, a start index of zero, and an empty path.</li>
     *   <li>When the remainder reaches zero, copy the path into the result.</li>
     *   <li>For each fitting candidate from the start index, choose it, recurse from its
     *       own index, and remove it from the path before trying the next candidate.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * candidates = [2,3,6,7], target = 7
     * The path [2,2,2] leaves 1 and stops. From [2,2], choosing 3 yields [2,2,3].
     * The root choice 7 yields [7]. Return [[2,2,3],[7]].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(nB + S) time, where n is the number of candidates, D is the target divided by
     * the smallest candidate rounded down, B is the binomial coefficient C(n + D, D),
     * and S is the total size of the returned combinations. There are at most B search
     * prefixes. Auxiliary space is O(D) for the recursion and current path.</p>
     */
    public class Solution {
        public List<List<Integer>> combinationSum(int[] candidates, int target) {
            List<List<Integer>> combinations = new ArrayList<>();
            search(candidates, 0, target, new ArrayList<>(), combinations);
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
                if (candidate <= remaining) {
                    path.add(candidate);
                    search(candidates, index, remaining - candidate, path, combinations);
                    path.removeLast();
                }
            }
        }
    }

    /**
     * Searches by either taking the current value again or moving to a larger value.
     *
     * <h2>Approach</h2>
     * <p>Include-or-skip backtracking with sorted candidates.</p>
     * <h3>Interview Explanation</h3>
     * <p>At each index I decide whether to use another copy of the value or move on from
     * it altogether. Sorting lets me stop as soon as the smallest available value is
     * larger than the remainder.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Sort a copy of the candidates and start with an empty path.</li>
     *   <li>Copy completed paths. Stop a branch if the candidates are exhausted or the
     *       smallest available value exceeds the remainder.</li>
     *   <li>Take the current value and recurse at the same index. Then undo the choice
     *       and recurse at the next index with the original remainder.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * candidates = [3,2], target = 7, sorted = [2,3]
     * Take 2 twice. A third 2 leaves 1 and stops.
     * Skip 2 from the path [2,2], then take 3 to reach 0. Return [[2,2,3]].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n log(n + 1) + nB + S) time, where n, B, D, and S are as in {@link Solution}.
     * Each chosen prefix can be followed by up to n skip decisions. Auxiliary space is
     * O(n + D) for the copy, recursion, and path, excluding the output.</p>
     */
    public record IncludeExcludeSolution() {
        public List<List<Integer>> combinationSum(int[] candidates, int target) {
            int[] sorted = candidates.clone();
            Arrays.sort(sorted);
            List<List<Integer>> combinations = new ArrayList<>();
            search(sorted, 0, target, new ArrayList<>(), combinations);
            return combinations;
        }

        private void search(int[] candidates, int index, int remaining, List<Integer> path,
                            List<List<Integer>> combinations) {
            if (remaining == 0) {
                combinations.add(new ArrayList<>(path));
                return;
            }
            if (index == candidates.length || candidates[index] > remaining) {
                return;
            }

            int candidate = candidates[index];
            path.add(candidate);
            search(candidates, index, remaining - candidate, path, combinations);
            path.removeLast();
            search(candidates, index + 1, remaining, path, combinations);
        }
    }

    /**
     * Builds combinations for smaller sums before using them to reach the target.
     *
     * <h2>Approach</h2>
     * <p>Bottom-up dynamic programming with a list of combinations per sum.</p>
     * <h3>Interview Explanation</h3>
     * <p>I process candidates one at a time so a combination is only built in candidate order.
     * Within a candidate's pass, increasing sum order lets a combination that already uses the
     * candidate grow by one more copy.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Create a bucket for each sum from zero through the target and seed zero
     *       with the empty combination.</li>
     *   <li>For each candidate, visit sums from that value through the target. Copy each
     *       combination at {@code sum - candidate}, append the candidate, and store it at
     *       {@code sum}.</li>
     *   <li>Return the bucket for the target.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * candidates = [2,3], target = 7
     * The pass for 2 builds [2], [2,2], [2,2,2] in buckets 2,4,6.
     * The pass for 3 extends the entry in bucket 4 to [2,2,3] in bucket 7.
     * Return [[2,2,3]].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O((n + 1)(T + 1) + P) time and O(T + P) space including the result, where n is the
     * candidate count, T is the target, and P counts all stored combinations and their elements
     * across the buckets.</p>
     */
    public record DynamicProgrammingSolution() {
        public List<List<Integer>> combinationSum(int[] candidates, int target) {
            List<List<List<Integer>>> combinationsBySum = new ArrayList<>(target + 1);
            for (int sum = 0; sum <= target; sum++) {
                combinationsBySum.add(new ArrayList<>());
            }
            combinationsBySum.getFirst().add(List.of());

            for (int candidate : candidates) {
                for (int sum = candidate; sum <= target; sum++) {
                    for (List<Integer> prefix : combinationsBySum.get(sum - candidate)) {
                        List<Integer> combination = new ArrayList<>(prefix.size() + 1);
                        combination.addAll(prefix);
                        combination.add(candidate);
                        combinationsBySum.get(sum).add(combination);
                    }
                }
            }

            return combinationsBySum.get(target);
        }
    }
}
