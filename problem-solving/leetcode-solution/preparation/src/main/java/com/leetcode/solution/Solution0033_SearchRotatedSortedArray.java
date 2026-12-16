package com.leetcode.solution;

/**
 * LeetCode 33. Given an ascending array of distinct integers that may have been rotated,
 * return the target's index in the given array, or -1 if it is absent.
 * The search must run in O(log n) time.
 */
public class Solution0033_SearchRotatedSortedArray {

    /**
     * Narrows the search by identifying which half is sorted at each step.
     *
     * <h2>Approach</h2>
     * <p>Single-pass binary search with sorted-half detection.</p>
     * <h3>Interview Explanation</h3>
     * <p>The rotation creates at most one drop in ascending order. At least one half
     * around the midpoint is sorted, so I can use that half's endpoints to tell whether
     * the target belongs there and discard the other half.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Check the midpoint of the current inclusive search range.</li>
     *   <li>If the left half is sorted, keep it only when the target is within its bounds.
     *       Otherwise, use the bounds of the sorted right half to choose the next range.</li>
     *   <li>Repeat until the target is found or the range is empty.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * nums = [4,5,6,7,0,1,2], target = 0
     * Index 3 holds 7. The target is outside the sorted left range [4,7).
     * Index 5 holds 1. The target is in the sorted left range [0,1).
     * Index 4 holds 0. Return 4.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(log n) time and O(1) auxiliary space.</p>
     */
    public record Solution() {
        public int search(int[] nums, int target) {
            int left = 0;
            int right = nums.length - 1;
            while (left <= right) {
                int middle = left + (right - left) / 2;
                int value = nums[middle];
                if (value == target) {
                    return middle;
                }

                if (nums[left] <= value) {
                    if (nums[left] <= target && target < value) {
                        right = middle - 1;
                    } else {
                        left = middle + 1;
                    }
                } else if (value < target && target <= nums[right]) {
                    left = middle + 1;
                } else {
                    right = middle - 1;
                }
            }
            return -1;
        }
    }

    /**
     * Locates the smallest value before searching one ascending segment.
     *
     * <h2>Approach</h2>
     * <p>Find the rotation pivot, then perform ordinary binary search.</p>
     * <h3>Interview Explanation</h3>
     * <p>The pivot splits the array into two increasing segments. I find the pivot by
     * comparing the midpoint with the rightmost candidate for the minimum. Once I know
     * the split, the first array value tells me which segment could hold the target.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return -1 for an empty array.</li>
     *   <li>Find the minimum. When the midpoint value exceeds the right endpoint,
     *       keep the range strictly to its right. Otherwise, keep the midpoint and the
     *       range to its left.</li>
     *   <li>If there is a segment before the pivot and the target is at least the
     *       first value, search that segment. Otherwise, search from the pivot to the end.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * nums = [4,5,6,7,0,1,2], target = 0
     * The pivot search narrows [0,6] to [4,6], [4,5], then [4,4].
     * Since 0 is below the first value 4, binary-search indices 4 through 6.
     * Index 5 holds 1, so move left and find 0 at index 4.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(log n) time across two binary searches and O(1) auxiliary space.</p>
     */
    public class BinarySearch {
        public int search(int[] nums, int target) {
            if (nums.length == 0) {
                return -1;
            }

            int pivot = findPivot(nums);
            if (pivot > 0 && target >= nums[0]) {
                return binarySearch(nums, 0, pivot - 1, target);
            }
            return binarySearch(nums, pivot, nums.length - 1, target);
        }

        private int findPivot(int[] nums) {
            int left = 0;
            int right = nums.length - 1;
            while (left < right) {
                int middle = left + (right - left) / 2;
                if (nums[middle] > nums[right]) {
                    left = middle + 1;
                } else {
                    right = middle;
                }
            }
            return left;
        }

        private int binarySearch(int[] nums, int left, int right, int target) {
            while (left <= right) {
                int middle = left + (right - left) / 2;
                int value = nums[middle];
                if (value == target) {
                    return middle;
                }
                if (value < target) {
                    left = middle + 1;
                } else {
                    right = middle - 1;
                }
            }
            return -1;
        }
    }

    /**
     * Searches with an ordering that places the leading segment before the trailing segment.
     *
     * <h2>Approach</h2>
     * <p>Binary search with a rotation-aware comparison.</p>
     * <h3>Interview Explanation</h3>
     * <p>Values at least as large as the first value form the leading segment. Any values
     * below it come later in the array. I compare segment membership first and compare
     * numeric values within a segment. Under that ordering the whole array is sorted.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Use the first element to classify the target into a segment.</li>
     *   <li>At each midpoint, return its index on equality. Otherwise decide whether
     *       the midpoint comes before the target in segment order, then in numeric order.</li>
     *   <li>Discard the half before or after the midpoint as in ordinary binary search.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * nums = [4,5,6,7,0,1,2], target = 0
     * Index 3 holds 7 in the leading segment and comes before the target.
     * Index 5 holds 1 in the target's segment and comes after the target.
     * Index 4 holds 0. Return 4.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(log n) time and O(1) auxiliary space.</p>
     */
    public record RotationOrderSolution() {
        public int search(int[] nums, int target) {
            if (nums.length == 0) {
                return -1;
            }

            int first = nums[0];
            boolean targetInLeadingSegment = target >= first;
            int left = 0;
            int right = nums.length - 1;
            while (left <= right) {
                int middle = left + (right - left) / 2;
                int value = nums[middle];
                if (value == target) {
                    return middle;
                }

                boolean valueInLeadingSegment = value >= first;
                boolean comesBeforeTarget = valueInLeadingSegment == targetInLeadingSegment
                        ? value < target
                        : valueInLeadingSegment;
                if (comesBeforeTarget) {
                    left = middle + 1;
                } else {
                    right = middle - 1;
                }
            }
            return -1;
        }
    }

    /**
     * Checks one position at a time as a baseline for the logarithmic approaches.
     *
     * <h2>Approach</h2>
     * <p>Linear scan.</p>
     * <h3>Interview Explanation</h3>
     * <p>Checking each index finds the target regardless of where the rotation occurred.
     * This gives a baseline for understanding and testing the binary searches.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Visit every index from left to right.</li>
     *   <li>Return the first index with the target value, or -1 after the scan ends.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * nums = [4,5,6,7,0,1,2], target = 0
     * Values 4,5,6,7 fail the equality check. The next value is 0, at index 4.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) worst-case time and O(1) auxiliary space. The problem requires logarithmic time.</p>
     */
    public record LinearScanSolution() {
        public int search(int[] nums, int target) {
            for (int index = 0; index < nums.length; index++) {
                if (nums[index] == target) {
                    return index;
                }
            }
            return -1;
        }
    }
}
