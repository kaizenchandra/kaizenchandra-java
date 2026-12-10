package com.kaizenchandra.leetcode.solution.medium;

public class Solution0007 {
    record OptimizeSolution() {
        public int reverse(int x) {
            long result = 0;
            while (x != 0) {
                result = result * 10 + x % 10;
                x /= 10;
            }
            if (result > Integer.MAX_VALUE || result < Integer.MIN_VALUE) {
                return 0;
            }
            return (int) result;
        }
    }
}
