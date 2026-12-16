package com.leetcode.solution;

import java.util.Arrays;

/**
 * LeetCode 283. Move every zero to the end of an integer array while preserving the
 * relative order of the nonzero elements. Modify the array in place.
 */
public class Solution0283_MoveZeroes {

    /**
     * Compacts the nonzero values before filling the remaining positions with zeroes.
     *
     * <h2>Approach</h2>
     * <p>Stable compaction followed by a zero fill.</p>
     * <h3>Interview Explanation</h3>
     * <p>I keep a write index for the next nonzero value. Since I read from left to right
     * and the write index stays at or behind the read position, the compacted prefix
     * preserves nonzero order. After the scan I fill the unused suffix with zeroes.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start the write index at zero and traverse the array from left to right.</li>
     *   <li>Copy each nonzero value to the write index and advance it.</li>
     *   <li>Fill every position from the write index to the end with zero.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * nums = [0,1,0,3,12]
     * Write 1, 3, and 12 to indices 0, 1, and 2.
     * Fill indices 3 and 4 with zero. Result [1,3,12,0,0].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) time and O(1) auxiliary space for n elements.</p>
     */
    public record Solution() {
        public void moveZeroes(int[] nums) {
            int write = 0;
            for (int value : nums) {
                if (value != 0) {
                    nums[write++] = value;
                }
            }
            Arrays.fill(nums, write, nums.length, 0);
        }

        /** Moves zeroes in place using {@link #moveZeroes(int[])}. */
        public void moveZeros(int[] nums) {
            moveZeroes(nums);
        }
    }

    /**
     * Swaps each out-of-place nonzero value with the first zero in the processed range.
     *
     * <h2>Approach</h2>
     * <p>Single-pass stable swapping.</p>
     * <h3>Interview Explanation</h3>
     * <p>At each step the processed prefix contains its nonzero values in order,
     * followed by any zeroes already seen. When I find a nonzero after a zero, I
     * move it into the first zero's position and leave a zero where it came from.
     * The array needs no final fill.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Track the number of nonzero values processed and scan from left to right.</li>
     *   <li>Skip each zero. If a nonzero's current index is beyond the count, write
     *       it at the count's index and set its old position to zero.</li>
     *   <li>Increment the count after processing each nonzero.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * nums = [0,1,0,3,12]
     * Move 1 to index 0, giving [1,0,0,3,12].
     * Move 3 to index 1, giving [1,3,0,0,12].
     * Move 12 to index 2, giving [1,3,12,0,0].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) time and O(1) auxiliary space. Writes occur only for nonzero values
     * whose positions change.</p>
     */
    public record SwapSolution() {
        public void moveZeroes(int[] nums) {
            int write = 0;
            for (int read = 0; read < nums.length; read++) {
                if (nums[read] == 0) {
                    continue;
                }
                if (read != write) {
                    nums[write] = nums[read];
                    nums[read] = 0;
                }
                write++;
            }
        }
    }
}
