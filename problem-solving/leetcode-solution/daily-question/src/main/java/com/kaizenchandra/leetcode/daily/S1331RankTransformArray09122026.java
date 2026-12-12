package com.kaizenchandra.leetcode.daily;

import java.util.Arrays;
import java.util.HashMap;
import java.util.TreeSet;

public class S1331RankTransformArray09122026 {
    record Solution1() {
        public int[] arrayRankTransform(int[] arr) {
            // Store the rank for each number in arr
            HashMap<Integer, Integer> numToRank = new HashMap<>();
            // Deduplicate and sort arr
            TreeSet<Integer> nums = new TreeSet<>();
            for (int num : arr) nums.add(num);
            int rank = 1;
            for (int num : nums) {
                numToRank.put(num, rank);
                rank++;
            }
            for (int i = 0; i < arr.length; i++) {
                arr[i] = numToRank.get(arr[i]);
            }
            return arr;
        }
    }

    record Solution2() {
        public int[] arrayRankTransform(int[] arr) {
            // Store the rank for each number in arr
            HashMap<Integer, Integer> numToRank = new HashMap<>();
            int[] sortedArr = Arrays.copyOf(arr, arr.length);
            Arrays.sort(sortedArr);
            int rank = 1;
            for (int i = 0; i < sortedArr.length; i++) {
                if (i > 0 && sortedArr[i] > sortedArr[i - 1]) {
                    rank++;
                }
                numToRank.put(sortedArr[i], rank);
            }
            for (int i = 0; i < arr.length; i++) {
                arr[i] = numToRank.get(arr[i]);
            }
            return arr;
        }
    }

    record Solution3() {

    }
}
