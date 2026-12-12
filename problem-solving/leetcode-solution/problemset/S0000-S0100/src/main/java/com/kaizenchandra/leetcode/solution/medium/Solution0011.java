package com.kaizenchandra.leetcode.solution.medium;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Container With Most Water. Here n is the number of heights.
 */
public class Solution0011 {

    /**
     * Checks every pair in O(n^2) time and O(1) auxiliary space.
     */
    public record BruteForce() {
        public int maxArea(int[] height) {
            int bestArea = 0;
            for (int left = 0; left < height.length; left++) {
                for (int right = left + 1; right < height.length; right++) {
                    int area = Math.min(height[left], height[right]) * (right - left);
                    bestArea = Math.max(bestArea, area);
                }
            }
            return bestArea;
        }
    }

    /**
     * Moves the shorter wall inward in O(n) time and O(1) auxiliary space.
     */
    public record TwoPointers() {
        public int maxArea(int[] height) {
            int bestArea = 0;
            int left = 0;
            int right = height.length - 1;

            while (left < right) {
                int area = Math.min(height[left], height[right]) * (right - left);
                bestArea = Math.max(bestArea, area);

                if (height[left] <= height[right]) {
                    left++;
                } else {
                    right--;
                }
            }
            return bestArea;
        }
    }

    /**
     * Skips dominated walls in O(n) time and O(1) auxiliary space.
     */
    public record Solution() {
        public int maxArea(int[] height) {
            int bestArea = 0;
            int left = 0;
            int right = height.length - 1;

            while (left < right) {
                int limitingHeight = Math.min(height[left], height[right]);
                bestArea = Math.max(bestArea, limitingHeight * (right - left));

                // A narrower container with a wall this short cannot improve this area.
                while (left < right && height[left] <= limitingHeight) {
                    left++;
                }
                while (left < right && height[right] <= limitingHeight) {
                    right--;
                }
            }
            return bestArea;
        }
    }

    /**
     * Processes walls by descending height in O(n log n) time and O(n) space.
     */
    public record SortByHeight() {
        public int maxArea(int[] height) {
            if (height.length < 2) {
                return 0;
            }

            Integer[] indices = new Integer[height.length];
            for (int index = 0; index < height.length; index++) {
                indices[index] = index;
            }
            Arrays.sort(indices, Comparator.comparingInt((Integer index) -> height[index]).reversed());

            int leftmost = indices[0];
            int rightmost = indices[0];
            int bestArea = 0;
            for (int position = 1; position < indices.length; position++) {
                int index = indices[position];
                // Earlier walls are at least as tall, so only the widest pair matters.
                int width = Math.max(index - leftmost, rightmost - index);
                bestArea = Math.max(bestArea, height[index] * width);
                leftmost = Math.min(leftmost, index);
                rightmost = Math.max(rightmost, index);
            }
            return bestArea;
        }
    }
}
