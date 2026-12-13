package com.kaizenchandra.leetcode.solution.medium;

import java.util.Arrays;

/**
 * LeetCode 16. 3Sum Closest.
 * Finds the nearest triplet sum to the target, choosing the smaller sum on ties. Requires three or
 * more values and a result that fits in an int.
 *
 * @see <a href="https://leetcode.com/problems/3sum-closest/description/">LeetCode problem</a>
 */
public class Solution0016 {

    private static long sumFirstThree(int[] nums) {
        if (nums.length < 3) {
            throw new IllegalArgumentException("At least three values are required");
        }
        return (long) nums[0] + nums[1] + nums[2];
    }

    private static long closerSum(long bestSum, long candidate, int target) {
        long bestDistance = Math.abs(bestSum - target);
        long candidateDistance = Math.abs(candidate - target);
        if (candidateDistance < bestDistance || (candidateDistance == bestDistance && candidate < bestSum)) {
            return candidate;
        }
        return bestSum;
    }

    /**
     * <h2>Approach: Sorted Two Pointers for Closest Sum</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I seed the best result with a real triplet, sort the input, and fix the first index. For each
     * suffix, I evaluate its two endpoints and move toward the target by increasing a low sum or
     * decreasing a high sum. Before moving I compare distances and retain the smaller sum on a tie. An
     * exact hit ends the search. The monotone endpoint moves give a quadratic worst-case scan, with
     * constant state after the sort.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * For a fixed first value, sorted endpoints give bounds on all candidate sums that include either
     * endpoint.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Use {@code sumFirstThree()} to validate the length and seed {@code bestSum} .</li>
     *   <li>Sort {@code nums} and skip duplicate first values.</li>
     *   <li>Evaluate each endpoint pair, update the best, and move the appropriate pointer based on the
     *       target.</li>
     *   <li>Return an exact hit immediately or narrow the best with {@code Math.toIntExact()} .</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code closerSum()} compares absolute distances in {@code long} arithmetic and picks the
     *       smaller sum on a tie.</li>
     *   <li>{@code left++} raises or preserves the sum, and {@code right--} lowers or preserves it.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [-1, 2, 1, -4], target = 1
     * Initial bestSum = 2. Sort to [-4, -1, 1, 2].
     * first = 0: sum -3, move left. Then sum -1, move left again. The best stays 2.
     * first = 1: sum 2, move right. Search ends.
     * Output: 2.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * If the current sum is below target, all pairs with the same left endpoint and a smaller right
     * endpoint can only be farther away or have the same sum. The argument is symmetric above the target,
     * so discarded pairs cannot improve a candidate already evaluated.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n²) worst case for n values, including sorting. An early exact match still
     *       pays for sorting.</li>
     *   <li><b>Auxiliary space.</b> O(1) scan state plus up to O(n) sorting workspace on JDK 25. Output is
     *       scalar.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Fewer than three values throws {@code IllegalArgumentException} . A best sum outside the int
     *       range throws {@code ArithmeticException} .</li>
     *   <li>Equal distances prefer the smaller sum.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses bounds to eliminate many candidates and avoids overflow in comparisons.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Reorders the caller's input. The exhaustive version preserves order but can take cubic time.</li>
     * </ul>
     */
    public record Solution() {
        public int threeSumClosest(int[] nums, int target) {
            long bestSum = sumFirstThree(nums);
            Arrays.sort(nums);
            for (int first = 0; first < nums.length - 2; first++) {
                if (first > 0 && nums[first] == nums[first - 1]) {
                    continue;
                }

                int left = first + 1;
                int right = nums.length - 1;
                while (left < right) {
                    long sum = (long) nums[first] + nums[left] + nums[right];
                    if (sum == target) {
                        return target;
                    }
                    bestSum = closerSum(bestSum, sum, target);
                    if (sum < target) {
                        left++;
                    } else {
                        right--;
                    }
                }
            }
            return Math.toIntExact(bestSum);
        }
    }

    /**
     * <h2>Approach: Exhaustive Triplets with Distance Tracking</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I visit every increasing triple of indices and compare each total against the target. I compute the
     * first two values' sum once per third-index loop and keep a valid best sum throughout, replacing it
     * when a candidate is closer or ties with a smaller sum. I return as soon as I hit the target. This
     * leaves the input order alone and needs constant space, but takes cubic time without an exact match.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The answer minimizes absolute distance over the finite set of index triplets. A distance of zero is
     * unbeatable.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Seed {@code bestSum} from the first three values, which also verifies the length.</li>
     *   <li>Visit every {@code first < second < third} and calculate {@code pairSum} once per first and
     *       second pair.</li>
     *   <li>Return a matching target immediately or update with {@code closerSum()} .</li>
     *   <li>Narrow the best total after all candidates.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The input stays untouched. {@code pairSum} and {@code sum} use {@code long} .</li>
     *   <li>The initial triplet may be visited again by the loops, which is harmless.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [0, 2, 2, 0], target = 3
     * Start: bestSum = 4, distance = 1.
     * (0,1,2) gives 4. (0,1,3) gives 2 and wins the equal-distance tie.
     * (0,2,3) gives 2. (1,2,3) gives 4 and loses the tie.
     * Output: 2.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The loops cover all triples unless an exact hit already proves optimality. The update keeps the
     * minimum distance and the deterministic lower sum among equal-distance candidates.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1) best case when the first triplet exactly matches and O(n³) worst case for n
     *       values.</li>
     *   <li><b>Auxiliary space.</b> O(1), with scalar output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Rejects arrays shorter than three. An unrepresentable best total fails at
     *       {@code Math.toIntExact()} .</li>
     *   <li>Equal-valued elements at different indices are still candidates.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Makes a direct baseline for verifying pointer or search-based implementations.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Does not skip duplicate triplets and scales poorly without an early exact hit.</li>
     * </ul>
     */
    public record BruteForce() {
        public int threeSumClosest(int[] nums, int target) {
            long bestSum = sumFirstThree(nums);
            for (int first = 0; first < nums.length - 2; first++) {
                for (int second = first + 1; second < nums.length - 1; second++) {
                    long pairSum = (long) nums[first] + nums[second];
                    for (int third = second + 1; third < nums.length; third++) {
                        long sum = pairSum + nums[third];
                        if (sum == target) {
                            return target;
                        }
                        bestSum = closerSum(bestSum, sum, target);
                    }
                }
            }
            return Math.toIntExact(bestSum);
        }
    }

    /**
     * <h2>Approach: Sorted Suffix Lower Bound for Closest Complement</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I sort the values and pick the first two indices. Their sum tells me the ideal third value. I
     * binary-search the suffix for the first entry at least as large as that value, then check it and its
     * immediate predecessor. Those are the closest available choices on either side. I track the best sum
     * across all pairs, with wide arithmetic and a deterministic tie break. This checks fewer candidates
     * than exhaustive enumeration, though each pair pays for binary search.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Only the predecessor and first value at or above the desired complement can minimize distance in a
     * sorted suffix.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Seed the result with {@code sumFirstThree()} and sort in place.</li>
     *   <li>For each index pair, find {@code insertionPoint} for the complement in the suffix.</li>
     *   <li>Evaluate the entry at the point and the preceding entry when each exists.</li>
     *   <li>Stop on an exact hit or return the best narrowed sum.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code lowerBound()} maintains a half-open search range and can return {@code nums.length} .</li>
     *   <li>{@code insertionPoint > suffixStart} guarantees that the predecessor belongs to the suffix.</li>
     *   <li>{@code closerSum()} chooses the smaller total on ties.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [-1, 2, 1, -4], target = 1
     * Start: bestSum = 2. Sorted array = [-4, -1, 1, 2].
     * Pair (-4,-1): need 6. Insertion point is 4, so test only last value 2. Total -3.
     * Pair (-4,1): need 4. Test predecessor 2 for total -1.
     * Pair (-1,1): need 1. Insertion point is 3, so test 2 for total 2.
     * Output: 2.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * For a fixed pair, every suffix entry further below the predecessor or above the lower bound is at
     * least as far away. Checking both neighbors handles ties, and visiting all pairs covers the global
     * optimum.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n² log(n + 1)) worst case for n values, including sorting.</li>
     *   <li><b>Auxiliary space.</b> O(1) scan and search state plus up to O(n) sorting workspace on JDK
     *       25. Output is scalar.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An insertion point at the suffix start has no predecessor. A point at the array end has no
     *       right candidate.</li>
     *   <li>Short inputs and an out-of-range best sum fail through validation and narrowing respectively.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Provides a reusable lower-bound search and a direct explanation of the closest suffix
     *       candidates.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Mutates the input, repeats searches for duplicate pairs, and adds logarithmic work per pair
     *       compared with two pointers.</li>
     * </ul>
     */
    public record BinarySearch() {
        private static int lowerBound(int[] nums, int start, long value) {
            int end = nums.length;
            while (start < end) {
                int middle = start + (end - start) / 2;
                if (nums[middle] < value) {
                    start = middle + 1;
                } else {
                    end = middle;
                }
            }
            return start;
        }

        public int threeSumClosest(int[] nums, int target) {
            long bestSum = sumFirstThree(nums);
            Arrays.sort(nums);
            for (int first = 0; first < nums.length - 2; first++) {
                for (int second = first + 1; second < nums.length - 1; second++) {
                    long pairSum = (long) nums[first] + nums[second];
                    int suffixStart = second + 1;
                    int insertionPoint = lowerBound(nums, suffixStart, target - pairSum);
                    if (insertionPoint < nums.length) {
                        bestSum = closerSum(bestSum, pairSum + nums[insertionPoint], target);
                    }
                    if (insertionPoint > suffixStart) {
                        bestSum = closerSum(bestSum, pairSum + nums[insertionPoint - 1], target);
                    }
                    if (bestSum == target) {
                        return target;
                    }
                }
            }
            return Math.toIntExact(bestSum);
        }
    }
}
