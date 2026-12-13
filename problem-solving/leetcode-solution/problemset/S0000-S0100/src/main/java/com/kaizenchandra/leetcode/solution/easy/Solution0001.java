package com.kaizenchandra.leetcode.solution.easy;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0001;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * LeetCode 1. Two Sum.
 * Finds two distinct indices whose values add up to a target.
 *
 * @see <a href="https://leetcode.com/problems/two-sum/description/">LeetCode problem</a>
 */
public final class Solution0001 {

    private Solution0001() {
        // Prevent instantiation of container class
    }

    private static boolean isArrayNullOrLengthLessThanTwoReturnEmptyArray(int[] nums) {
        return nums == null || nums.length < 2;
    }

    /**
     * <h2>Approach: Exhaustive Index-Pair Search</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I need two distinct positions whose values add to the target. I fix the earlier index and try every
     * later index, so each unordered pair is visited once. I return the indices immediately on equality
     * and return an empty array if the search runs out. This gives me a simple constant-space baseline,
     * with quadratic time when the match appears late.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * An ordered choice of two indices covers every possible pair without pairing an element with itself.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Reject a null array or one with fewer than two elements.</li>
     *   <li>For each {@code i} , initialize {@code j} to {@code i + 1} and advance it through the suffix.</li>
     *   <li>Return the first pair that hits {@code target} , or an empty array after both loops finish.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code i} fixes the earlier index and stops at the penultimate element.</li>
     *   <li>{@code nums[i] + nums[j] == target} tests the two current values without allocating
     *       intermediate pairs.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [4, 1, 3], target = 4
     * Start: i = 0, j = 1.
     * (0, 1): sum = 5. (0, 2): sum = 7.
     * (1, 2): sum = 4.
     * Output: [1, 2].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every distinct pair has exactly one representation with {@code i < j} . The equality test accepts
     * only a matching pair under the problem's integer bounds.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(n²) worst case for n values and O(1) if the first pair matches.</li>
     *   <li><b>Auxiliary space.</b> O(1), with at most two output indices.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Two equal values can match when stored at different indices.</li>
     *   <li>An invalid length or absent match yields an empty array.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Leaves the input in its original order and has a predictable traversal.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The hash-table approach avoids the quadratic search at the cost of a map.</li>
     *   <li>The sum uses {@code int} arithmetic and can wrap for unrestricted values.</li>
     * </ul>
     */
    public record BruteForce() implements LeetcodeProblem0001 {
        @Override
        public int[] twoSum(int[] nums, int target) {
            if (isArrayNullOrLengthLessThanTwoReturnEmptyArray(nums)) return new int[0];

            for (int i = 0; i < nums.length - 1; i++) {
                for (int j = i + 1; j < nums.length; j++) {
                    if (nums[i] + nums[j] == target) {
                        return new int[]{i, j};
                    }
                }
            }
            return new int[0];
        }
    }

    /**
     * <h2>Approach: One-Pass Complement Lookup</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * For each value I ask which earlier value would complete the target. I keep a map from each value
     * already seen to its index, and query it before storing the current value. That ordering guarantees
     * distinct indices and handles duplicates such as two copies of the same half-target. I get expected
     * linear time and give up constant space to remember the processed values.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Solving the sum equation for the missing value turns the inner search into a single map lookup.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Guard against null or a length below two.</li>
     *   <li>Initialize {@code indexByValue} as an empty map.</li>
     *   <li>Compute {@code complement} at each index, return on a hit, and otherwise store the current
     *       index.</li>
     *   <li>Return an empty array if the scan finishes.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code containsKey(complement)} is evaluated before {@code put(nums[i], i)} .</li>
     *   <li>Inserting a repeated value replaces its older index, which preserves a valid representative
     *       for later matches.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [8, 3, 3], target = 6
     * Start: indexByValue = {}.
     * i = 0: look for -2, then store 8 at 0.
     * i = 1: look for 3, then store 3 at 1.
     * i = 2: find 3 at 1 before inserting.
     * Output: [1, 2].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Before processing {@code i} , the map contains an earlier index for each value seen. When a valid
     * pair's later endpoint is reached, its complement is present.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> Expected O(n) for n values under constant-time hash operations, with early return
     *       on a hit.</li>
     *   <li><b>Auxiliary space.</b> O(u) for up to u distinct stored values. Output is constant size.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A single occurrence cannot match itself.</li>
     *   <li>Null, short, and no-match inputs yield an empty array.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Makes one pass and leaves the input in its original order.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Hash entries and boxed indices require memory.</li>
     *   <li>{@code target - nums[i]} can wrap outside the supported numeric bounds.</li>
     * </ul>
     */
    public record HashTable() implements LeetcodeProblem0001 {
        @Override
        public int[] twoSum(int[] nums, int target) {
            if (isArrayNullOrLengthLessThanTwoReturnEmptyArray(nums)) return new int[0];

            Map<Integer, Integer> indexByValue = new HashMap<>();
            for (int i = 0; i < nums.length; i++) {
                int complement = target - nums[i];
                if (indexByValue.containsKey(complement)) {
                    return new int[]{indexByValue.get(complement), i};
                }
                indexByValue.put(nums[i], i);
            }
            return new int[0];
        }
    }

    /**
     * <h2>Approach: Indexed Sorting and Two Pointers</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I want to use the ordering of values without losing their original positions. I first pair each
     * value with its index and sort those records by value. Then I compare the two endpoints. If their sum
     * is too small, the left value is too small even with the best remaining partner. The corresponding
     * argument lets me discard the right value when the sum is too large. The scan is linear after sorting
     * and the index records use linear space.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Sorted order makes each endpoint an upper or lower bound on sums involving the other endpoint.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Guard against null or fewer than two values.</li>
     *   <li>Use the index stream to create and sort {@code IndexedValue} records.</li>
     *   <li>Start with the outermost records and move the endpoint selected by the sum comparison.</li>
     *   <li>Return their original indices on equality, or an empty array when the pointers meet.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code sortedPairs} preserves the original {@code index()} alongside each {@code value()} .</li>
     *   <li>{@code left < right} ensures two different records. The indices are returned in endpoint
     *       order.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [7, 1, 5, 2], target = 9
     * Sorted (index, value): [(1,1), (3,2), (2,5), (0,7)].
     * left = 0, right = 3: sum 8, advance left.
     * left = 1, right = 3: sum 9, return original indices.
     * Output: [3, 0].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * If the endpoint sum is below the target, every remaining pair involving {@code left} is too small.
     * If it is above the target, every remaining pair involving {@code right} is too large. With
     * non-overflowing sums, each move preserves all possible matches.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(n log n) worst case to sort n records plus O(n) to scan.</li>
     *   <li><b>Auxiliary space.</b> O(n) for records and sorting buffers. Output is constant size.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Equal values may form a pair from distinct indices.</li>
     *   <li>Null, short, and no-match inputs yield an empty array.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids hash-lookup assumptions while preserving the caller's array order.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Builds and sorts all records even when a hash lookup would find an early match.</li>
     *   <li>Wrapped {@code int} sums can invalidate the pointer decisions on unrestricted inputs.</li>
     * </ul>
     */
    public record TwoPointer() implements LeetcodeProblem0001 {
        @Override
        public int[] twoSum(int[] nums, int target) {
            if (isArrayNullOrLengthLessThanTwoReturnEmptyArray(nums)) return new int[0];

            IndexedValue[] sortedPairs = IntStream.range(0, nums.length)
                    .mapToObj(i -> new IndexedValue(i, nums[i]))
                    .sorted(Comparator.comparingInt(IndexedValue::value))
                    .toArray(IndexedValue[]::new);

            int left = 0;
            int right = sortedPairs.length - 1;

            while (left < right) {
                int sum = sortedPairs[left].value() + sortedPairs[right].value();
                if (sum == target) {
                    return new int[]{sortedPairs[left].index(), sortedPairs[right].index()};
                } else if (sum < target) {
                    left++;
                } else {
                    right--;
                }
            }
            return new int[0];
        }

        /**
         * Associates a sortable value with its original array index.
         *
         * @param index the position before sorting
         * @param value the value at that position
         */
        private record IndexedValue(int index, int value) {
        }
    }

}