package com.kaizenchandra.leetcode.solution.medium;

import java.util.*;

/**
 * 4Sum. Finds unique quadruplets of values at distinct indices.
 * Here n is the number of input values and q is the number of returned quadruplets.
 */
public class Solution0018 {

    private static List<List<Integer>> findKSum(int[] nums, long target, int start, int k, PairFinder pairFinder) {
        if (k < 2) {
            throw new IllegalArgumentException("k must be at least 2");
        }

        // Exact bounds use k distinct indices at each end of the sorted suffix.
        if (nums.length - start < k || outsideSumBounds(nums, target, start, k)) {
            return new ArrayList<>();
        }
        if (k == 2) {
            return pairFinder.find(nums, target, start);
        }

        List<List<Integer>> matches = new ArrayList<>();
        for (int index = start; index <= nums.length - k; index++) {
            if (index > start && nums[index] == nums[index - 1]) {
                continue;
            }
            for (List<Integer> suffix : findKSum(nums, target - nums[index], index + 1, k - 1, pairFinder)) {
                List<Integer> match = new ArrayList<>(k);
                match.add(nums[index]);
                match.addAll(suffix);
                matches.add(match);
            }
        }
        return matches;
    }

    private static boolean outsideSumBounds(int[] nums, long target, int start, int k) {
        long minSum = 0;
        long maxSum = 0;
        for (int offset = 0; offset < k; offset++) {
            minSum += nums[start + offset];
            maxSum += nums[nums.length - 1 - offset];
        }
        return target < minSum || target > maxSum;
    }

    private static boolean fitsInInt(long value) {
        return value >= Integer.MIN_VALUE && value <= Integer.MAX_VALUE;
    }

    @FunctionalInterface
    private interface PairFinder {
        List<List<Integer>> find(int[] nums, long target, int start);
    }

    /**
     * Sorts in place and uses a two-pointer scan in O(n^3) time and O(q + 1) working space after sorting.
     */
    public record TwoPointer() {
        public List<List<Integer>> fourSum(int[] nums, int target) {
            Arrays.sort(nums);
            return kSum(nums, target, 0, 4);
        }

        /**
         * Finds k values in the sorted suffix starting at start. Requires k >= 2.
         */
        public List<List<Integer>> kSum(int[] nums, long target, int start, int k) {
            return findKSum(nums, target, start, k, this::twoSum);
        }

        /**
         * Finds unique pairs in the sorted suffix using O(1) auxiliary space.
         */
        public List<List<Integer>> twoSum(int[] nums, long target, int start) {
            List<List<Integer>> pairs = new ArrayList<>();
            int left = start;
            int right = nums.length - 1;
            while (left < right) {
                long sum = (long) nums[left] + nums[right];
                if (sum < target) {
                    left++;
                } else if (sum > target) {
                    right--;
                } else {
                    pairs.add(Arrays.asList(nums[left], nums[right]));
                    left++;
                    right--;
                    while (left < right && nums[left] == nums[left - 1]) {
                        left++;
                    }
                    while (left < right && nums[right] == nums[right + 1]) {
                        right--;
                    }
                }
            }
            return pairs;
        }
    }

    /**
     * Sorts in place and uses a hash set for the last two values in O(n^3) expected time
     * and O(n + q) working space after sorting.
     */
    public record HashSetSolution() {
        public List<List<Integer>> fourSum(int[] nums, int target) {
            Arrays.sort(nums);
            return kSum(nums, target, 0, 4);
        }

        /**
         * Finds k values in the sorted suffix starting at start. Requires k >= 2.
         */
        public List<List<Integer>> kSum(int[] nums, long target, int start, int k) {
            return findKSum(nums, target, start, k, this::twoSum);
        }

        /**
         * Finds unique pairs in the sorted suffix in O(n) expected time and O(n) auxiliary space.
         */
        public List<List<Integer>> twoSum(int[] nums, long target, int start) {
            List<List<Integer>> pairs = new ArrayList<>();
            Set<Integer> seen = new HashSet<>();
            for (int index = start; index < nums.length; index++) {
                int value = nums[index];
                long complement = target - value;
                if (fitsInInt(complement) && seen.contains((int) complement)) {
                    pairs.add(Arrays.asList((int) complement, value));
                    while (index + 1 < nums.length && nums[index + 1] == value) {
                        index++;
                    }
                }
                seen.add(value);
            }
            return pairs;
        }
    }

    /**
     * Checks all index quadruplets in O(n^4) expected time and O(q) space for deduplication.
     */
    public record BruteForce() {
        public List<List<Integer>> fourSum(int[] nums, int target) {
            Set<List<Integer>> quadruplets = new LinkedHashSet<>();
            for (int first = 0; first < nums.length - 3; first++) {
                for (int second = first + 1; second < nums.length - 2; second++) {
                    for (int third = second + 1; third < nums.length - 1; third++) {
                        long prefixSum = (long) nums[first] + nums[second] + nums[third];
                        for (int fourth = third + 1; fourth < nums.length; fourth++) {
                            if (prefixSum + nums[fourth] == target) {
                                int[] values = {nums[first], nums[second], nums[third], nums[fourth]};
                                Arrays.sort(values);
                                quadruplets.add(List.of(values[0], values[1], values[2], values[3]));
                            }
                        }
                    }
                }
            }
            return new ArrayList<>(quadruplets);
        }
    }

    /**
     * Sorts in place and binary-searches for the fourth value in O(n^3 log n) time
     * and O(q + 1) working space after sorting.
     */
    public record BinarySearch() {
        private static List<List<Integer>> findPairs(int[] nums, long target, int start) {
            List<List<Integer>> pairs = new ArrayList<>();
            for (int index = start; index < nums.length - 1; index++) {
                if (index > start && nums[index] == nums[index - 1]) {
                    continue;
                }

                long complement = target - nums[index];
                if (fitsInInt(complement)
                        && Arrays.binarySearch(nums, index + 1, nums.length, (int) complement) >= 0) {
                    pairs.add(List.of(nums[index], (int) complement));
                }
            }
            return pairs;
        }

        public List<List<Integer>> fourSum(int[] nums, int target) {
            Arrays.sort(nums);
            return findKSum(nums, target, 0, 4, BinarySearch::findPairs);
        }
    }

    /**
     * Sorts in place and joins disjoint pairs in O(n^2 + q) expected time,
     * with O(n^2) auxiliary space for the pair table.
     */
    public record PairSums() {
        private static void addMatches(int third, int fourth, int target, Map<Long, Set<ValuePair>> leftPairsBySum,
                                       List<List<Integer>> quadruplets) {
            long complement = (long) target - third - fourth;
            Set<ValuePair> matches = leftPairsBySum.get(complement);
            if (matches != null) {
                for (ValuePair pair : matches) {
                    quadruplets.add(List.of(pair.first(), pair.second(), third, fourth));
                }
            }
        }

        public List<List<Integer>> fourSum(int[] nums, int target) {
            Arrays.sort(nums);
            Map<Long, Set<ValuePair>> leftPairsBySum = new HashMap<>();
            List<List<Integer>> quadruplets = new ArrayList<>();
            for (int third = 2; third < nums.length - 1; third++) {
                // Both indices of every stored pair precede third.
                int second = third - 1;
                for (int first = 0; first < second; first++) {
                    long sum = (long) nums[first] + nums[second];
                    leftPairsBySum.computeIfAbsent(sum, key -> new HashSet<>())
                            .add(new ValuePair(nums[first], nums[second]));
                }

                // Check each right pair at its latest possible third index to include every left pair.
                int next = third + 1;
                if (nums[third] != nums[next]) {
                    for (int fourth = next; fourth < nums.length; fourth++) {
                        if (fourth == next || nums[fourth] != nums[fourth - 1]) {
                            addMatches(nums[third], nums[fourth], target, leftPairsBySum, quadruplets);
                        }
                    }
                } else if (next == nums.length - 1 || nums[next] != nums[next + 1]) {
                    addMatches(nums[third], nums[next], target, leftPairsBySum, quadruplets);
                }
            }
            return quadruplets;
        }

        private record ValuePair(int first, int second) {
        }
    }
}
