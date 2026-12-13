package com.kaizenchandra.leetcode.solution.hard;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0004;

import java.util.Objects;

/**
 * LeetCode 4. Median of Two Sorted Arrays.
 * Finds the median of two sorted arrays.
 *
 * @see <a href="https://leetcode.com/problems/median-of-two-sorted-arrays/description/">LeetCode problem</a>
 */
public class Solution0004 {

    /**
     * <h2>Approach: Full Two-Pointer Merge</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I turn the two sorted arrays into one sorted sequence by comparing their next unconsumed values.
     * Once one array runs out, I append the other tail. The completed array gives direct access to the one
     * middle value or the two I need to average. This takes linear time and linear extra storage. It's a
     * straightforward baseline for explaining the ordering before considering a partial merge or a
     * logarithmic partition search.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The smallest unconsumed value must be at the head of one of the remaining sorted suffixes.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate {@code merged} for the combined length and set {@code i} , {@code j} , and {@code k}
     *       to zero.</li>
     *   <li>Copy the smaller head until an input runs out, then copy the surviving tail.</li>
     *   <li>Read index {@code mid} for odd length or average the two middle values for even length.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code i} and {@code j} track input positions, and {@code k} tracks the next output slot.</li>
     *   <li>The comparison uses {@code <=} , so a tie chooses {@code nums1} first.</li>
     *   <li>{@code mid = total / 2} is the upper middle index when {@code total} is even.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums1 = [1, 6], nums2 = [2, 4]
     * Start: i = j = k = 0.
     * Compare heads and copy 1, 2, 4. nums2 is exhausted.
     * Copy the remaining 6. merged = [1, 2, 4, 6].
     * total = 4, mid = 2, average 2 and 4.
     * Output: 3.0.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each append selects the smallest remaining value, so the merged prefix contains the values in rank
     * order. The middle index or pair therefore gives the median.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(m + n) for input lengths m and n, including all tail copies.</li>
     *   <li><b>Auxiliary space.</b> O(m + n) for the merged array. Output is a scalar.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>One input can be empty. Both empty inputs cause an out-of-bounds access.</li>
     *   <li>Even medians add the two {@code int} values before converting to {@code double} .</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>The whole merged order is easy to inspect when explaining the approach.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Exceeds the problem's logarithmic time requirement.</li>
     *   <li>For unrestricted inputs, the central sum or the combined array length can overflow an int.
     *       Sorted, non-null inputs are assumed.</li>
     * </ul>
     */
    public record TwoPointerMerge() implements LeetcodeProblem0004 {

        @Override
        public double findMedianSortedArrays(int[] nums1, int[] nums2) {
            int m = nums1.length;
            int n = nums2.length;

            int[] merged = new int[m + n];

            int i = 0;
            int j = 0;
            int k = 0;

            // merge both sorted arrays
            /*
            System.arraycopy(nums1, 0, merged, 0, m);
            System.arraycopy(nums2, 0, merged, m, n);
            Arrays.sort(merged);
             */
            while (i < m && j < n) {
                if (nums1[i] <= nums2[j]) merged[k++] = nums1[i++];
                else merged[k++] = nums2[j++];
            }
            while (i < m) {
                merged[k++] = nums1[i++];
            }

            while (j < n) {
                merged[k++] = nums2[j++];
            }

            int total = m + n;
            int mid = total / 2;

            if (total % 2 != 0) return merged[mid];
            return (merged[mid - 1] + merged[mid]) / 2.0;

        }

    }

    /**
     * <h2>Approach: Partial Merge with Two Retained Values</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I only need the middle rank, so I simulate the merge up to that rank and discard everything except
     * the last two values emitted. At each step I choose the smaller head, taking care to use the
     * surviving array once the other is exhausted. I return the latest value for an odd total or average
     * it with the previous one for an even total. This cuts the full merge's storage to constant space
     * while retaining linear time.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Values after the upper middle rank cannot affect the median, and at most two emitted values are
     * needed.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize both input pointers and both retained values to zero.</li>
     *   <li>Consume heads through {@code totalLength / 2} inclusive, shifting {@code currentValue} to
     *       {@code previousValue} before each selection.</li>
     *   <li>Use the parity of the total to select the result.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The guard checks {@code firstPointer < firstArrayLength} before reading the first head.</li>
     *   <li>A tie or exhausted second array favors the first array when it still has a value.</li>
     *   <li>The loop counts merged ranks with {@code mergedIndex} without saving a merged sequence.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums1 = [], nums2 = [2, 4, 8, 9]
     * Start: pointers at 0, previousValue = currentValue = 0.
     * mergedIndex = 0: take 2, retained (0, 2).
     * mergedIndex = 1: take 4, retained (2, 4).
     * mergedIndex = 2: take 8, retained (4, 8). Stop before 9.
     * Output: 6.0.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The head selection emits values in rank order. At the last iteration {@code currentValue} has the
     * upper middle rank, and {@code previousValue} has the adjacent lower rank when needed.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(m + n) for arrays of lengths m and n. The loop emits floor((m + n) / 2) + 1
     *       values.</li>
     *   <li><b>Auxiliary space.</b> O(1), with scalar output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>One empty array is supported. With both empty, the first iteration tries to read the second
     *       array.</li>
     *   <li>Duplicates are emitted one at a time.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Stops halfway and avoids allocating a combined array.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Exceeds the problem's logarithmic time requirement.</li>
     *   <li>For unrestricted inputs, the even-median sum or the combined length can overflow an int. The
     *       method assumes sorted, non-null arrays.</li>
     * </ul>
     */
    public record OptimizedMergeSortWithoutExtraArray() implements LeetcodeProblem0004 {
        @Override
        public double findMedianSortedArrays(int[] nums1, int[] nums2) {
            int firstArrayLength = nums1.length;
            int secondArrayLength = nums2.length;
            int totalLength = firstArrayLength + secondArrayLength;
            int firstPointer = 0;
            int secondPointer = 0;
            int previousValue = 0;
            int currentValue = 0;
            // Only process elements until the median position.
            for (int mergedIndex = 0; mergedIndex <= totalLength / 2; mergedIndex++) {
                previousValue = currentValue;
                if (firstPointer < firstArrayLength &&
                        (secondPointer >= secondArrayLength ||
                                nums1[firstPointer] <= nums2[secondPointer]))
                    currentValue = nums1[firstPointer++];
                else
                    currentValue = nums2[secondPointer++];


            }

            // Odd number of elements
            if ((totalLength & 1) == 1)
                return currentValue;

            // Even number of elements
            return (previousValue + currentValue) / 2.0;
        }
    }

    /**
     * <h2>Approach: Binary Search on the Shorter Array's Partition</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I choose how many elements to take from the shorter array into the left half. That choice determines
     * how many I take from the longer array. I only have to compare the two boundaries across the cut
     * because both inputs are sorted. If the shorter array's left boundary is too big, I move its cut
     * left. If the other left boundary is too big, I move the shorter array's cut right. A valid cut gives
     * the largest value on the left and the smallest value on the right. That finds the median in
     * logarithmic time with constant live working space. I deliberately search the shorter array so its
     * candidate cuts keep the complementary cut in range. Empty cuts use sentinels, which lets the same
     * comparisons handle an empty input array. For an even total I widen the addition before averaging.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The median depends on the boundary values of a rank-balanced cut, so the interior values can stay
     * untouched.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Validate the inputs and designate {@code smaller} and {@code larger} .</li>
     *   <li>Reserve {@code halfLength} slots for the left side and search cuts from zero through
     *       {@code smaller.length} .</li>
     *   <li>Form the cut pair and move the search interval according to the failing cross-boundary
     *       comparison.</li>
     *   <li>Return the largest left value for an odd total or average the two boundary values for an even
     *       total.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code Partition.of()} substitutes integer extremes for missing boundaries.</li>
     *   <li>{@code second} cuts at {@code halfLength - partitionIndex} , which stays in bounds because the
     *       first array is shorter or equal.</li>
     *   <li>{@code calculateMedian()} widens the central addition to {@code long} .</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums1 = [7, 8], nums2 = [1, 2, 3, 4]
     * Start: halfLength = 3, left = 0, right = 2.
     * First cut 1, second cut 2: boundaries (7,8) and (2,3). 7 &gt; 3, so right = 0.
     * First cut 0, second cut 3: boundaries (MIN,7) and (3,4). The cuts are compatible.
     * Output: (3 + 4) / 2.0 = 3.5.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * If a left boundary exceeds the opposite right boundary, moving the offending cut farther into its
     * array can only worsen that violation. A compatible cut orders every left element before every right
     * element, and the left size fixes their ranks.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(log(1 + min(m, n)) + 1) for array lengths m and n.</li>
     *   <li><b>Auxiliary space.</b> O(1) live space for each pair of partition records. One pair may be
     *       allocated per iteration. Output is scalar.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>One empty array works via sentinels. Both empty arrays are rejected.</li>
     *   <li>Null inputs raise {@code NullPointerException} . Real integer extremes are allowed.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Matches the logarithmic requirement and handles even-median addition across the full
     *       {@code int} value range.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The boundary tests assume sorted input. Unsorted arrays may be rejected when no cut is found,
     *       or accepted with an incorrect median if a local cut happens to pass.</li>
     * </ul>
     */
    public record BinarySearch() implements LeetcodeProblem0004 {

        private static double findMedian(
                final int[] smaller, final int[] larger) {

            final long totalLength = (long) smaller.length + larger.length;
            final int halfLength = (int) ((totalLength + 1) / 2);
            final boolean evenLength = totalLength % 2 == 0;

            int left = 0;
            int right = smaller.length;

            while (left <= right) {

                final int partitionIndex = left + (right - left) / 2;

                final var first = Partition.of(smaller, partitionIndex);
                final var second = Partition.of(larger, halfLength - partitionIndex);

                if (first.isCompatibleWith(second)) {
                    return calculateMedian(first, second, evenLength);
                }

                if (first.maxLeft() > second.minRight()) {
                    right = partitionIndex - 1;
                } else {
                    left = partitionIndex + 1;
                }
            }

            throw new IllegalArgumentException(
                    "No valid partition found. Input arrays must be sorted");
        }

        private static double calculateMedian(
                final Partition first,
                final Partition second,
                final boolean evenLength) {

            final int maxLeft = Math.max(first.maxLeft(), second.maxLeft());

            if (!evenLength) {
                return maxLeft;
            }

            final int minRight = Math.min(first.minRight(), second.minRight());

            return ((long) maxLeft + minRight) / 2.0;
        }

        private static void validateInputs(
                final int[] nums1, final int[] nums2) {

            Objects.requireNonNull(nums1, "nums1 must not be null");
            Objects.requireNonNull(nums2, "nums2 must not be null");

            if (nums1.length == 0 && nums2.length == 0) {
                throw new IllegalArgumentException(
                        "At least one input array must be non-empty");
            }
        }

        @Override
        public double findMedianSortedArrays(
                final int[] nums1, final int[] nums2) {

            validateInputs(nums1, nums2);

            return nums1.length <= nums2.length
                    ? findMedian(nums1, nums2)
                    : findMedian(nums2, nums1);
        }

        /**
         * Stores the boundary values on each side of a cut.
         *
         * @param maxLeft the largest left value, or the minimum int sentinel
         * @param minRight the smallest right value, or the maximum int sentinel
         */
        private record Partition(int maxLeft, int minRight) {

            private static Partition of(final int[] nums, final int index) {

                return new Partition(
                        index == 0 ? Integer.MIN_VALUE : nums[index - 1],
                        index == nums.length ? Integer.MAX_VALUE : nums[index]
                );
            }

            private boolean isCompatibleWith(final Partition other) {
                return maxLeft <= other.minRight()
                        && other.maxLeft() <= minRight;
            }
        }
    }

}
