package com.leetcode.solution.sum;

import java.util.Arrays;

/**
 * 3Sum Closest. Requires at least three values and an answer that fits in an int.
 * When two sums are equally close, returns the smaller sum.
 */
public class Solution0016_3SumClosest {

    /** Uses the sorted two-pointer search. */
    public int threeSumClosest(int[] nums, int target) {
        return new Solution().threeSumClosest(nums, target);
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

    /**
     * Sorts the input in place and scans inward in O(n^2) time with O(1) space during the scan.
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
     * Checks every index triplet in O(n^3) time and O(1) auxiliary space.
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
     * Sorts in place and uses binary search in O(n^2 log n) time and O(1) space after sorting.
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
