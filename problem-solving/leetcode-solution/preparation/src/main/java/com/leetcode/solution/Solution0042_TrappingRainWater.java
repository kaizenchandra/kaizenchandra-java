package com.leetcode.solution;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * LeetCode 42. Given an array of nonnegative bar heights, each with width one, return the
 * total amount of rainwater that the bars can trap.
 */
public class Solution0042_TrappingRainWater {

    /**
     * Accumulates water from both ends using running boundary heights.
     *
     * <h2>Approach</h2>
     * <p>Two pointers with running maximums.</p>
     * <h3>Interview Explanation</h3>
     * <p>Water above a bar is limited by its shorter boundary. When I process the left
     * bar because its height is at most the right bar's height, a bar on the right has
     * matched or exceeded every left maximum seen so far. The left maximum therefore
     * determines the water above the current bar. The same invariant holds from the right.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Place pointers at opposite ends and initialize both maximums to zero.</li>
     *   <li>Process the side with the smaller current height, choosing the left on a tie.</li>
     *   <li>Update that side's maximum, add its difference from the bar's height, and move
     *       the pointer inward. Stop once the pointers cross.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * height = [4,1,3,0,2]
     * Process from the right: 2 adds 0, 0 adds 2, 3 adds 0, 1 adds 2.
     * The remaining bar of height 4 adds 0. Return 4.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) time and O(1) auxiliary space for n bars.</p>
     */
    public record Solution() {
        public int trap(int[] height) {
            int left = 0;
            int right = height.length - 1;
            int leftMax = 0;
            int rightMax = 0;
            int trappedWater = 0;

            while (left <= right) {
                if (height[left] <= height[right]) {
                    leftMax = Math.max(leftMax, height[left]);
                    trappedWater += leftMax - height[left];
                    left++;
                } else {
                    rightMax = Math.max(rightMax, height[right]);
                    trappedWater += rightMax - height[right];
                    right--;
                }
            }

            return trappedWater;
        }
    }

    /**
     * Scans both sides of each bar to find its water level independently.
     *
     * <h2>Approach</h2>
     * <p>Brute-force boundary scanning.</p>
     * <h3>Interview Explanation</h3>
     * <p>I find the tallest bar in each direction for a given position. The shorter maximum
     * determines the surface level, and subtracting the bar's height gives the water there.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>For every interior bar, scan to the left and right for the two maximum heights,
     *       including the current bar in each maximum.</li>
     *   <li>Add the smaller maximum minus the current height to the total.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * height = [4,2,0,3,2,5]
     * Each interior bar sees maximums 4 and 5.
     * Its water contributions are 2,4,1,2. Return 9.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n²) time and O(1) auxiliary space.</p>
     */
    public record BruteForceSolution() {
        public int trap(int[] height) {
            int trappedWater = 0;
            for (int index = 1; index < height.length - 1; index++) {
                int leftMax = height[index];
                int rightMax = height[index];
                for (int left = 0; left < index; left++) {
                    leftMax = Math.max(leftMax, height[left]);
                }
                for (int right = index + 1; right < height.length; right++) {
                    rightMax = Math.max(rightMax, height[right]);
                }
                trappedWater += Math.min(leftMax, rightMax) - height[index];
            }
            return trappedWater;
        }
    }

    /**
     * Computes each bar's water level from precomputed boundaries.
     *
     * <h2>Approach</h2>
     * <p>Prefix and suffix maximum arrays.</p>
     * <h3>Interview Explanation</h3>
     * <p>The boundary scans repeat work across neighboring bars. I store the tallest bar
     * seen from each end at every index, then use those values to evaluate each position
     * in constant time.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Fill a prefix maximum array in a left-to-right pass.</li>
     *   <li>Fill a suffix maximum array in a right-to-left pass.</li>
     *   <li>Sum the smaller boundary minus the bar height at each index.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * height = [4,2,0,3,2,5]
     * Prefix maximums: [4,4,4,4,4,5]. Suffix maximums: [5,5,5,5,5,5].
     * Contributions: [0,2,4,1,2,0]. Return 9.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) time and O(n) auxiliary space.</p>
     */
    public record PrefixSuffixSolution() {
        public int trap(int[] height) {
            if (height.length < 3) {
                return 0;
            }

            int[] leftMax = new int[height.length];
            int[] rightMax = new int[height.length];
            leftMax[0] = height[0];
            for (int index = 1; index < height.length; index++) {
                leftMax[index] = Math.max(leftMax[index - 1], height[index]);
            }

            int last = height.length - 1;
            rightMax[last] = height[last];
            for (int index = last - 1; index >= 0; index--) {
                rightMax[index] = Math.max(rightMax[index + 1], height[index]);
            }

            int trappedWater = 0;
            for (int index = 0; index < height.length; index++) {
                trappedWater += Math.min(leftMax[index], rightMax[index]) - height[index];
            }
            return trappedWater;
        }
    }

    /**
     * Accumulates horizontal layers of water as right boundaries appear.
     *
     * <h2>Approach</h2>
     * <p>Monotonic stack of bar indices in nonincreasing height order.</p>
     * <h3>Interview Explanation</h3>
     * <p>When a taller right bar appears, the stack's top can be a valley floor. After popping
     * it, the new top is the left boundary. I add the layer above the popped floor up to the
     * shorter boundary across the width between the two boundaries.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Traverse the bars from left to right, storing their indices on a stack.</li>
     *   <li>While the current bar is taller than the top, pop the floor. If a left boundary
     *       remains, multiply the bounded layer height by the distance between the boundaries
     *       minus one and add it to the total.</li>
     *   <li>Push the current bar after all possible layers have been counted.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * height = [4,2,0,3,2,5]
     * At index 3, popping floor indices 2 and 1 adds 2 and 2 units.
     * At index 5, popping floor indices 4 and 3 adds 1 and 4 units.
     * The leftmost bar has no left boundary. Return 9.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) time because each index is pushed and popped at most once. Auxiliary space is O(n).</p>
     */
    public record MonotonicStackSolution() {
        public int trap(int[] height) {
            Deque<Integer> bars = new ArrayDeque<>();
            int trappedWater = 0;

            for (int right = 0; right < height.length; right++) {
                while (!bars.isEmpty() && height[right] > height[bars.peek()]) {
                    int bottom = bars.pop();
                    if (bars.isEmpty()) {
                        break;
                    }

                    int left = bars.peek();
                    int width = right - left - 1;
                    int boundedHeight = Math.min(height[left], height[right]) - height[bottom];
                    trappedWater += width * boundedHeight;
                }
                bars.push(right);
            }

            return trappedWater;
        }
    }
}
