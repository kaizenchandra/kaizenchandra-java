package com.leetcode.solution;

/**
 * LeetCode 27. Remove all occurrences of a given value from an integer array in place.
 * Return the number of retained elements, {@code k}, and place them in the first
 * {@code k} positions. The retained elements may be reordered, and positions beyond
 * the prefix may contain any value.
 */
public class Solution0027_RemoveElement {

    /**
     * Compacts the retained elements in their original order.
     *
     * <h2>Approach</h2>
     * <p>Stable two-pointer compaction.</p>
     * <h3>Interview Explanation</h3>
     * <p>I scan the input once and keep a write index for the next retained value.
     * The write index never passes the read position, so writing the retained prefix
     * leaves all unread values intact.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start the write index at zero.</li>
     *   <li>Scan the array. For each value different from the removal value, write it
     *       at the write index and advance that index.</li>
     *   <li>Return the write index as the new length.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * nums = [3,2,3,4,3], val = 3
     * Write 2 to index 0, then write 4 to index 1.
     * Return 2 with the retained prefix [2,4].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) time and O(1) auxiliary space for n elements.</p>
     */
    public record Solution() {
        public int removeElement(int[] nums, int val) {
            int write = 0;
            for (int value : nums) {
                if (value != val) {
                    nums[write++] = value;
                }
            }
            return write;
        }
    }

    /**
     * Replaces removed values with elements from the end of the active range.
     *
     * <h2>Approach</h2>
     * <p>Two pointers with tail replacement.</p>
     * <h3>Interview Explanation</h3>
     * <p>Because the retained values may be reordered, I can fill a removed position
     * with the last active value. I recheck the replacement before moving forward
     * because it might also equal the removal value.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Set the active length to the array length and the scan index to zero.</li>
     *   <li>If the current value should be removed, shrink the active range and copy
     *       its former last value into the current position.</li>
     *   <li>Otherwise, advance the scan index. When it reaches the active length,
     *       return that length.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * nums = [3,2,3,4,3], val = 3
     * Replace index 0 with the trailing 3, then replace it again with 4.
     * Keep 4 and 2. Removing the 3 at index 2 ends the scan.
     * Return 2 with the retained prefix [4,2].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) time and O(1) auxiliary space. Each iteration shortens the unprocessed
     * range by one, and there is at most one array write per removed value.</p>
     */
    public record TailReplacementSolution() {
        public int removeElement(int[] nums, int val) {
            int index = 0;
            int length = nums.length;
            while (index < length) {
                if (nums[index] == val) {
                    nums[index] = nums[--length];
                } else {
                    index++;
                }
            }
            return length;
        }
    }

    /**
     * Removes each match by shifting the active suffix one position to the left.
     *
     * <h2>Approach</h2>
     * <p>Repeated suffix shifting.</p>
     * <h3>Interview Explanation</h3>
     * <p>I can remove a value by closing its gap immediately. This preserves order,
     * but a retained element can be shifted many times when several removals precede it.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Scan from the start of the active prefix.</li>
     *   <li>On a match, shift the active suffix left by one, shorten the prefix, and
     *       check the same position again. Advance the index on a retained value.</li>
     *   <li>Return the resulting active length.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * nums = [3,2,3,4,3], val = 3
     * The active prefix shrinks to [2,3,4,3], then [2,4,3], then [2,4].
     * Return 2.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n²) worst-case time because each removal can shift a linear suffix.
     * Auxiliary space is O(1).</p>
     */
    public record ShiftSolution() {
        public int removeElement(int[] nums, int val) {
            int index = 0;
            int length = nums.length;
            while (index < length) {
                if (nums[index] == val) {
                    length--;
                    System.arraycopy(nums, index + 1, nums, index, length - index);
                } else {
                    index++;
                }
            }
            return length;
        }
    }
}
