package com.leetcode.solution.sum;

/**
 * Provides three constant-space implementations for finding a target pair in sorted input.
 *
 * <h2>LeetCode 167 - Two Sum II - Input Array Is Sorted</h2>
 * <p><b>Difficulty:</b> Medium</p>
 * <p><a href="https://leetcode.com/problems/two-sum-ii-input-array-is-sorted/">Official LeetCode problem</a></p>
 *
 * <h3>Problem Statement</h3>
 * <p>
 * Find the unique pair of distinct positions whose values sum to {@code target}. Return the two
 * one-based indices in increasing order as {@code [index1, index2]}. Equal values can form the
 * pair when they occupy different positions.
 * </p>
 *
 * <h3>Example 1</h3>
 * <pre>
 * Input: numbers = [2,7,11,15], target = 9
 * Output: [1,2]
 * </pre>
 * <p>
 * Official example. Positions 1 and 2 contain 2 and 7.
 * </p>
 *
 * <h3>Example 2</h3>
 * <pre>
 * Input: numbers = [2,3,4], target = 6
 * Output: [1,3]
 * </pre>
 * <p>
 * Official example. Positions 1 and 3 contain 2 and 4.
 * </p>
 *
 * <h3>Constraints</h3>
 * <ul>
 *   <li>{@code 2 <= numbers.length <= 30_000}. The input is sorted in nondecreasing order.</li>
 *   <li>Every array value and {@code target} are between {@code -1_000} and {@code 1_000},
 *       inclusive.</li>
 *   <li>Exactly one pair exists. The solution must use constant extra space.</li>
 * </ul>
 *
 * <p>
 * The nested approaches enumerate pairs, binary-search the suffix for each complement, or narrow
 * the search with two pointers.
 * </p>
 */
public class Solution0167_TwoSum_ll {
    /**
     * Finds the matching pair by trying increasing pairs of array positions.
     *
     * <h2>Approach: Exhaustive Pair Enumeration</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I fix each possible first position and try every position after it. That gives distinct
     * elements and an ordered result by construction. I stop on the first matching sum because the
     * problem guarantees a unique solution, then convert both indices to one-based form. The loops
     * need constant space. Runtime depends on how early the pair appears, with quadratic worst-case
     * work.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The contract asks for two distinct positions. Enumerating each pair once is sufficient even
     * without using the input order.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Choose each {@code i} from zero through the penultimate index.</li>
     *   <li>For that {@code i}, visit each {@code j} from {@code i + 1} to the last index.</li>
     *   <li>On a target sum return {@code new int[]{i + 1, j + 1}}. Return an empty array if the
     *       loops are exhausted.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>Starting {@code j} at {@code i + 1} prevents self-pairing and duplicate position
     *       orderings.</li>
     *   <li>The direct {@code int} addition is safe under the given value bounds. The early return
     *       stops both loops.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: numbers = [2,3,4], target = 6
     * i=0, j=1: 2 + 3 = 5, so advance j.
     * i=0, j=2: 2 + 4 = 6. Convert (0,2) to one-based indices.
     * Output: [1,3]
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The loops cover every pair with {@code i < j}. Any returned pair has the required sum, and the
     * promised pair must be encountered if the loops run long enough.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Time is O(1) in the best case and Θ(n^2) in the worst case for length {@code n}. A pair
     *       at the final two positions is checked last.</li>
     *   <li>Auxiliary space and the two-index output each use O(1) space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Two equal values at different positions can match. A two-element array requires only one
     *       check.</li>
     *   <li>The empty-array fallback is reachable only when the guarantee is broken.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Simple baseline for checking index order. The search still works on unsorted inputs with
     *       a unique pair.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Ignores the ordering that makes the binary-search and two-pointer variants faster.
     *       Quadratic work can be costly at the maximum allowed length.</li>
     * </ul>
     */
    record BruteForceSolution() {

        public int[] twoSum(int[] numbers, int target) {

            for (int i = 0; i < numbers.length - 1; i++) {
                for (int j = i + 1; j < numbers.length; j++) {

                    if (numbers[i] + numbers[j] == target) {
                        return new int[]{i + 1, j + 1};
                    }
                }
            }

            return new int[0];
        }
    }

    /**
     * Fixes a first position and binary-searches the remaining sorted suffix for its complement.
     *
     * <h2>Approach: Binary Search for Each Complement</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I choose a first position and subtract its value from the target. I look for that complement
     * only to its right, which gives two distinct positions in return order. Because that suffix is
     * sorted, comparing its middle value with the complement discards half the remaining candidates.
     * I return as soon as the complement is found. This uses constant space and takes up to n
     * logarithmic searches.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Fixing one value turns a pair-sum question into an ordinary membership search for the other
     * value.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>For each {@code i} before the last index, compute {@code complement = target -
     *       numbers[i]}.</li>
     *   <li>Search the inclusive interval {@code [i + 1, numbers.length - 1]}.</li>
     *   <li>Return the one-based indices on equality. Move the lower bound above a midpoint that is
     *       too small, or move the upper bound below a midpoint that is too large.</li>
     *   <li>If the interval is exhausted, advance {@code i}. Return an empty array if every suffix
     *       search misses.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code left + (right - left) / 2} computes the midpoint without adding the endpoints
     *       directly.</li>
     *   <li>{@code left <= right} keeps a suffix with exactly one candidate searchable.</li>
     *   <li>The complement can equal {@code numbers[i]}. Only the indices must differ.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: numbers = [2,7,11,15], target = 9
     * i=0. complement=7. left=1, right=3.
     * mid=2, value=11. Set right=1.
     * mid=1, value=7. Convert (0,1) to one-based indices.
     * Output: [1,2]
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every comparison discards a half that cannot contain the complement in sorted order. The
     * search considers every possible first position until the unique valid second position is found
     * in its suffix.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Time is O(1) for an immediate midpoint hit and O(n log n) worst case for length {@code
     *       n}, with one binary search per examined first position.</li>
     *   <li>The iterative search uses O(1) auxiliary space and O(1) output space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Adjacent answers are valid because the suffix begins at {@code i + 1}.</li>
     *   <li>A complement outside the suffix range causes that search to exhaust. Exhausting all
     *       suffixes returns an empty array outside the guarantee.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses the sortedness guarantee without storing a complement map.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Restarts the search for each first index. The inward two-pointer scan shares its
     *       progress across candidates and takes linear worst-case time.</li>
     * </ul>
     */
    record BinarySearchSolution() {

        public int[] twoSum(int[] numbers, int target) {

            for (int i = 0; i < numbers.length - 1; i++) {

                int complement = target - numbers[i];
                int left = i + 1;
                int right = numbers.length - 1;

                while (left <= right) {

                    int mid = left + (right - left) / 2;

                    if (numbers[mid] == complement) {
                        return new int[]{i + 1, mid + 1};
                    } else if (numbers[mid] < complement) {
                        left = mid + 1;
                    } else {
                        right = mid - 1;
                    }
                }
            }

            return new int[0];
        }
    }

    /**
     * Finds the unique pair by shrinking a search window from the ends of the sorted array.
     *
     * <h2>Approach: Inward Two-Pointer Search</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I start with the smallest and largest available elements. If their sum is too small, the
     * current left value cannot pair with anything in the window because all other right candidates
     * are smaller or equal. If the sum is too large, I discard the right value by the symmetric
     * argument. A match gives the required one-based indices. Each iteration advances a pointer or
     * returns, giving linear worst-case time with constant space.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * With sorted input, the same endpoint comparison measures whether an entire group of pairs
     * involving that endpoint can be discarded.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Set {@code left = 0} and {@code right = numbers.length - 1}.</li>
     *   <li>While {@code left < right}, compare {@code numbers[left] + numbers[right]} with {@code
     *       target}.</li>
     *   <li>Return on equality. Advance {@code left} for a small sum and decrease {@code right} for
     *       a large sum.</li>
     *   <li>If the window has fewer than two positions, return an empty array.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code left < right} prevents reusing a position. Pointer indices are zero-based
     *       internally.</li>
     *   <li>{@code left + 1} and {@code right + 1} give the returned order without a separate sort.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: numbers = [1,2,4,6,10], target = 8 (source example)
     * left=0, right=4: 1 + 10 = 11. Decrease right to 3.
     * left=0, right=3: 1 + 6 = 7. Increase left to 1.
     * left=1, right=3: 2 + 6 = 8. Return one-based indices.
     * Output: [2,4]
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Before each iteration, any target pair still lies within the current window. Sortedness proves
     * that a small sum eliminates the left endpoint and a large sum eliminates the right endpoint,
     * preserving the invariant. The guaranteed pair remains until found.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Time is O(1) for an immediate hit and O(n) worst case for length {@code n}, since each
     *       miss removes an endpoint.</li>
     *   <li>Auxiliary space and the two-index output each use O(1) space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Duplicates are allowed and two equal boundary values can match at different indices.</li>
     *   <li>Negative or zero values follow the same inequalities. An empty result indicates there
     *       was no pair on the supplied input.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Eliminates whole rows of candidate pairs with two variables and leaves the array
     *       untouched.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The elimination argument needs sorted input. Unlike the binary-search variant, progress
     *       depends on both endpoint values together.</li>
     * </ul>
     */
    record TwoPointerSolution() {

        public int[] twoSum(int[] numbers, int target) {

            int left = 0;
            int right = numbers.length - 1;

            while (left < right) {

                int sum = numbers[left] + numbers[right];

                if (sum == target) {
                    return new int[]{left + 1, right + 1};
                } else if (sum < target) {
                    left++;
                } else {
                    right--;
                }
            }

            return new int[0];
        }
    }
}
