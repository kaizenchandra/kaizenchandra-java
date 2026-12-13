package com.leetcode.solution.sum;

/**
 * Provides two linear-time implementations for finding the minimum mountain triplet sum.
 *
 * <h2>LeetCode 2909 - Minimum Sum of Mountain Triplets II</h2>
 * <p><b>Difficulty:</b> Medium</p>
 * <p><a href="https://leetcode.com/problems/minimum-sum-of-mountain-triplets-ii/">Official LeetCode problem</a></p>
 *
 * <h3>Problem Statement</h3>
 * <p>
 * Find the least sum of a triplet of positions in the zero-indexed array {@code nums}. The
 * indices must satisfy {@code i < j < k}, and the middle value must be strictly larger than both
 * others. Return {@code -1} if no such triplet exists.
 * </p>
 *
 * <h3>Example 1</h3>
 * <pre>
 * Input: nums = [8,6,1,5,3]
 * Output: 9
 * </pre>
 * <p>
 * Official example. The cheapest peak is 5, with 1 to its left and 3 to its right.
 * </p>
 *
 * <h3>Example 2</h3>
 * <pre>
 * Input: nums = [5,4,8,7,10,2]
 * Output: 13
 * </pre>
 * <p>
 * Official example. Indices {@code (1,3,5)} give {@code 4 + 7 + 2}. The other eligible peaks, 8
 * and 10, give larger minimum sums.
 * </p>
 *
 * <h3>Example 3</h3>
 * <pre>
 * Input: nums = [6,5,4,3,4,5]
 * Output: -1
 * </pre>
 * <p>
 * Official example. Every interior value lacks a strictly smaller element on at least one side.
 * </p>
 *
 * <h3>Constraints</h3>
 * <ul>
 *   <li>{@code 3 <= nums.length <= 100_000}.</li>
 *   <li>{@code 1 <= nums[i] <= 100_000}.</li>
 * </ul>
 *
 * <p>
 * One nested approach stores suffix minima. The other uses a global minimum to split the work
 * into two constant-space scans.
 * </p>
 */
public class Solution2909_MinSumMountainTriplet_ll {
    /**
     * Minimizes the triplet sum using an array of suffix minima and a rolling left minimum.
     *
     * <h2>Approach: Two Passes With Suffix-Minimum Storage</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * With up to 100,000 values, I avoid rescanning the sides of each peak. A backward pass records
     * the minimum of every inclusive suffix. I then walk the interior positions forward. At each
     * peak I have the smallest earlier value in a scalar and read the smallest later one from the
     * table. I record a candidate only for two strictly smaller sides. The two linear passes are
     * easy to verify, and storing the suffix table costs linear space.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * There is exactly one cheapest combination of side values for a feasible peak, even if multiple
     * positions attain those values.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Seed {@code suffixMin[n - 1]} and propagate minima backward.</li>
     *   <li>Initialize the earlier minimum from {@code nums[0]} and the best sum to {@code
     *       Integer.MAX_VALUE}.</li>
     *   <li>With each interior {@code j}, read {@code suffixMin[j + 1]} and check both side minima.
     *       Improve the best sum if feasible.</li>
     *   <li>Fold the peak value into {@code leftMin} after checking it. Return the least sum, or
     *       {@code -1} if the sentinel remains.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The right lookup excludes {@code nums[j]} by starting at the next index.</li>
     *   <li>The rolling left minimum is updated after the comparison on every iteration.</li>
     *   <li>A sum of three allowed values is at most 300,000,000, so {@code minSum} and its sentinel
     *       are safe as {@code int}.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [5,4,8,7,10,2]
     * suffixMin = [2,2,2,2,2,2]. leftMin = 5, minSum = MAX_VALUE.
     * j=1: left 5, peak 4, right 2. Skip and lower leftMin to 4.
     * j=2: left 4, peak 8, right 2. minSum becomes 14.
     * j=3: left 4, peak 7, right 2. minSum improves to 13.
     * j=4: left 4, peak 10, right 2. Candidate 16 leaves minSum at 13.
     * Output: 13
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * At each interior position the table and scalar minima are computed on disjoint sides. If
     * either is at least the peak, that side has no valid choice. Otherwise these minima satisfy the
     * condition and independently give the lowest possible sum on their sides.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Time is Θ(n) for length {@code n}, including initialization of the suffix table and the
     *       full peak scan.</li>
     *   <li>Auxiliary space is Θ(n) for {@code suffixMin}. The scalar output occupies O(1) space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Tied minimum values can appear on either side. The side-to-peak comparisons remain
     *       strict.</li>
     *   <li>Exactly three values lead to a single peak check. With no peaks the sentinel is returned
     *       as {@code -1}.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Keeps the common per-peak proof and avoids a separate prefix array or input changes.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Storing an entry for every suffix consumes linear space. The global-minimum approach
     *       replaces the table with directional scans and needs a separate argument about the fixed
     *       minimum.</li>
     * </ul>
     */
    record RunningPrefixMinSuffixMinArray() {

        public int minimumSum(int[] nums) {
            int n = nums.length;
            int[] suffixMin = new int[n];

            suffixMin[n - 1] = nums[n - 1];

            for (int i = n - 2; i >= 0; i--) {
                suffixMin[i] = Math.min(
                        nums[i], suffixMin[i + 1]
                );
            }

            int leftMin = nums[0];
            int minSum = Integer.MAX_VALUE;

            for (int j = 1; j < n - 1; j++) {
                int rightMin = suffixMin[j + 1];

                if (leftMin < nums[j] && rightMin < nums[j]) {
                    minSum = Math.min(
                            minSum,
                            leftMin + nums[j] + rightMin
                    );
                }

                leftMin = Math.min(leftMin, nums[j]);
            }

            return minSum == Integer.MAX_VALUE ? -1 : minSum;
        }
    }
    /**
     * Uses a global minimum as one side of each candidate and scans the other side in constant space.
     *
     * <h2>Approach: Global-Minimum Partitioning</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I first find a position holding the global minimum. For a peak before that position I can use
     * the minimum on the right, and for a peak after it I can use the minimum on the left. I scan
     * the first region forward with a running prefix minimum and the second region backward with a
     * running suffix minimum. If the running minimum is below the peak, the global minimum is too.
     * This preserves the cheapest candidate for each peak and takes linear time with constant extra
     * space.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Any valid mountain can replace its side element on the same side of the peak as the chosen
     * global minimum. The replacement preserves index order and never increases the sum.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Find the first global minimum index by updating {@code minIndex} only when a strictly
     *       lower value appears.</li>
     *   <li>For peaks before {@code minIndex}, iterate forward from index 1 with {@code leftMin}. If
     *       that running value qualifies, combine it with the peak and {@code globalMin}.</li>
     *   <li>For peaks after {@code minIndex}, iterate backward from {@code n - 2} with {@code
     *       rightMin}. If it qualifies, combine it with the peak and {@code globalMin}.</li>
     *   <li>Update the relevant running minimum after each peak. Return {@code -1} if no candidate
     *       changed the sentinel.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code leftMin} starts at {@code nums[0]} and is updated only in the left scan. {@code
     *       rightMin} starts at {@code nums[n - 1]} and is updated only in the right scan.</li>
     *   <li>The code compares only the running minimum to {@code nums[j]}. The global minimum is at
     *       most the running minimum, so it satisfies the strict inequality whenever the running
     *       minimum does.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [8,6,1,5,3]
     * minIndex starts at 0, moves to 1 at value 6, then to 2 at value 1.
     * globalMin = 1, minSum = MAX_VALUE.
     * Left scan: leftMin = 8. j=1 has peak 6, so skip and set leftMin=6.
     * Right scan: rightMin = 3. j=3 has peak 5, so record 1+5+3=9.
     * rightMin stays 3. Both scans are finished.
     * Output: 9
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The chosen global minimum cannot itself serve as a peak. For every other interior index, it is
     * a cheapest eligible side value if a mountain exists. The directional scan supplies the
     * cheapest value on the opposite side. Consequently the algorithm tests the minimum achievable
     * sum for every feasible peak.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Time is Θ(n) for length {@code n}. One pass finds the minimum and the two disjoint peak
     *       scans together visit at most n - 2 positions.</li>
     *   <li>Auxiliary space and scalar output space are O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A global minimum at an endpoint makes one directional scan empty.</li>
     *   <li>Multiple global minima are valid. The first suffices, and equal-valued potential peaks
     *       fail the strict comparison.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids a suffix array while preserving linear time and the original input order.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The partition argument is specific to a minimum-sum objective with two independent
     *       sides. The array approach offers simpler lookup logic when a full table is also useful.</li>
     * </ul>
     */
    record GlobalMinPartitioning() {

        public int minimumSum(int[] nums) {
            int n = nums.length;
            int minIndex = 0;

            // Find the global minimum index.
            for (int i = 1; i < n; i++) {
                if (nums[i] < nums[minIndex]) {
                    minIndex = i;
                }
            }

            int globalMin = nums[minIndex];
            int minSum = Integer.MAX_VALUE;

            // Process peaks before the global minimum.
            int leftMin = nums[0];

            for (int j = 1; j < minIndex; j++) {

                if (leftMin < nums[j]) {
                    minSum = Math.min(
                            minSum,
                            leftMin + nums[j] + globalMin
                    );
                }

                leftMin = Math.min(leftMin, nums[j]);
            }

            // Process peaks after the global minimum.
            int rightMin = nums[n - 1];

            for (int j = n - 2; j > minIndex; j--) {

                if (rightMin < nums[j]) {
                    minSum = Math.min(
                            minSum,
                            globalMin + nums[j] + rightMin
                    );
                }

                rightMin = Math.min(rightMin, nums[j]);
            }

            return minSum == Integer.MAX_VALUE ? -1 : minSum;
        }
    }
}
