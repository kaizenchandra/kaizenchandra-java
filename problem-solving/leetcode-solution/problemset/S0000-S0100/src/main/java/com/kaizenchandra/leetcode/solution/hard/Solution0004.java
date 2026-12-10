package com.kaizenchandra.leetcode.solution.hard;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0004;

import java.util.Objects;

public class Solution0004 {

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
