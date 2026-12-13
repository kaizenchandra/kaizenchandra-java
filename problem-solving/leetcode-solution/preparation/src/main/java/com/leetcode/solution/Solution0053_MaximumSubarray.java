package com.leetcode.solution;

/**
 * LeetCode 53. Maximum Subarray. Returns the largest sum of a nonempty contiguous subarray. The
 * result must fit in an {@code int}.
 *
 * <p><a href="https://leetcode.com/problems/maximum-subarray/">LeetCode problem</a></p>
 */
public class Solution0053_MaximumSubarray {

    /**
     * Finds the largest nonempty subarray sum using the best ending sum at each position.
     *
     * <h2>Approach: Kadane's Algorithm</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I ask what the best subarray ending at the current element looks like. It either starts here
     * or extends the best subarray ending one position earlier. I compare the two and keep a
     * separate global maximum because the overall answer might end before the last element.
     * Starting both values at the first element ensures an all-negative array still returns a
     * nonempty answer. I can do this in one pass with two sums.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * At a fixed endpoint, every non-singleton candidate is an earlier ending subarray extended by
     * the current value.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code endingHere} and {@code best} from the first value.</li>
     *   <li>At each later index replace {@code endingHere} with the better of restarting and
     *       extending.</li>
     *   <li>Update {@code best} and return it through {@code Math.toIntExact}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code Math.max(nums[index], endingHere + nums[index])} discards a harmful prior
     *       contribution.</li>
     *   <li>The two sums use {@code long}; conversion takes place only after the best sum is
     *       known.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input nums = [-3,2,-1,4,-6]
     * Initially endingHere = best = -3.
     * At 2 restart: endingHere/best = 2/2.
     * At -1, 4, -6 the states are 1/2, 5/5, -1/5.
     * Output 5.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Keeping only the best prior ending sum is sufficient because all extensions add the same
     * current value. Taking the maximum over endpoints covers every nonempty subarray.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n) for n input values.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>On all-negative input the best value is the largest element. Empty input throws
     *       {@code ArrayIndexOutOfBoundsException}.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Only one sequential pass and constant working state are required.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Returns the sum alone. The checked narrowing throws if the mathematical answer exceeds
     *       the int range.</li>
     * </ul>
     */
    public record Solution() {
        public int maxSubArray(int[] nums) {
            long endingHere = nums[0];
            long best = endingHere;
            for (int index = 1; index < nums.length; index++) {
                endingHere = Math.max(nums[index], endingHere + nums[index]);
                best = Math.max(best, endingHere);
            }
            return Math.toIntExact(best);
        }
    }

    /**
     * Visits every nonempty subarray while reusing the sum for consecutive endpoints.
     *
     * <h2>Approach: Enumerate Starts With Incremental Sums</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I pick a start and set its running sum to zero. As I move the end to the right, I add just
     * the new value and compare the sum with my best. This covers all nonempty intervals without
     * rebuilding each sum from scratch. It costs quadratic time and constant working space, and it
     * makes a clear reference for checking the faster approaches. Initializing the best to the
     * first value handles arrays where every possible sum is negative.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Incrementally extending a fixed start removes the cost of summing its earlier values again.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code best} from {@code nums[0]}.</li>
     *   <li>For each {@code start}, reset {@code sum} and visit each {@code end >= start}.</li>
     *   <li>Accumulate the new endpoint into {@code sum} and update {@code best}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code sum} includes both endpoints of the current subarray.</li>
     *   <li>{@code Math.toIntExact(best)} checks the final result after all pairs of endpoints have
     *       been visited.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input nums = [-2,3,-1], best = -2.
     * start 0 yields sums -2,1,0. best = 1.
     * start 1 yields sums 3,2. best = 3.
     * start 2 yields -1. Output 3.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each nonempty interval is represented by exactly one pair of endpoints, and its incremental
     * sum is exact.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n^2) for n elements, with n(n + 1)/2 visited
     *       intervals.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>One element is visited exactly once. An empty array throws on the initial access.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Simpler to audit than an optimized recurrence and avoids redundant per-interval
     *       summation.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Always scans all intervals, even on uniform arrays. The return narrows to int with a
     *       checked conversion.</li>
     * </ul>
     */
    public record BruteForce() {
        public int maxSubArray(int[] nums) {
            long best = nums[0];
            for (int start = 0; start < nums.length; start++) {
                long sum = 0;
                for (int end = start; end < nums.length; end++) {
                    sum += nums[end];
                    best = Math.max(best, sum);
                }
            }
            return Math.toIntExact(best);
        }
    }

    /**
     * Finds the best subarray ending at each position by subtracting the smallest strictly earlier
     * prefix sum.
     *
     * <h2>Approach: Prefix Sum and Running Minimum</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I write a subarray sum as the difference of two prefix sums. Given the current prefix, the
     * largest ending sum uses the smallest earlier prefix. I keep that minimum in one variable
     * rather than storing every prefix. I score the current value before admitting its prefix into
     * the minimum, which rules out empty subarrays. This gives linear time and constant working
     * space and also explains how negative runs can make a later start preferable.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * For a fixed endpoint, maximizing the interval sum is equivalent to minimizing the prefix
     * removed from the front.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start with {@code prefix = 0}, {@code minPrefix = 0}, and {@code best = nums[0]}.</li>
     *   <li>Add each {@code value} to {@code prefix}, then update {@code best} with
     *       {@code prefix - minPrefix}.</li>
     *   <li>Only then include the new prefix in {@code minPrefix}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The initial zero represents the empty prefix so a subarray can start at index
     *       zero.</li>
     *   <li>The update order keeps {@code minPrefix} strictly earlier than the ending prefix during
     *       scoring.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input nums = [-3,2,4], best = -3, prefix/minPrefix = 0/0.
     * Read -3: candidate -3; minPrefix becomes -3.
     * Read 2: prefix -1 and candidate 2; best = 2.
     * Read 4: prefix 3 and candidate 6; best = 6.
     * Output 6.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every nonempty ending subarray subtracts one earlier prefix. The minimum among them maximizes
     * the difference.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n) for n values.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>On all-negative input the scoring order prevents an empty subarray from contributing
     *       zero. Empty input fails at {@code nums[0]}.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses a prefix-sum argument without allocating a prefix array.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Requires a nonempty array and an int-representable result. Keeping the minimum value
     *       alone does not retain endpoints.</li>
     * </ul>
     */
    public record PrefixMinimum() {
        public int maxSubArray(int[] nums) {
            long best = nums[0];
            long prefix = 0;
            long minPrefix = 0;
            for (int value : nums) {
                prefix += value;
                best = Math.max(best, prefix - minPrefix);
                minPrefix = Math.min(minPrefix, prefix);
            }
            return Math.toIntExact(best);
        }
    }

    /**
     * Combines each half's total, best prefix, best suffix, and best subarray sum.
     *
     * <h2>Approach: Divide and Conquer With Four-Value Segment Summaries</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I split the array until each segment contains one value. I summarize a segment by four
     * numbers: its total, its best nonempty prefix and suffix, and its best subarray. A parent can
     * compute those values from its children's summaries. A subarray either stays in one child or
     * crosses the split, in which case it uses the best left suffix and best right prefix. With
     * constant work per merge, the tree takes linear time and logarithmic stack space.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Only a suffix of the left half and a prefix of the right half can meet across the middle
     * without a gap.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Reject an empty input and recursively summarize the half-open interval
     *       {@code [start, end)}.</li>
     *   <li>For one value, use it for all four fields. Otherwise split at {@code middle}.</li>
     *   <li>Add totals, choose prefixes and suffixes with or without crossing, and compare
     *       {@code left.bestSuffix() + right.bestPrefix()} with the child optima.</li>
     *   <li>Return the root's {@code best()} as a checked int.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code left.total() + right.bestPrefix()} is a crossing prefix, which must include the
     *       whole left half.</li>
     *   <li>The analogous suffix uses the whole right half and the best left suffix.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input nums = [-2,3,4,-5]. Root splits after index 1.
     * Tuple order is total, prefix, suffix, best.
     * Left summary (1,1,3,3). Right summary (-1,4,-1,4).
     * Crossing sum 3 + 4 = 7 beats both child optima.
     * Output 7.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Those three cases exhaust all contiguous subarrays. The prefix and suffix formulas separately
     * preserve the information the parent needs for another merge.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n) for n values. Each leaf and each internal merge
     *       takes constant work.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1 + log n) peak live summaries and call frames
     *       for nonempty input. Total summary allocation is O(n).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A singleton fills all fields from its value. Empty input throws explicitly, and
     *       all-negative segments still have nonempty summaries.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>The summary combines in constant time and can also support segment-tree
     *       aggregates.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Allocates temporary records and uses more auxiliary space than a scalar scan. Final
     *       narrowing can throw on a large answer.</li>
     * </ul>
     */
    public record DivideAndConquer() {
        public int maxSubArray(int[] nums) {
            if (nums.length == 0) {
                throw new ArrayIndexOutOfBoundsException(0);
            }
            return Math.toIntExact(summarize(nums, 0, nums.length).best());
        }

        private static Segment summarize(int[] nums, int start, int end) {
            if (end - start == 1) {
                int value = nums[start];
                return new Segment(value, value, value, value);
            }

            int middle = start + (end - start) / 2;
            Segment left = summarize(nums, start, middle);
            Segment right = summarize(nums, middle, end);
            return new Segment(
                    left.total() + right.total(),
                    Math.max(left.bestPrefix(), left.total() + right.bestPrefix()),
                    Math.max(right.bestSuffix(), right.total() + left.bestSuffix()),
                    Math.max(left.bestSuffix() + right.bestPrefix(), Math.max(left.best(), right.best())));
        }

        /**
         * Summarizes a nonempty contiguous range for a constant-time merge.
         *
         * @param total sum of the entire range
         * @param bestPrefix largest sum of a nonempty prefix
         * @param bestSuffix largest sum of a nonempty suffix
         * @param best largest sum of a nonempty subarray
         */
        private record Segment(long total, long bestPrefix, long bestSuffix, long best) {
        }
    }
}
