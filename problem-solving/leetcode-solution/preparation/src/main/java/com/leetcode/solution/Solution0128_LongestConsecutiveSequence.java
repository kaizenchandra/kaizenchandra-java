package com.leetcode.solution;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * LeetCode 128. Given an unsorted integer array, return the length of the longest run
 * of consecutive values. Values in a run can come from any positions, and duplicates
 * count once. The problem asks for an O(n) algorithm.
 */
public class Solution0128_LongestConsecutiveSequence {

    /**
     * Sorts the input in place and counts consecutive runs.
     *
     * <h2>Approach</h2>
     * <p>Sort and scan.</p>
     * <h3>Interview Explanation</h3>
     * <p>Sorting makes neighbors in a consecutive run adjacent after duplicates are skipped.
     * I extend the current run when the next distinct value is exactly one larger and start
     * a new run at any larger gap.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return zero for an empty array. Otherwise, sort the array in place.</li>
     *   <li>Scan adjacent elements. Skip duplicates, extend the run across a difference
     *       of one, and restart at length one for any other difference.</li>
     *   <li>Track and return the greatest run length.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * nums = [100,4,200,1,3,2,2]
     * Sorting gives [1,2,2,3,4,100,200].
     * Skip the second 2. The run from 1 through 4 has length 4.
     * Gaps at 100 and 200 start new runs. Return 4.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n log n) time. The scan uses O(1) auxiliary space, and the library sort
     * can use O(n) auxiliary space.</p>
     */
    public record Solution() {
        public int longestConsecutive(int[] nums) {
            if (nums.length == 0) {
                return 0;
            }

            Arrays.sort(nums);
            int longest = 1;
            int streak = 1;
            for (int index = 1; index < nums.length; index++) {
                int previous = nums[index - 1];
                int current = nums[index];
                if (current == previous) {
                    continue;
                }

                streak = (long) current - previous == 1 ? streak + 1 : 1;
                longest = Math.max(longest, streak);
            }
            return longest;
        }
    }

    /**
     * Counts each consecutive run from its smallest value.
     *
     * <h2>Approach</h2>
     * <p>Hash set with run-start detection.</p>
     * <h3>Interview Explanation</h3>
     * <p>A value starts a run when its immediate predecessor is absent. I scan forward
     * only from such a value, so every distinct value belongs to exactly one forward scan.
     * Iterating over the set also prevents duplicates from triggering the same scan twice.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Put every input value in a hash set.</li>
     *   <li>For each value without a predecessor, count successive present values.
     *       Treat the integer endpoints as having no predecessor or successor beyond the range.</li>
     *   <li>Return the maximum length, or zero if the set is empty.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * nums = [100,4,200,1,3,2,2]
     * The distinct run starts are 1, 100, and 200.
     * The scan from 1 reaches 2, 3, and 4. The other runs have length 1.
     * Return 4.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) expected time and O(u) auxiliary space for u distinct values.</p>
     */
    public record HashSetSolution() {
        public int longestConsecutive(int[] nums) {
            Set<Integer> values = new HashSet<>();
            for (int value : nums) {
                values.add(value);
            }

            int longest = 0;
            for (int start : values) {
                if (start != Integer.MIN_VALUE && values.contains(start - 1)) {
                    continue;
                }

                int end = start;
                int length = 1;
                while (end != Integer.MAX_VALUE && values.contains(end + 1)) {
                    end++;
                    length++;
                }
                longest = Math.max(longest, length);
            }
            return longest;
        }
    }

    /**
     * Tracks runs as new values extend or join previously seen runs.
     *
     * <h2>Approach</h2>
     * <p>Hash map of run lengths at interval endpoints.</p>
     * <h3>Interview Explanation</h3>
     * <p>When a new value arrives, any existing neighbor must be at the boundary of its
     * run because the new value was absent. I use the two neighbor lengths to compute the
     * combined run and update its new endpoints. Interior entries remain sufficient for
     * detecting duplicates.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Skip each value already in the map.</li>
     *   <li>Read the run lengths ending immediately before and starting immediately after
     *       the new value, using zero for a missing neighbor. Guard against integer wraparound.</li>
     *   <li>Store the combined length at the new value and both new endpoints, then update
     *       the longest length seen.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * nums = [1,3,2,2]
     * Insert 1 and 3 as separate runs of length 1.
     * Insert 2, joining those runs into [1,2,3] of length 3.
     * Skip the second 2. Return 3.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) expected time and O(u) auxiliary space for u distinct values.</p>
     */
    public record BoundaryMapSolution() {
        public int longestConsecutive(int[] nums) {
            Map<Integer, Integer> lengths = new HashMap<>();
            int longest = 0;
            for (int value : nums) {
                if (lengths.containsKey(value)) {
                    continue;
                }

                int leftLength = value == Integer.MIN_VALUE ? 0 : lengths.getOrDefault(value - 1, 0);
                int rightLength = value == Integer.MAX_VALUE ? 0 : lengths.getOrDefault(value + 1, 0);
                int length = leftLength + 1 + rightLength;
                lengths.put(value, length);
                lengths.put(value - leftLength, length);
                lengths.put(value + rightLength, length);
                longest = Math.max(longest, length);
            }
            return longest;
        }
    }
}
