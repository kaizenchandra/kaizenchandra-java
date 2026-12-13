package com.kaizenchandra.leetcode.solution.medium;

import java.util.Arrays;
import java.util.Comparator;

/**
 * LeetCode 11. Container With Most Water.
 * Finds the greatest area enclosed by two vertical walls and the horizontal axis.
 *
 * @see <a href="https://leetcode.com/problems/container-with-most-water/description/">LeetCode problem</a>
 */
public class Solution0011 {

    /**
     * <h2>Approach: Exhaustive Container Area Comparison</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I try every pair of walls. For each pair, its distance sets the width and the shorter wall sets the
     * water level. I multiply those quantities and keep the best area seen. This baseline has quadratic
     * time because it evaluates every distinct pair, with constant extra space and no need to reorder the
     * walls.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Every feasible container is fully determined by its two endpoint indices.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Set {@code bestArea} to zero.</li>
     *   <li>For each left index, scan every larger right index.</li>
     *   <li>Compute the area, update the maximum, and return it after the loops finish.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code right = left + 1} gives positive width and avoids reversed duplicates.</li>
     *   <li>{@code Math.min(height[left], height[right])} gives the water level.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: height = [2, 4, 3]
     * Start: bestArea = 0.
     * Pair (0,1) has area 2, then (0,2) has area 4.
     * Pair (1,2) has area 3. bestArea stays 4.
     * Output: 4.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The nested loops enumerate all legal containers once and the maximum records the greatest area
     * evaluated.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n²) for n heights, independent of the values.</li>
     *   <li><b>Auxiliary space.</b> O(1), with scalar output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Fewer than two walls returns zero. All-zero walls also return zero.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Provides an exhaustive baseline for checking a greedy implementation.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Quadratic pair enumeration scales poorly. The area calculation uses {@code int} multiplication
     *       and can overflow outside the problem bounds.</li>
     * </ul>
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
     * <h2>Approach: Greedy Removal of the Shorter Wall</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I start with the widest container and calculate its area. If I keep its shorter wall and move inward
     * on the other side, the width shrinks while the shorter wall still caps the height. That means I can
     * safely discard the shorter endpoint. I repeat on the remaining interval and record the best area.
     * One pointer moves each time, so the approach uses linear time and constant extra space.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Only a higher limiting wall can compensate for the loss of width at the next step.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code left} and {@code right} at the outer indices and {@code bestArea} to zero.</li>
     *   <li>Evaluate the current area and update the best.</li>
     *   <li>Increment {@code left} if its wall is shorter or equal, otherwise decrement {@code right} .</li>
     *   <li>Stop when the endpoints meet.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code height[left] <= height[right]} breaks ties by dropping the left wall.</li>
     *   <li>{@code right - left} decreases by one on each loop.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: height = [1, 4, 2, 3]
     * Start: left = 0, right = 3, bestArea = 0.
     * (0,3): area 3, move left.
     * (1,3): area 6, move right.
     * (1,2): area 2, move right. Pointers meet.
     * Output: 6.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * With nonnegative heights, any narrower pair using the shorter endpoint has area at most that of the
     * current pair. Removing it therefore cannot discard an unseen improvement.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n) for n walls, since each iteration shortens the width by one.</li>
     *   <li><b>Auxiliary space.</b> O(1), with scalar output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Equal heights allow either endpoint to be discarded. Fewer than two walls returns zero.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses deterministic linear work and keeps the original input order.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Evaluates an area before dropping each wall. The skip-based variant can avoid areas that are
     *       already dominated. Unrestricted dimensions can overflow the int product.</li>
     * </ul>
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
     * <h2>Approach: Greedy Two Pointers with Dominated-Wall Skips</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I start with the widest pair and compute its current limiting height. Any wall at most that tall,
     * when used in a narrower pair, cannot beat the area just evaluated. So I skip consecutive short walls
     * from either boundary in one iteration. Both pointers only move inward, which gives linear total time
     * and constant space. The skips reduce area evaluations on inputs with long runs of low walls.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Once a width is evaluated at a given limiting height, any smaller width capped by that height is
     * dominated.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start with the outermost endpoints and zero best area.</li>
     *   <li>Record the current area and use {@code limitingHeight} as a fixed threshold for this
     *       iteration.</li>
     *   <li>Advance the left cursor and then the right cursor while their walls are at most that
     *       threshold.</li>
     *   <li>Return the best area when fewer than two candidates remain.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code limitingHeight} is computed before either skip loop.</li>
     *   <li>The guards {@code left < right} ensure the skips cannot cross. At least one endpoint
     *       qualifies.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: height = [2, 1, 5, 4, 2]
     * Start: left = 0, right = 4, bestArea = 0.
     * Limit 2, width 4, area 8. Left skips indices 0 and 1, right skips index 4.
     * (2,3): limit 4, width 1, area 4. Right reaches left.
     * Output: 8.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every discarded endpoint could form only a strictly narrower pair than the evaluated one, with
     * height at most its limit. For nonnegative heights, these skipped pairs cannot improve the maximum.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n) for n walls in total, even with the nested skip loops, because each
     *       pointer advances monotonically.</li>
     *   <li><b>Auxiliary space.</b> O(1), with scalar output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A flat input allows nearly all walls to be dropped after one area evaluation. Short arrays
     *       return zero.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids recomputing many areas in plateaus or low stretches.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The skip proof depends on nonnegative heights and ordinary arithmetic. The {@code int} product
     *       can wrap outside the bounds, and the simpler two-pointer variant uses fewer conditions.</li>
     * </ul>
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
     * <h2>Approach: Height-Ordered Sweep with Extreme Indices</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I process wall indices from tallest to shortest. For each new wall, every wall already seen is at
     * least as tall, so the current height fixes the level of any container it forms with those walls. I
     * only need the farthest prior index to maximize the width. I keep the smallest and largest indices
     * seen so far, evaluate the area, then update the extremes. Sorting makes this slower and heavier than
     * two pointers, but it illustrates how ordering by a limiting value changes the search.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Fixing the shorter wall reduces partner choice to finding the widest separation among already
     * processed indices.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return zero for fewer than two walls.</li>
     *   <li>Sort the boxed {@code indices} by descending wall height.</li>
     *   <li>Initialize both extremes from the first index.</li>
     *   <li>For every later index, evaluate its farthest extreme and then include it in the tracked range.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code Math.max(index - leftmost, rightmost - index)} gives the distance to the farther prior
     *       endpoint, even when the current index is outside the range.</li>
     *   <li>Updating the extremes afterward prevents pairing a wall with itself.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: height = [2, 5, 1, 4]
     * Sorted indices: [1, 3, 0, 2]. Extremes start at (1,1).
     * Index 3: width 2, area 8. Extremes become (1,3).
     * Index 0: width 3, area 6, then extremes (0,3). Index 2: width 2, area 2.
     * Output: 8.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every pair becomes eligible when its later wall in height order is processed. The farthest
     * previously seen wall yields an area at least as large as every other eligible pair for the current
     * wall.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(n log n) worst case for n heights and O(n) sweep work.</li>
     *   <li><b>Auxiliary space.</b> O(n) for boxed indices and sorting workspace. Output is scalar.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Ties work in either order because earlier walls are at least as tall.</li>
     *   <li>An extreme may lie entirely to one side of the current index.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Leaves the input untouched and reduces all prior partners to two indices.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Sorting and boxing cost more than the linear pointer scan. The {@code int} product can
     *       overflow for unrestricted dimensions.</li>
     * </ul>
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
