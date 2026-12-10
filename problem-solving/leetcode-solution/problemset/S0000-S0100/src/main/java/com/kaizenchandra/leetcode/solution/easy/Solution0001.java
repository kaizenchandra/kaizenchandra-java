package com.kaizenchandra.leetcode.solution.easy;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0001;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.IntStream;

public final class Solution0001 {

    private Solution0001() {
        // Prevent instantiation of container class
    }

    private static boolean isArrayNullOrLengthLessThanTwoReturnEmptyArray(int[] nums) {
        return nums == null || nums.length < 2;
    }

    public record BruteForce() implements LeetcodeProblem0001 {
        @Override
        public int[] twoSum(int[] nums, int target) {
            if (isArrayNullOrLengthLessThanTwoReturnEmptyArray(nums)) return new int[0];

            for (int i = 0; i < nums.length - 1; i++) {
                for (int j = i + 1; j < nums.length; j++) {
                    if (nums[i] + nums[j] == target) {
                        return new int[]{i, j};
                    }
                }
            }
            return new int[0];
        }
    }

    public record HashTable() implements LeetcodeProblem0001 {
        @Override
        public int[] twoSum(int[] nums, int target) {
            if (isArrayNullOrLengthLessThanTwoReturnEmptyArray(nums)) return new int[0];

            Map<Integer, Integer> indexByValue = new HashMap<>();
            for (int i = 0; i < nums.length; i++) {
                int complement = target - nums[i];
                if (indexByValue.containsKey(complement)) {
                    return new int[]{indexByValue.get(complement), i};
                }
                indexByValue.put(nums[i], i);
            }
            return new int[0];
        }
    }

    public record TwoPointer() implements LeetcodeProblem0001 {
        @Override
        public int[] twoSum(int[] nums, int target) {
            if (isArrayNullOrLengthLessThanTwoReturnEmptyArray(nums)) return new int[0];

            IndexedValue[] sortedPairs = IntStream.range(0, nums.length)
                    .mapToObj(i -> new IndexedValue(i, nums[i]))
                    .sorted(Comparator.comparingInt(IndexedValue::value))
                    .toArray(IndexedValue[]::new);

            int left = 0;
            int right = sortedPairs.length - 1;

            while (left < right) {
                int sum = sortedPairs[left].value() + sortedPairs[right].value();
                if (sum == target) {
                    return new int[]{sortedPairs[left].index(), sortedPairs[right].index()};
                } else if (sum < target) {
                    left++;
                } else {
                    right--;
                }
            }
            return new int[0];
        }

        private record IndexedValue(int index, int value) {
        }
    }

}