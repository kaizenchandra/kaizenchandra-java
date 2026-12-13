package com.leetcode.solution.sum;

/**
 * Provides four implementations for finding the minimum mountain triplet sum.
 *
 * <h2>LeetCode 2908 - Minimum Sum of Mountain Triplets I</h2>
 * <p><b>Difficulty:</b> Easy</p>
 * <p><a href="https://leetcode.com/problems/minimum-sum-of-mountain-triplets-i/">Official LeetCode problem</a></p>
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
 *   <li>{@code 3 <= nums.length <= 50}.</li>
 *   <li>{@code 1 <= nums[i] <= 50}.</li>
 * </ul>
 *
 * <p>
 * The nested approaches enumerate triples, rescan the sides of each peak, precompute both sets
 * of minima, or retain just the suffix array and a running prefix minimum.
 * </p>
 */
public class Solution2908_MinSumMonuntainTriplet {
    /**
     * Checks every increasing triple of indices and tracks the cheapest valid mountain.
     *
     * <h2>Approach: Exhaustive Triplet Enumeration</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I enumerate every possible combination of three increasing indices, using the second index as
     * the candidate peak. If both outer values are smaller, I compare the sum with the best one so
     * far. An untouched maximum-integer sentinel means there was no mountain. With at most 50
     * values, this is a small-input baseline. It spends cubic time and uses constant space.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Index order comes from enumeration. Testing both sides against the middle value is sufficient
     * to distinguish valid mountains.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code minSum = Integer.MAX_VALUE}.</li>
     *   <li>Choose {@code i}, {@code j}, and {@code k} in increasing index order using three loops.</li>
     *   <li>Update the minimum for triples passing both strict comparisons. Return {@code -1} if the
     *       sentinel remains.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The upper loop bounds leave enough positions for the remaining indices.</li>
     *   <li>The consecutive {@code <} tests exclude ties with the peak. There is no comparison
     *       between the two side values.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [8,6,1,5,3]
     * minSum = MAX_VALUE.
     * i=0: 8 is never smaller than any later candidate peak.
     * i=1: 6 fails the same test for the remaining peaks.
     * i=2, j=3, k=4: 1 and 3 are below 5. minSum becomes 9.
     * Output: 9
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The loops visit every index-ordered triple once and the predicate is precisely the mountain
     * condition. The running minimum is the least among every valid triple examined, or the sentinel
     * if none has appeared.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Time is Θ(n^3) for {@code n = nums.length}. Every triple is visited regardless of its
     *       validity.</li>
     *   <li>Auxiliary space and scalar output space are O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>At length three there is exactly one test. Flat and monotone arrays leave the sentinel
     *       untouched.</li>
     *   <li>Equal side values are valid if both are below the peak.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses no preprocessing. The loops mirror the input contract and make a useful reference
     *       implementation.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Repeatedly checks the same peak with different side pairs. Scanning for the cheapest
     *       side values first reduces the runtime to quadratic.</li>
     * </ul>
     */
    record BruteForce() {

        public int minimumSum(int[] nums) {
            int n = nums.length;
            int minSum = Integer.MAX_VALUE;

            for (int i = 0; i < n - 2; i++) {
                for (int j = i + 1; j < n - 1; j++) {
                    for (int k = j + 1; k < n; k++) {

                        if (nums[i] < nums[j]
                                && nums[k] < nums[j]) {

                            minSum = Math.min(
                                    minSum,
                                    nums[i] + nums[j] + nums[k]
                            );
                        }
                    }
                }
            }

            return minSum == Integer.MAX_VALUE ? -1 : minSum;
        }
    }

    /**
     * Examines each possible peak and rescans both sides to find its cheapest valid triplet.
     *
     * <h2>Approach: Peak Enumeration With Side-Minimum Scans</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * For a fixed middle position, the cheapest triplet uses the smallest value on each side. I scan
     * the two ranges independently and compare their minima with the peak. If either minimum is too
     * high, that whole peak is impossible. Otherwise I only evaluate its cheapest combination. This
     * drops a factor of n compared with testing every triple, while still using constant auxiliary
     * space.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The choices on either side of a fixed middle index are independent. Replacing a side with its
     * minimum can only improve a valid sum.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize the global minimum to {@code Integer.MAX_VALUE}.</li>
     *   <li>For each interior {@code j}, reset both side minima to the sentinel.</li>
     *   <li>Scan {@code [0, j)} and {@code (j, n)} to determine their minima. Update the global
     *       minimum when both are strictly below the peak.</li>
     *   <li>Translate the untouched sentinel to {@code -1}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code leftMin} and {@code rightMin} are recomputed separately for each {@code j}. Each
     *       side is nonempty for an interior index.</li>
     *   <li>The code tests the two minima only after both scans, so even an impossible peak incurs
     *       both scans.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [8,6,1,5,3]
     * minSum = MAX_VALUE. Reset side minima for each row.
     * j   peak   leftMin   rightMin   result
     * 1     6       8         1       skip
     * 2     1       6         3       skip
     * 3     5       1         3       minSum = 9
     * Output: 9
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * If either minimum reaches or exceeds the peak, every choice on that side fails. Otherwise the
     * minima give a valid triplet with the smallest sum for this peak. Every interior index is
     * tested, so the smallest of those sums solves the problem.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Time is Θ(n^2) for length {@code n}. Each of the n - 2 peaks scans a total of n - 1 side
     *       elements.</li>
     *   <li>Auxiliary space and scalar output space are O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>With only three elements, the two scans each read a single value.</li>
     *   <li>A minimum equal to the peak makes that peak unusable.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses constant space and avoids enumerating side-value combinations.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Adjacent peaks repeat much of the same scanning work. Prefix and suffix precomputation
     *       removes that duplication at the cost of linear storage.</li>
     * </ul>
     */
    record MiddleElementEnumeration() {

        public int minimumSum(int[] nums) {
            int n = nums.length;
            int minSum = Integer.MAX_VALUE;

            for (int j = 1; j < n - 1; j++) {

                int leftMin = Integer.MAX_VALUE;
                int rightMin = Integer.MAX_VALUE;

                for (int i = 0; i < j; i++) {
                    leftMin = Math.min(leftMin, nums[i]);
                }

                for (int k = j + 1; k < n; k++) {
                    rightMin = Math.min(rightMin, nums[k]);
                }

                if (leftMin < nums[j] && rightMin < nums[j]) {
                    minSum = Math.min(
                            minSum,
                            leftMin + nums[j] + rightMin
                    );
                }
            }

            return minSum == Integer.MAX_VALUE ? -1 : minSum;
        }
    }

    /**
     * Precomputes minimum values from both ends so each potential peak takes constant time.
     *
     * <h2>Approach: Prefix and Suffix Minimum Arrays</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I need the lowest value on each side of an interior position. I build an inclusive prefix
     * minimum array in a forward pass and an inclusive suffix minimum array in a backward pass.
     * Looking one slot away from the peak in each array gives the two cheapest legal side positions.
     * I check those values against the peak and keep the least valid sum. Three linear passes give
     * linear time with two extra arrays.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Adjacent ranges share all but one value. Their minimum can be extended by comparing just the
     * new value with the previously computed minimum.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code prefixMin[0]} from the first input value and propagate minimums
     *       forward.</li>
     *   <li>Initialize {@code suffixMin[n - 1]} from the last input value and propagate minimums
     *       backward.</li>
     *   <li>For each interior {@code j}, read {@code prefixMin[j - 1]} and {@code suffixMin[j + 1]}.</li>
     *   <li>If both values are below the peak, update {@code minSum}. Return {@code -1} if no update
     *       occurred.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code prefixMin[i]} includes all values through {@code i}; {@code suffixMin[i]}
     *       includes all values from {@code i} onward.</li>
     *   <li>Both auxiliary arrays store minimum values. The implementation evaluates a triplet sum
     *       only after the strict comparisons pass.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [8,6,1,5,3]
     * Forward: prefixMin = [8,6,1,1,1].
     * Backward: suffixMin = [1,1,1,3,3].
     * minSum = MAX_VALUE.
     * j=1 reads (8,1) around 6. Skip.
     * j=2 reads (6,3) around 1. Skip.
     * j=3 reads (1,3) around 5. Update minSum to 9.
     * Output: 9
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each minimum array is correct by induction over its construction order. The offset lookups
     * exclude the middle index. When both side minima are smaller, replacing either with a different
     * eligible value cannot improve the sum. Checking every peak gives the global minimum.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Time is Θ(n) for length {@code n}, from two precomputation passes and one peak scan.</li>
     *   <li>Auxiliary space is Θ(n) for two arrays of length n. The scalar result uses O(1) space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Index 1 and index {@code n - 2} have valid lookups at the boundaries.</li>
     *   <li>Duplicated minima pose no problem because each lookup draws from only its own side.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Both sides are available by index for any interior position after precomputation,
     *       independent of traversal order.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The current scan uses each prefix minimum only once. The rolling-prefix variant saves
     *       that array while retaining linear time.</li>
     * </ul>
     */
    record PrefixSuffixSum() {

        public int minimumSum(int[] nums) {
            int n = nums.length;
            int[] prefixMin = new int[n];
            int[] suffixMin = new int[n];

            prefixMin[0] = nums[0];

            for (int i = 1; i < n; i++) {
                prefixMin[i] = Math.min(
                        prefixMin[i - 1], nums[i]
                );
            }

            suffixMin[n - 1] = nums[n - 1];

            for (int i = n - 2; i >= 0; i--) {
                suffixMin[i] = Math.min(
                        suffixMin[i + 1], nums[i]
                );
            }

            int minSum = Integer.MAX_VALUE;

            for (int j = 1; j < n - 1; j++) {
                int leftMin = prefixMin[j - 1];
                int rightMin = suffixMin[j + 1];

                if (leftMin < nums[j] && rightMin < nums[j]) {
                    minSum = Math.min(
                            minSum,
                            leftMin + nums[j] + rightMin
                    );
                }
            }

            return minSum == Integer.MAX_VALUE ? -1 : minSum;
        }
    }

    /**
     * Combines precomputed suffix minima with a running minimum on the left.
     *
     * <h2>Approach: Suffix Minimum Array With a Rolling Prefix</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I prepare constant-time right-side minimum lookups by scanning backward. Then I scan peaks
     * forward, carrying the smallest value seen strictly before the current peak. When both supplied
     * minima are smaller than the peak, I consider their sum. Only after the check do I include the
     * current value in the running left minimum. This gives linear time with one extra array, and it
     * leaves the input untouched.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The right side must be available in advance during a forward peak scan. The left side grows by
     * one element per iteration, so a single running value is enough.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Fill {@code suffixMin} from the end, using the last input value as the base.</li>
     *   <li>Set {@code leftMin = nums[0]} and {@code minSum = Integer.MAX_VALUE}.</li>
     *   <li>At each interior {@code j}, get the right minimum from {@code suffixMin[j + 1]}.
     *       Evaluate the sum only when both minima are below the peak.</li>
     *   <li>Update {@code leftMin} with the current value for the next peak. Translate the sentinel
     *       to {@code -1} if it survives.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The right lookup starts at {@code j + 1}, so the current peak cannot be reused.</li>
     *   <li>{@code leftMin = Math.min(leftMin, nums[j])} runs even when the current peak fails.
     *       Moving it before the validation would change the left-side invariant.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [8,6,1,5,3]
     * suffixMin = [1,1,1,3,3]. leftMin = 8, minSum = MAX_VALUE.
     * j=1: left 8, peak 6, right 1. Skip, then leftMin becomes 6.
     * j=2: left 6, peak 1, right 3. Skip, then leftMin becomes 1.
     * j=3: left 1, peak 5, right 3. minSum becomes 9. leftMin stays 1.
     * Output: 9
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * At iteration entry the running minimum covers exactly the left-side range, and the suffix
     * lookup is the true minimum on the right. A failed comparison rules out the entire peak. A
     * successful comparison gives its cheapest triplet. The next update maintains the invariant.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Time is Θ(n) for length {@code n}, with a suffix pass and a peak pass.</li>
     *   <li>Auxiliary space is Θ(n) for the suffix array. The scalar result uses O(1) space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Length three yields one peak check. Strict comparison rejects plateaus at the peak.</li>
     *   <li>For a monotone array every peak lacks a valid side and returns the sentinel encoding
     *       {@code -1}.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses one fewer length-n buffer than the two-array version and has a simple forward scan.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Exchanging random access to prefix minima for a rolling value commits this
     *       implementation to forward processing. The suffix array still uses linear memory.</li>
     * </ul>
     */
    record RunningPrefixMinSuffixMin() {

        public int minimumSum(int[] nums) {
            int n = nums.length;
            int[] suffixMin = new int[n];

            // Precompute suffix minimums.
            suffixMin[n - 1] = nums[n - 1];

            for (int i = n - 2; i >= 0; i--) {
                suffixMin[i] = Math.min(
                        nums[i], suffixMin[i + 1]
                );
            }

            int leftMin = nums[0];
            int minSum = Integer.MAX_VALUE;

            // Evaluate every possible mountain peak.
            for (int j = 1; j < n - 1; j++) {

                int rightMin = suffixMin[j + 1];

                // Validate the mountain property.
                if (leftMin < nums[j] && rightMin < nums[j]) {
                    minSum = Math.min(
                            minSum,
                            leftMin + nums[j] + rightMin
                    );
                }

                // Maintain the prefix minimum for the next peak.
                leftMin = Math.min(leftMin, nums[j]);
            }

            return minSum == Integer.MAX_VALUE ? -1 : minSum;

        }
    }
}
