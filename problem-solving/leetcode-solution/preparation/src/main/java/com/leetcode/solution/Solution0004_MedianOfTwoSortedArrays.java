package com.leetcode.solution;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0004;

import java.util.Arrays;
import java.util.Objects;

/**
 * Provides six implementations for finding the median of two sorted arrays.
 *
 * <h2>LeetCode 4 - Median of Two Sorted Arrays</h2>
 * <p><b>Difficulty:</b> Hard</p>
 * <p><a href="https://leetcode.com/problems/median-of-two-sorted-arrays/">Official LeetCode problem</a></p>
 *
 * <h3>Problem Statement</h3>
 * <p>
 * Return the median of the two arrays considered together in nondecreasing order, counting every
 * occurrence. For an odd total length return the middle value. For an even total length return
 * the arithmetic mean of the two middle values.
 * </p>
 *
 * <h3>Example 1</h3>
 * <pre>
 * Input: nums1 = [1,3], nums2 = [2]
 * Output: 2.0
 * </pre>
 * <p>
 * Official example. The combined order is {@code [1,2,3]}, so the middle value is 2.
 * </p>
 *
 * <h3>Example 2</h3>
 * <pre>
 * Input: nums1 = [1,2], nums2 = [3,4]
 * Output: 2.5
 * </pre>
 * <p>
 * Official example. The middle values are 2 and 3, whose average is 2.5.
 * </p>
 *
 * <h3>Constraints</h3>
 * <ul>
 *   <li>Let {@code m = nums1.length} and {@code n = nums2.length}. Both input arrays are sorted
 *       in nondecreasing order.</li>
 *   <li>{@code 0 <= m, n <= 1_000} and {@code 1 <= m + n <= 2_000}.</li>
 *   <li>Every value lies between {@code -1_000_000} and {@code 1_000_000}, inclusive.</li>
 *   <li>The required overall time is {@code O(log(m + n))}.</li>
 * </ul>
 *
 * <p>
 * The nested approaches include three sorting or merging baselines and three logarithmic
 * searches.
 * </p>
 */
public class Solution0004_MedianOfTwoSortedArrays {

    /**
     * Copies both arrays into one buffer, sorts it, and reads the median ranks.
     *
     * <h2>Approach: Concatenation and Primitive Array Sorting</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I can turn this into the ordinary median problem by copying both arrays into one buffer and
     * sorting it. The middle position is the answer for odd lengths, and I average the two central
     * positions for even lengths. The implementation adds those two values as longs to avoid
     * integer overflow. This is an easy baseline to explain and also works if the input order
     * changes. The trade-off is an extra combined array and a full sort, so it misses the
     * logarithmic target.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The median depends on the ordering of the combined multiset, and concatenation retains all
     * occurrences.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Use {@code combinedLength} to require non-null inputs with a positive total.</li>
     *   <li>Copy {@code nums1} into {@code sorted} at the total size, then fill the suffix with
     *       {@code nums2}.</li>
     *   <li>Run {@code Arrays.sort(sorted)} and return {@code medianOf(sorted)}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code Math.toIntExact} checks that the requested array length fits in an int.</li>
     *   <li>{@code medianOf} uses index {@code sorted.length / 2}, and also the previous index when
     *       the length is even.</li>
     *   <li>{@code average} widens before adding and divides by {@code 2.0}.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input nums1 = [2,5], nums2 = [1,6]
     * total = 4, copy is [2,5,0,0].
     * After arraycopy sorted = [2,5,1,6].
     * After sorting sorted = [1,2,5,6].
     * Output (2 + 5) / 2.0 = 3.5.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Sorting places the required order statistics at their zero-based central indices, with
     * duplicates retained.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(T log(T + 1)) worst case for T = m + n elements. Copying
     *       costs Theta(T), which is also the best-case time when sorting takes linear work.</li>
     *   <li><b>Auxiliary space complexity</b> is O(T) for the combined buffer and any sorting
     *       workspace. The scalar result occupies O(1) space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty input array is permitted if the other has elements. Two empty arrays throw
     *       {@code IllegalArgumentException}.</li>
     *   <li>Null arrays throw {@code NullPointerException}. An unrepresentable combined length
     *       throws {@code ArithmeticException}.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Works on unsorted inputs and keeps both original arrays intact.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Full sorting gives a straightforward baseline and accepts unsorted arrays. Its worst-case
     *       time exceeds the problem requirement. Partition search uses the sorted-input guarantee
     *       and meets the logarithmic bound.</li>
     * </ul>
     */
    public record ConcatenateAndSort() implements LeetcodeProblem0004 {
        @Override
        public double findMedianSortedArrays(int[] nums1, int[] nums2) {
            int total = Math.toIntExact(combinedLength(nums1, nums2));
            int[] sorted = Arrays.copyOf(nums1, total);
            System.arraycopy(nums2, 0, sorted, nums1.length, nums2.length);
            Arrays.sort(sorted);
            return medianOf(sorted);
        }
    }

    /**
     * Merges both sorted inputs and extracts the central value or pair from the merged buffer.
     *
     * <h2>Approach: Full Two-Pointer Merge</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I use the merge step of merge sort because each input is already ordered. The smaller current
     * head is the next value in the combined order. I write it into the result buffer and advance
     * just its cursor. When an input runs out, the other input supplies the rest. The median is
     * easy to read from the buffer once it is full. This saves the sort and takes linear time, with
     * linear working storage for an array whose tail the median call never reads.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The smallest unmerged element must be one of the two current heads.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate {@code merged} at the checked combined length. Set {@code first} and
     *       {@code second} to zero.</li>
     *   <li>For every output index, call {@code takeFromFirst} and copy the chosen head, advancing
     *       its cursor.</li>
     *   <li>Call {@code medianOf(merged)} after filling all slots.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code takeFromFirst} favors the first on ties and detects an exhausted second array
     *       before reading its head.</li>
     *   <li>{@code medianOf} reads one middle value or calls the overflow-safe
     *       {@code average}.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input nums1 = [2,4], nums2 = [1,4]
     * first = second = 0. merged = [0,0,0,0].
     * Take second's 1, then first's 2. Both heads are now 4.
     * Take first's 4 on the tie, then take second's 4.
     * Output (2 + 4) / 2.0 = 3.0.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each write preserves a sorted prefix containing precisely the smallest values consumed so
     * far. Filling the buffer gives the central ranks directly.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(T) for T = m + n. Each value is copied once.</li>
     *   <li><b>Auxiliary space complexity</b> is Theta(T) for the merged array. Scalar output uses O(1) space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty side needs no special merge pass. Two empty inputs throw
     *       {@code IllegalArgumentException}.</li>
     *   <li>Null inputs are rejected, and {@code Math.toIntExact} rejects totals above
     *       {@code Integer.MAX_VALUE}.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Exploits sorted input, preserves input order, and makes the consumed values easy to
     *       inspect.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The full merge materializes values beyond the median and takes linear time, exceeding
     *       the problem requirement. The prefix merge keeps two values, and the partition
     *       search takes logarithmic time.</li>
     * </ul>
     */
    public record TwoPointerMerge() implements LeetcodeProblem0004 {
        @Override
        public double findMedianSortedArrays(int[] nums1, int[] nums2) {
            int[] merged = new int[Math.toIntExact(combinedLength(nums1, nums2))];
            int first = 0;
            int second = 0;
            for (int index = 0; index < merged.length; index++) {
                if (takeFromFirst(nums1, first, nums2, second)) {
                    merged[index] = nums1[first++];
                } else {
                    merged[index] = nums2[second++];
                }
            }
            return medianOf(merged);
        }
    }

    /**
     * Traverses the sorted merge order only through the upper middle while retaining the last two
     * values.
     *
     * <h2>Approach: Two-Pointer Merge Through the Middle</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I need only two ranks, so I perform the merge without building an array. I keep two read
     * cursors and move the current merged value into a previous slot each time I consume a new
     * head. Once I reach the upper middle index I stop. For an odd total, the current value is the
     * median. For an even total, the two saved values are the middle pair. This keeps working
     * storage constant and avoids scanning the tail, though traversing half the input is still
     * linear.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Later merged values cannot change the central ranks once those ranks have been consumed.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Compute {@code total} as a long, set {@code middle = (int) (total / 2)}, and initialize
     *       both cursors and saved values to zero.</li>
     *   <li>For {@code index <= middle}, shift {@code current} into {@code previous} and take the
     *       next sorted head.</li>
     *   <li>Return {@code current} for odd lengths or {@code average(previous, current)} for even
     *       lengths.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code first} and {@code second} track the remaining sorted suffixes.</li>
     *   <li>{@code previous} is meaningful for even lengths because at least two values are
     *       selected.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input nums1 = [1,5], nums2 = [2,6]
     * total = 4, middle = 2. Cursors and saved values start at zero.
     * index 0 takes 1, previous/current = 0/1.
     * index 1 takes 2, previous/current = 1/2.
     * index 2 takes 5, previous/current = 2/5. Stop.
     * Output 3.5.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The head selection produces exact merge order. Stopping at the upper middle preserves
     * precisely the ranks needed for both parity cases.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(T) for T = m + n, with exactly floor(T/2) + 1
     *       selections.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1). Scalar output uses O(1) space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>With one value, {@code previous} remains a placeholder and the odd-length branch
     *       returns {@code current}.</li>
     *   <li>Null arrays and a combined length of zero are rejected by {@code combinedLength}.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Eliminates the intermediate array and handles a combined length beyond a single Java
     *       array's capacity.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Requires sorted inputs. It reduces memory and work relative to a full merge, with a
     *       linear scan that misses the logarithmic target.</li>
     * </ul>
     */
    public record OptimizedMergeSortWithoutExtraArray() implements LeetcodeProblem0004 {
        @Override
        public double findMedianSortedArrays(int[] nums1, int[] nums2) {
            long total = combinedLength(nums1, nums2);
            int middle = (int) (total / 2);
            int first = 0;
            int second = 0;
            int previous = 0;
            int current = 0;
            for (long index = 0; index <= middle; index++) {
                previous = current;
                if (takeFromFirst(nums1, first, nums2, second)) {
                    current = nums1[first++];
                } else {
                    current = nums2[second++];
                }
            }
            return total % 2 == 0 ? average(previous, current) : current;
        }
    }

    /**
     * Finds a cut across the sorted inputs that places the first half of the combined order on the
     * left.
     *
     * <h2>Approach: Binary Search on the Smaller Array's Partition</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I split the combined order into two halves without merging. After assigning a cut in the
     * shorter array, the number of values on the left fixes the cut in the longer array. I compare
     * the two values just left of the cuts with the opposite right-side values. If one left value
     * is too large, the cut in that array moved too far right. Once both cross checks pass, the
     * largest left value is the odd-length median, or I pair it with the smallest right value for
     * an even length. Searching only the shorter array keeps the time logarithmic.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Sortedness gives ordered values within each half of an input. Only the two cross-array
     * boundary comparisons can invalidate a cut.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Choose {@code smaller} and {@code larger} by length and set the left-side quota
     *       {@code leftSize} to ceil(total/2).</li>
     *   <li>Binary-search {@code cut} in {@code [0, smaller.length]}. The second cut is
     *       {@code leftSize - cut}.</li>
     *   <li>Inspect both {@code Partition} boundaries. Decrease {@code high} if the first left
     *       bound is too large, or increase {@code low} if the second is too large.</li>
     *   <li>With a valid cut return the larger left bound or, for even totals, its average with the
     *       smaller right bound.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code Partition.at} uses integer extrema as empty-side sentinels.</li>
     *   <li>The backward-compatible {@code findMedian} entry point uses the same size-based
     *       ordering.</li>
     *   <li>{@code average} uses a long sum before division.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input nums1 = [7,8], nums2 = [1,2,3,4]
     * leftSize = 3, low = 0, high = 2.
     * cut 1 gives first borders 7/8, second 2/3. Set high = 0.
     * cut 0 gives first borders MIN/7, second 3/4. Both cross checks pass.
     * Output (3 + 4) / 2.0 = 3.5.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Because the left count is fixed, increasing the first cut decreases the second. A violated
     * comparison rules out every cut farther in the same direction, while a valid cut establishes
     * the two central ranks.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(1 + log(s + 1)) for s = min(m, n), and O(1) if the first
     *       cut works.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1) peak live storage. Two short-lived
     *       {@code Partition} values are created per iteration. Scalar output uses O(1) space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty shorter array uses its two sentinels. Actual integer extrema can tie the
     *       sentinels safely.</li>
     *   <li>Null inputs and a zero combined length are rejected.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses both sorted orders and can handle highly unbalanced input lengths with very few
     *       probes.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The rank-discard approach generalizes to any requested rank. This partition search
     *       finds both middle boundaries in one pass.</li>
     *   <li>Sortedness is a precondition. Failure to find a cut throws
     *       {@code IllegalArgumentException}, but some unsorted inputs can pass the local
     *       checks.</li>
     * </ul>
     */
    public record BinarySearch() implements LeetcodeProblem0004 {
        @Override
        public double findMedianSortedArrays(int[] nums1, int[] nums2) {
            long total = combinedLength(nums1, nums2);
            return nums1.length <= nums2.length
                    ? search(nums1, nums2, total)
                    : search(nums2, nums1, total);
        }

        public double findMedian(int[] smaller, int[] larger) {
            return findMedianSortedArrays(smaller, larger);
        }

        private static double search(int[] smaller, int[] larger, long total) {
            int leftSize = (int) ((total + 1) / 2);
            int low = 0;
            int high = smaller.length;
            while (low <= high) {
                int cut = low + (high - low) / 2;
                Partition first = Partition.at(smaller, cut);
                Partition second = Partition.at(larger, leftSize - cut);
                if (first.leftMax() > second.rightMin()) {
                    high = cut - 1;
                } else if (second.leftMax() > first.rightMin()) {
                    low = cut + 1;
                } else {
                    int leftMax = Math.max(first.leftMax(), second.leftMax());
                    int rightMin = Math.min(first.rightMin(), second.rightMin());
                    return total % 2 == 0 ? average(leftMax, rightMin) : leftMax;
                }
            }
            throw new IllegalArgumentException("No valid partition found. Input arrays must be sorted");
        }

        /**
         * Holds the values bordering a cut in one sorted input.
         *
         * @param leftMax last value on the left, or {@link Integer#MIN_VALUE} for an empty left side
         * @param rightMin first value on the right, or {@link Integer#MAX_VALUE} for an empty right side
         */
        private record Partition(int leftMax, int rightMin) {
            private static Partition at(int[] values, int cut) {
                return new Partition(
                        cut == 0 ? Integer.MIN_VALUE : values[cut - 1],
                        cut == values.length ? Integer.MAX_VALUE : values[cut]);
            }
        }
    }

    /**
     * Selects the middle ranks by eliminating values too early to occupy the requested rank.
     *
     * <h2>Approach: Order Statistics by Discarding Sorted Prefixes</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I express the median as one or two one-based ranks. To select a rank, I compare values about
     * halfway to that rank in the two remaining suffixes. The side with the smaller probe can give
     * up its examined prefix. I subtract the eliminated count from the rank and repeat. If one
     * suffix runs out, I can read the rank directly from the other. If the rank is one, I take the
     * smaller head. This gives logarithmic time and constant working state without constructing a
     * partition or a merged buffer.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * With probes no farther than half the current rank, the lesser probe's prefix can be placed
     * before the requested value in a sorted merge, including ties.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Select the upper middle rank {@code total / 2 + 1}. Select the lower rank too for an
     *       even total.</li>
     *   <li>In {@code select}, start with both suffixes intact and finish early when either is
     *       exhausted or {@code rank == 1}.</li>
     *   <li>Probe {@code firstCount} and {@code secondCount} positions forward, capped by each
     *       remaining length.</li>
     *   <li>Advance the suffix with the lesser probe and subtract the eliminated count from
     *       {@code rank}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code firstStart} and {@code secondStart} describe the unconsumed suffixes.</li>
     *   <li>{@code rank - 1} converts the residual rank to a zero-based offset when a suffix is
     *       exhausted.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input first = [2,4], second = [1,5,7]
     * total = 5, upper rank = 3. Both starts are 0.
     * half = 1. Probe 2 versus 1, discard 1 from second. rank = 2.
     * half = 1. Probe 2 versus 5, discard 2 from first. rank = 1.
     * Return the smaller remaining head, 4.
     * Output 4.0.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Break ties between the two probe values in favor of the side selected for removal. In
     * sorted merge order, the selected prefix then ends before the other probe. Its last
     * element can occupy at most position {@code firstCount + secondCount - 1}, which is
     * below {@code rank}. Subtracting the discarded prefix length preserves the order statistic.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(1 + log(T + 1)) for T = m + n. Each step removes
     *       floor(rank/2) items or exhausts a suffix. At most two ranks are selected.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1). Scalar output uses O(1) space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty side gives immediate indexing into the other. Duplicates count as distinct
     *       positions.</li>
     *   <li>Null inputs and a zero combined length are rejected.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>The helper solves any valid rank in the same sorted inputs, beyond the median use
     *       case.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>An even total runs two searches. The partition variant determines both central values
     *       in one search over the shorter array.</li>
     * </ul>
     */
    public record KthElement() implements LeetcodeProblem0004 {
        @Override
        public double findMedianSortedArrays(int[] nums1, int[] nums2) {
            long total = combinedLength(nums1, nums2);
            int upper = select(nums1, nums2, total / 2 + 1);
            return total % 2 == 0 ? average(select(nums1, nums2, total / 2), upper) : upper;
        }

        private static int select(int[] first, int[] second, long rank) {
            int firstStart = 0;
            int secondStart = 0;
            while (firstStart < first.length && secondStart < second.length) {
                if (rank == 1) {
                    return Math.min(first[firstStart], second[secondStart]);
                }

                int half = (int) (rank / 2);
                int firstCount = Math.min(half, first.length - firstStart);
                int secondCount = Math.min(half, second.length - secondStart);
                if (first[firstStart + firstCount - 1] <= second[secondStart + secondCount - 1]) {
                    firstStart += firstCount;
                    rank -= firstCount;
                } else {
                    secondStart += secondCount;
                    rank -= secondCount;
                }
            }

            int offset = (int) (rank - 1);
            return firstStart == first.length ? second[secondStart + offset] : first[firstStart + offset];
        }
    }

    /**
     * Selects the smallest integer value whose cumulative count reaches the requested rank.
     *
     * <h2>Approach: Value-Space Binary Search With Rank Counts</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I search over candidate values across the Java integer range. For each candidate, I use an
     * upper-bound search in both sorted arrays to count elements less than or equal to it. That
     * combined count can only rise as the candidate rises. If it is too small, I raise the lower
     * bound. Otherwise I keep the candidate and search for a smaller feasible one. The first
     * feasible value is the requested rank. The search has a fixed maximum of 32 count probes per
     * rank for Java ints, and each count costs two index searches.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The rank predicate is monotone over values, and its first satisfying point is an input value
     * even if many integers are absent.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Select rank {@code total / 2 + 1} and also rank {@code total / 2} for even totals.</li>
     *   <li>In each {@code select}, start with the inclusive bounds {@code Integer.MIN_VALUE} and
     *       {@code Integer.MAX_VALUE}.</li>
     *   <li>Use {@code upperBound} on both arrays to count values at most {@code candidate}.</li>
     *   <li>When {@code count < rank}, set {@code low} to the candidate plus one. Otherwise lower
     *       {@code high} to the candidate.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>Long bounds keep the midpoint and count arithmetic safe across the full integer
     *       domain.</li>
     *   <li>{@code upperBound} returns the first index with a value greater than {@code target}, or
     *       the array length.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input nums1 = [-2], nums2 = [0,7]
     * Select rank 2 with low = MIN, high = MAX.
     * candidate = -1 gives count 1, so low = 0.
     * Candidates 1073741823 and smaller keep lowering high.
     * With [low,high] = [0,1], candidate 0 gives count 2, so high = 0.
     * Output 0.0.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every value below the selected order statistic has too few entries at or below it. Every
     * value at or above it has enough, including duplicate values.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(log R * (1 + log(m + 1) + log(n + 1))), where R = 2^32 is
     *       the value domain and m and n are array lengths. An even total selects two ranks.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1). Scalar output uses O(1) space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty side contributes a zero count. Long search bounds allow both integer
     *       extrema.</li>
     *   <li>Null inputs and a zero combined length are rejected.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Generalizes to order statistics across multiple sorted inputs by adding more
     *       upper-bound counts.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The full Java {@code int} domain gives exactly 32 candidate probes per selected rank.
     *       With that fixed-width domain the search meets the logarithmic length bound. The
     *       partition search usually needs fewer boundary checks.</li>
     * </ul>
     */
    public record ValueBinarySearch() implements LeetcodeProblem0004 {
        @Override
        public double findMedianSortedArrays(int[] nums1, int[] nums2) {
            long total = combinedLength(nums1, nums2);
            int upper = select(nums1, nums2, total / 2 + 1);
            return total % 2 == 0 ? average(select(nums1, nums2, total / 2), upper) : upper;
        }

        private static int select(int[] first, int[] second, long rank) {
            long low = Integer.MIN_VALUE;
            long high = Integer.MAX_VALUE;
            while (low < high) {
                int candidate = (int) (low + (high - low) / 2);
                long count = (long) upperBound(first, candidate) + upperBound(second, candidate);
                if (count < rank) {
                    low = (long) candidate + 1;
                } else {
                    high = candidate;
                }
            }
            return (int) low;
        }

        private static int upperBound(int[] values, int target) {
            int low = 0;
            int high = values.length;
            while (low < high) {
                int middle = low + (high - low) / 2;
                if (values[middle] <= target) {
                    low = middle + 1;
                } else {
                    high = middle;
                }
            }
            return low;
        }
    }

    private static long combinedLength(int[] nums1, int[] nums2) {
        Objects.requireNonNull(nums1, "nums1 must not be null");
        Objects.requireNonNull(nums2, "nums2 must not be null");
        long length = (long) nums1.length + nums2.length;
        if (length == 0) {
            throw new IllegalArgumentException("At least one input array must be non-empty");
        }
        return length;
    }

    private static boolean takeFromFirst(int[] first, int firstIndex, int[] second, int secondIndex) {
        return secondIndex == second.length
                || (firstIndex < first.length && first[firstIndex] <= second[secondIndex]);
    }

    private static double medianOf(int[] sorted) {
        int middle = sorted.length / 2;
        return sorted.length % 2 == 0 ? average(sorted[middle - 1], sorted[middle]) : sorted[middle];
    }

    private static double average(int first, int second) {
        return ((long) first + second) / 2.0;
    }
}
