package com.leetcode.solution.sum;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * LeetCode 16. 3Sum Closest. Returns the sum of three elements at distinct indices whose
 * sum is closest to the target.
 *
 * <h2>Approach: Delegated Range-Pruned Two-Pointer Search</h2>
 *
 * <h3>Interview Explanation</h3>
 * <p>
 * I forward the input to the optimized two-pointer implementation. It seeds the best sum from the
 * first three values and then sorts. Each anchor has a minimum and a maximum attainable sum, so
 * some anchors need only a boundary comparison. If the target lies inside an anchor's range, the
 * delegate scans inward, comparing each candidate by its distance to the target and preferring the
 * smaller sum on ties. The entry point inherits the delegate's in-place sort and early exits.
 * </p>
 *
 * <h3>Intuition</h3>
 * <p>
 * The sorted order bounds the sums attainable by an anchor and establishes when later anchors
 * cannot improve the answer.
 * </p>
 *
 * <h3>Algorithm</h3>
 * <ol>
 *   <li>Construct an {@link OptimizeSolution} and forward {@code nums} and {@code target}.</li>
 *   <li>The delegate checks the first three values, sorts, and applies its minimum/maximum tests
 *       before a possible pointer scan.</li>
 *   <li>Return the delegate's chosen sum.</li>
 * </ol>
 *
 * <h3>Code Walkthrough</h3>
 * <ul>
 *   <li>The outer {@code threeSumClosest} method owns no search state; {@code bestSum} and pointer
 *       updates live in the delegate.</li>
 *   <li>{@code closerSum} defines deterministic tie-breaking beyond the unique-answer problem
 *       contract.</li>
 * </ul>
 *
 * <h3>Dry Run</h3>
 * <pre>
 * Input [-4,0,2,7], target 4. Delegate seeds bestSum = -2.
 * Anchor -4 brackets the target with minimum -2 and maximum 5.
 * The scan sees 3 then 5; both differ by 1, so it keeps 3.
 * Next anchor 0 has minimum 9, then the scan stops.
 * Output 3.
 * </pre>
 *
 * <h3>Why This Approach Works</h3>
 * <p>
 * Delegation preserves all candidates and decisions. When a sorted anchor range excludes the
 * target, its nearest bound dominates that anchor's other candidates.
 * </p>
 *
 * <h3>Complexity Analysis</h3>
 * <ul>
 *   <li><b>Time complexity</b> is O(n^2) worst case for n values, including sorting. Pruned scans
 *       can leave only O(n) work after sorting.</li>
 *   <li><b>Auxiliary space complexity</b> is O(1) beyond the primitive sort's possible O(n)
 *       workspace.</li>
 * </ul>
 *
 * <h3>Edge Cases</h3>
 * <ul>
 *   <li>Fewer than three values are rejected by the delegate. An exact sum can return the target
 *       directly.</li>
 * </ul>
 *
 * <h3>Advantages</h3>
 * <ul>
 *   <li>Keeps the existing public call path tied to the optimized implementation.</li>
 * </ul>
 *
 * <h3>Limitations and Trade-offs</h3>
 * <ul>
 *   <li>Reorders the input and uses checked narrowing when the selected sum is outside the int
 *       range.</li>
 * </ul>
 *
 * <p><a href="https://leetcode.com/problems/3sum-closest/">LeetCode problem</a></p>
 */
public class Solution0016_3SumClosest {

    /** Uses the pruned two-pointer search. */
    public int threeSumClosest(int[] nums, int target) {
        return new OptimizeSolution().threeSumClosest(nums, target);
    }

    /**
     * Scans each distinct anchor's suffix inward and keeps the closest achievable sum.
     *
     * <h2>Approach: Sorted Two-Pointer Closest-Sum Search</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I seed a valid best sum from the first three values, sort, and fix each distinct first value.
     * For the suffix I start with the outermost pointers. If their combined sum with the anchor is
     * below the target, moving right inward would only make that sum smaller, so I increase left.
     * For an over-target sum I decrease right instead. I score the current sum before discarding
     * its side, skip repeated pointer values, and return immediately if the distance reaches zero.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Knowing the sorted order lets one evaluated boundary sum dominate all pairs discarded by a
     * pointer move.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Seed {@code bestSum} with {@code sumFirstThree}, then sort in place.</li>
     *   <li>For each distinct anchor call {@code scanClosestPair}. If it returns the target,
     *       stop.</li>
     *   <li>Otherwise continue and narrow the final sum with {@code Math.toIntExact}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code closerSum} compares long absolute distances and breaks equal distances toward
     *       the smaller sum.</li>
     *   <li>The pointer helper uses a {@code do} loop to move at least once and skip
     *       duplicates.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [1,-3,4,2], target 3. Seed bestSum = 2.
     * Sorted [-3,1,2,4]. At anchor -3, test 2, then 3 after left moves.
     * Output 3 immediately.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * For a below-target sum at the current rightmost partner, other pairs using that left value
     * have sums no higher and cannot improve it. The over-target case is symmetric. Duplicate
     * values repeat already represented candidates.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n^2) worst case for n values. Exact matches can shorten the
     *       scan, but sorting still runs.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1) scan state, with up to O(n) primitive-sort
     *       workspace.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Fewer than three inputs throw. Equal-distance sums prefer the smaller one.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Improves over one binary search for every fixed pair, without map or tree storage.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Reorders the array and may scan ranges the optimized variant can bound away. Nonexact
     *       out-of-int results throw when narrowed.</li>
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
                bestSum = scanClosestPair(nums, first, target, bestSum);
                if (bestSum == target) {
                    return target;
                }
            }
            return Math.toIntExact(bestSum);
        }
    }

    /**
     * Prunes anchors with one-sided ranges of attainable sums before a closest-pair scan.
     *
     * <h2>Approach: Sorted Two Pointers With Per-Anchor Range Pruning</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I sort the numbers and use each distinct anchor's next two values as its smallest possible
     * sum and the final two values as its largest. If even the minimum is at least the target, I
     * score that minimum and stop, because later anchors cannot lower it. If the maximum is at most
     * the target, that boundary is the best for this anchor, so I score it without scanning.
     * Otherwise I do the standard inward pointer search. This preserves the quadratic worst case
     * while reducing work on one-sided ranges.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * For a fixed anchor, an attainable bound is closest whenever the whole range is on one side of
     * the target.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Seed {@code bestSum} from the first three input values and sort.</li>
     *   <li>For each distinct {@code first}, compute {@code minimum}. Update and break if it
     *       reaches or exceeds the target.</li>
     *   <li>Otherwise compute {@code maximum}. Score it when it is at most the target; use
     *       {@code scanClosestPair} for a straddling range.</li>
     *   <li>Return an exact match immediately when checked, otherwise narrow the final best
     *       sum.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code last} identifies the two greatest suffix values for every eligible anchor.</li>
     *   <li>The minimum branch breaks before the exact-match check, but final narrowing returns
     *       that exact value if it was selected.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [-4,1,2,5,6], target 8, seed = -1.
     * Anchor -4: minimum = -1, maximum = 7. Score 7 and skip its scan.
     * Anchor 1: minimum = 8. Score 8 and break.
     * Output 8.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Later anchor minima cannot decrease. A wholly below-target range is dominated by its maximum,
     * and a straddling range is handled by the monotone pointer argument.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n^2) worst case for n values, including sorting. If every
     *       visited anchor is pruned, post-sort work is at most O(n).</li>
     *   <li><b>Auxiliary space complexity</b> is O(1) search storage, with up to O(n)
     *       primitive-sort workspace.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A target below all sums stops on the first anchor. With fewer than three values the
     *       seed check throws.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids entire suffix traversals when the target is outside the current interval of
     *       possible sums.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Preserves the worst-case complexity and mutates input order. A selected sum outside int
     *       range cannot be returned.</li>
     * </ul>
     */
    public record OptimizeSolution() {
        public int threeSumClosest(int[] nums, int target) {
            long bestSum = sumFirstThree(nums);
            Arrays.sort(nums);
            int last = nums.length - 1;

            for (int first = 0; first < last - 1; first++) {
                if (first > 0 && nums[first] == nums[first - 1]) {
                    continue;
                }

                long minimum = (long) nums[first] + nums[first + 1] + nums[first + 2];
                if (minimum >= target) {
                    // Later anchors have minimum sums at least as large as this one.
                    bestSum = closerSum(bestSum, minimum, target);
                    break;
                }

                long maximum = (long) nums[first] + nums[last - 1] + nums[last];
                if (maximum <= target) {
                    bestSum = closerSum(bestSum, maximum, target);
                } else {
                    bestSum = scanClosestPair(nums, first, target, bestSum);
                }
                if (bestSum == target) {
                    return target;
                }
            }
            return Math.toIntExact(bestSum);
        }
    }

    /**
     * Compares every legal triplet sum unless an exact hit makes further work unnecessary.
     *
     * <h2>Approach: Exhaustive Three-Index Closest Sum</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I start with the sum of the first three values so the current best always describes a real
     * triple. I then enumerate ordered indices and reuse the first two values' sum across the
     * innermost loop. If a candidate hits the target I return immediately. Otherwise I compare its
     * absolute distance and keep the smaller sum if distances tie. This gives a direct baseline
     * with constant working space, without sorting or changing the input.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * With three strictly increasing indices, every legal combination corresponds to exactly one
     * loop iteration.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code bestSum} with {@code sumFirstThree(nums)}.</li>
     *   <li>Enumerate {@code first < second < third}, computing {@code pairSum} once per fixed
     *       pair.</li>
     *   <li>Return on an exact hit; otherwise compare candidates with {@code closerSum}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>Long arithmetic protects both the sum and the distance calculation for int inputs.</li>
     *   <li>The initial candidate can be checked again during the first loop iteration.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [1,2,4,6], target 10, seed 7.
     * Triples in index order yield 7,9,11,12.
     * 9 improves the best. 11 ties the distance, so keep 9.
     * Output 9.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Enumeration covers the optimum, and the update preserves the closest candidate evaluated so
     * far. Distance zero finishes the search safely.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n^3) worst case for n values, O(1) on a first-iteration
     *       exact hit.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Exactly three values give their sum. Shorter arrays are rejected.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Useful as a reference for testing pruning or tie-breaking.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Cubic work can dominate quickly. Checked int conversion may throw on generalized
     *       inputs.</li>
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
     * Tests the suffix values immediately bracketing the complement of each fixed pair.
     *
     * <h2>Approach: Sorted Pair Enumeration With a Lower Bound</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I sort the array and fix two indices. The third value I would like is target minus the pair
     * sum, so I binary-search the suffix for the first value at least that large. The closest
     * feasible value must be at that position or just before it. I check those two candidates when
     * they exist and keep the best sum, returning any exact hit immediately. This makes the
     * nearest-value argument straightforward, with a logarithmic search for each pair.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * In a sorted suffix, values farther from the complement on either side only increase the
     * distance.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Seed {@code bestSum} from three original values and sort.</li>
     *   <li>For every fixed pair calculate {@code pairSum}, set {@code suffixStart}, and call
     *       {@code lowerBound}.</li>
     *   <li>Compare the value at {@code insertionPoint} if within bounds and its predecessor if
     *       within the suffix.</li>
     *   <li>Return the target for an exact best sum or the checked best value after all pairs.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code lowerBound} searches a half-open interval and accepts a long complement, even
     *       beyond the int domain.</li>
     *   <li>The predecessor check uses {@code insertionPoint > suffixStart} to avoid reusing the
     *       fixed pair.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [5,1,8,2], target 9. Seed = 14, sorted [1,2,5,8].
     * Pair 1,2 wants 6 in [5,8]. Insertion point holds 8, giving 11.
     * Its predecessor 5 gives 8, closer by one. Remaining pairs do not improve it.
     * Output 8.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The nearest suffix value must border the insertion point. Each ordered index pair is
     * considered, and choosing the better of the two neighbors covers its optimum.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n^2 log(n + 1)) worst case for n values. An exact match can
     *       end the pair loop early.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1) scan storage, with up to O(n) primitive-sort
     *       workspace.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>If the complement is below or above the suffix, just one neighbor exists. Fewer than
     *       three values throw.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Cleanly separates suffix eligibility from nearest-value selection.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Reorders the input and has more search work than an inward sweep. Final narrowing can
     *       throw.</li>
     * </ul>
     */
    public record BinarySearch() {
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
    }

    /**
     * Searches over distinct values and uses counts to authorize repeated selections.
     *
     * <h2>Approach: Two Pointers on Sorted Distinct Values</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I count each number and sort only the distinct keys. For each anchor I sweep inward over
     * those keys, allowing the left pointer to start at the anchor only when there are two copies.
     * When the pointers meet I verify that the shared value has enough copies, including a third
     * when it also equals the anchor. For feasible pairs I score the sum and move by its relation
     * to the target. This can lower the work sharply when the original array has many duplicates.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Ordering value triples by their keys gives the same monotonicity as index-based two pointers,
     * and the frequency checks restore the distinct-index rule.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Seed {@code bestSum}, build {@code counts}, and sort the keys in {@code values}.</li>
     *   <li>For each anchor choose {@code left} according to its count and start {@code right} at
     *       the largest key.</li>
     *   <li>While the pointers have not crossed, enforce the count if they coincide, then compare
     *       the candidate and move inward.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>When {@code left < right}, only an anchor equal to {@code left} can repeat, and that
     *       case is validated on initialization.</li>
     *   <li>At {@code left == right}, the sole pair left uses the same key twice, so an
     *       insufficient count ends the scan for that anchor.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [-2,1,1,4,4], target 8. Seed = 0, keys [-2,1,4].
     * Anchor -2 scores 3 then 6, using two 4s.
     * Anchor 1 scores 6 then 9, which is closest. Anchor 4 would need three 4s.
     * Output 9.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each monotone pointer move discards pairs no closer than the scored boundary. Count checks
     * ensure that every scored value triple can be realized at distinct indices.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n + u^2) expected for n values and u unique keys, including
     *       O(u log(u + 1)) key sorting.</li>
     *   <li><b>Auxiliary space complexity</b> is O(u + 1) for counts and sorted keys.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>One distinct value is usable if it occurs at least three times. Shorter inputs fail
     *       before counting.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Preserves the input and avoids repeated scans over identical values.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Hash and stream setup adds overhead on distinct-heavy input. Best sums outside int
     *       range still fail checked narrowing.</li>
     * </ul>
     */
    public record FrequencyCounting() {
        public int threeSumClosest(int[] nums, int target) {
            long bestSum = sumFirstThree(nums);
            Map<Integer, Integer> counts = new HashMap<>();
            for (int value : nums) {
                counts.merge(value, 1, Integer::sum);
            }

            int[] values = counts.keySet().stream().mapToInt(Integer::intValue).sorted().toArray();
            for (int first = 0; first < values.length; first++) {
                int left = counts.get(values[first]) >= 2 ? first : first + 1;
                int right = values.length - 1;
                while (left <= right) {
                    if (left == right && counts.get(values[left]) < (first == left ? 3 : 2)) {
                        break;
                    }

                    long sum = (long) values[first] + values[left] + values[right];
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
     * For each third index, finds the closest earlier pair sum using a balanced search tree.
     *
     * <h2>Approach: Ordered Set of Earlier Pair Sums</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I scan the third index left to right. Before querying it I add all sums whose second index
     * just became eligible, so every stored pair ends before the current third. I need a pair sum
     * near target minus the third value, and a sorted set gives me the closest option on each side.
     * I score those two candidates and can stop on an exact hit. This avoids sorting the input and
     * collapses equal pair sums, but the tree can hold a quadratic number of distinct values.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * At a fixed third index, closeness reduces to finding the predecessor and successor of a
     * target pair sum among all earlier pairs.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code bestSum} and an empty {@code TreeSet} of long sums.</li>
     *   <li>For each {@code third}, add the pairs ending at {@code second = third - 1}.</li>
     *   <li>Query {@code floor(complement)} and {@code ceiling(complement)}, add the current third
     *       value, and score whichever candidates exist.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code pairSums} accumulates eligible sums across iterations. Distinct contributing
     *       identities are unnecessary once their largest index precedes {@code third}.</li>
     *   <li>{@code floor} and {@code ceiling} are inclusive, so an exact pair sum may be returned
     *       by both.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [1,5,-2,7], target 8. Seed = 4.
     * third 2: set {6}, complement 10; floor 6 gives 4, ceiling absent.
     * third 3: add -1 and 3, set {-1,3,6}. Complement = 1.
     * Floor -1 gives 6; ceiling 3 gives 10. Tie keeps 6.
     * Output 6.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every legal triple's earlier pair is present when its third index is processed. Only the two
     * bordering pair sums can attain minimum distance for that third index.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n^2 log(P + 1)) worst case for n values and P maximum
     *       distinct stored pair sums. With a first-query exact hit it can finish in O(1).</li>
     *   <li><b>Auxiliary space complexity</b> is O(P), with P at most O(n^2).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Absent floor or ceiling leaves one candidate. Repeated sums share a tree entry. Fewer
     *       than three values throw.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Preserves input order and gives a useful ordered-search formulation.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Boxed tree nodes can consume quadratic space, unlike a sorted two-pointer scan. A
     *       selected sum outside the int range throws.</li>
     * </ul>
     */
    public record OrderedPairSums() {
        public int threeSumClosest(int[] nums, int target) {
            long bestSum = sumFirstThree(nums);
            NavigableSet<Long> pairSums = new TreeSet<>();
            for (int third = 2; third < nums.length; third++) {
                // Both indices of every stored sum precede third.
                int second = third - 1;
                for (int first = 0; first < second; first++) {
                    pairSums.add((long) nums[first] + nums[second]);
                }

                long complement = (long) target - nums[third];
                Long lower = pairSums.floor(complement);
                Long upper = pairSums.ceiling(complement);
                if (lower != null) {
                    bestSum = closerSum(bestSum, lower + nums[third], target);
                }
                if (upper != null) {
                    bestSum = closerSum(bestSum, upper + nums[third], target);
                }
                if (bestSum == target) {
                    return target;
                }
            }
            return Math.toIntExact(bestSum);
        }
    }

    private static long scanClosestPair(int[] nums, int first, int target, long bestSum) {
        int left = first + 1;
        int right = nums.length - 1;
        while (left < right) {
            long sum = (long) nums[first] + nums[left] + nums[right];
            if (sum == target) {
                return target;
            }

            bestSum = closerSum(bestSum, sum, target);
            if (sum < target) {
                do {
                    left++;
                } while (left < right && nums[left] == nums[left - 1]);
            } else {
                do {
                    right--;
                } while (left < right && nums[right] == nums[right + 1]);
            }
        }
        return bestSum;
    }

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
}
