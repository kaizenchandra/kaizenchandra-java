package com.leetcode.solution.sum;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 3Sum. Returns unique triplets of values from distinct indices that sum to zero.
 * Here n is the number of input values and k is the number of returned triplets.
 */
public class Solution0015_3Sum {

    private static List<List<Integer>> threeSumWithTwoPointers(int[] nums) {
        Arrays.sort(nums);
        List<List<Integer>> triplets = new ArrayList<>();
        for (int first = 0; first < nums.length - 2 && nums[first] <= 0; first++) {
            if (first > 0 && nums[first] == nums[first - 1]) {
                continue;
            }

            int left = first + 1;
            int right = nums.length - 1;
            while (left < right) {
                long sum = (long) nums[first] + nums[left] + nums[right];
                if (sum < 0) {
                    left++;
                } else if (sum > 0) {
                    right--;
                } else {
                    triplets.add(List.of(nums[first], nums[left], nums[right]));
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
        }
        return Collections.unmodifiableList(triplets);
    }

    private static List<Integer> sortedTriplet(int first, int second, int third) {
        int[] values = {first, second, third};
        Arrays.sort(values);
        return List.of(values[0], values[1], values[2]);
    }

    private static boolean fitsInInt(long value) {
        return value >= Integer.MIN_VALUE && value <= Integer.MAX_VALUE;
    }

    /**
     * Retains the original entry point for the two-pointer solution.
     */
    public record Solution1() {
        public List<List<Integer>> threeSum(int[] nums) {
            return threeSumWithTwoPointers(nums);
        }
    }

    /**
     * Checks every index triplet in O(n^3) expected time and O(k) space for deduplication.
     */
    public record BruteForce() {
        public List<List<Integer>> threeSum(int[] nums) {
            Set<List<Integer>> triplets = new LinkedHashSet<>();
            for (int first = 0; first < nums.length - 2; first++) {
                for (int second = first + 1; second < nums.length - 1; second++) {
                    long pairSum = (long) nums[first] + nums[second];
                    for (int third = second + 1; third < nums.length; third++) {
                        if (pairSum + nums[third] == 0) {
                            triplets.add(sortedTriplet(nums[first], nums[second], nums[third]));
                        }
                    }
                }
            }
            return List.copyOf(triplets);
        }
    }

    /**
     * Finds the complement of each pair in O(n^2) expected time and O(n + k) auxiliary space.
     */
    public record Hashing() {
        public List<List<Integer>> threeSum(int[] nums) {
            Set<List<Integer>> triplets = new LinkedHashSet<>();
            for (int first = 0; first < nums.length - 2; first++) {
                Set<Integer> seen = new HashSet<>();
                for (int second = first + 1; second < nums.length; second++) {
                    long complement = -(long) nums[first] - nums[second];
                    if (fitsInInt(complement) && seen.contains((int) complement)) {
                        triplets.add(sortedTriplet(nums[first], nums[second], (int) complement));
                    }
                    seen.add(nums[second]);
                }
            }
            return List.copyOf(triplets);
        }
    }

    /**
     * Sorts in place and uses binary search in O(n^2 log n) time and O(1) space after sorting.
     */
    public record BinarySearch() {
        public List<List<Integer>> threeSum(int[] nums) {
            Arrays.sort(nums);
            List<List<Integer>> triplets = new ArrayList<>();
            for (int first = 0; first < nums.length - 2 && nums[first] <= 0; first++) {
                if (first > 0 && nums[first] == nums[first - 1]) {
                    continue;
                }
                for (int second = first + 1; second < nums.length - 1; second++) {
                    if (second > first + 1 && nums[second] == nums[second - 1]) {
                        continue;
                    }
                    long complement = -(long) nums[first] - nums[second];
                    if (fitsInInt(complement)
                            && Arrays.binarySearch(nums, second + 1, nums.length, (int) complement) >= 0) {
                        triplets.add(List.of(nums[first], nums[second], (int) complement));
                    }
                }
            }
            return Collections.unmodifiableList(triplets);
        }
    }

    /**
     * Counts occurrences and searches pairs of values in O(n + u^2) expected time and O(u) auxiliary space,
     * where u is the number of distinct values.
     */
    public record FrequencyCounting() {
        public List<List<Integer>> threeSum(int[] nums) {
            Map<Integer, Integer> counts = new HashMap<>();
            for (int value : nums) {
                counts.merge(value, 1, Integer::sum);
            }

            int[] values = counts.keySet().stream().mapToInt(Integer::intValue).sorted().toArray();
            List<List<Integer>> triplets = new ArrayList<>();
            for (int firstIndex = 0; firstIndex < values.length && values[firstIndex] <= 0; firstIndex++) {
                int first = values[firstIndex];
                int secondStart = counts.get(first) > 1 ? firstIndex : firstIndex + 1;
                for (int secondIndex = secondStart; secondIndex < values.length; secondIndex++) {
                    int second = values[secondIndex];
                    long third = -(long) first - second;
                    if (third < second) {
                        break;
                    }
                    if (third > Integer.MAX_VALUE) {
                        continue;
                    }

                    int requiredCount = 1;
                    if (third == second) {
                        requiredCount = first == second ? 3 : 2;
                    }
                    if (counts.getOrDefault((int) third, 0) >= requiredCount) {
                        triplets.add(List.of(first, second, (int) third));
                    }
                }
            }
            return Collections.unmodifiableList(triplets);
        }
    }

    /**
     * Sorts the input in place and scans inward in O(n^2) time with O(1) space during the scan.
     */
    public static class Solution {
        public List<List<Integer>> threeSum(int[] nums) {
            return threeSumWithTwoPointers(nums);
        }
    }
}
