package com.leetcode.solution;

/** Maximum Subarray. Requires a nonempty array and a result that fits in an int. */
public class Solution0053_MaximumSubarray {

    /** Applies Kadane's algorithm in O(n) time and O(1) space. */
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

    /** Extends a subarray from every starting index in O(n^2) time and O(1) space. */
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

    /** Subtracts the smallest earlier prefix sum in O(n) time and O(1) space. */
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

    /** Merges segment summaries in O(n) time and O(log n) stack space. */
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

        private record Segment(long total, long bestPrefix, long bestSuffix, long best) {
        }
    }
}
