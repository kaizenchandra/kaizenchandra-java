package com.leetcode.solution.jumpgame;

/**
 * Contains forward and backward greedy approaches to last-index reachability.
 *
 * <h2>LeetCode 55 - Jump Game</h2>
 * <p><b>Difficulty:</b> Medium</p>
 * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game/">Jump Game</a></p>
 *
 * <h3>Problem Statement</h3>
 * <p>Start at index {@code 0} of the integer array {@code nums}. From
 * index {@code i}, any later in-bounds index at distance at most
 * {@code nums[i]} is a legal landing spot. Return {@code true} if a sequence
 * of jumps reaches the final index, or {@code false} otherwise.</p>
 *
 * <h3>Example 1</h3>
 * <pre>
 * Input: nums = [2,3,1,1,4]
 * Output: true
 * </pre>
 * <p><b>Official example.</b> Jump one position to index {@code 1},
 * then three positions to index {@code 4}.</p>
 *
 * <h3>Example 2</h3>
 * <pre>
 * Input: nums = [3,2,1,0,4]
 * Output: false
 * </pre>
 * <p><b>Official example.</b> Every index reachable from the start has
 * a maximum endpoint of index {@code 3}.</p>
 *
 * <h3>Constraints</h3>
 * <ul>
 *   <li>{@code 1 <= nums.length <= 10000}</li>
 *   <li>{@code 0 <= nums[i] <= 100000}</li>
 * </ul>
 *
 * <p>{@link Solution} tracks the right edge of the reachable prefix.
 * {@link Solution2} scans backward for positions that can reach the goal.</p>
 */
public class Solution0055_JumpGame {
    /**
     * Checks last-index reachability by growing a prefix from left to right.
     *
     * <h2>LeetCode 55 - Jump Game</h2>
     * <p><b>Difficulty:</b> Medium</p>
     * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game/">Jump Game</a></p>
     *
     * <h3>Problem Statement</h3>
     * <p>Start at index {@code 0} of the integer array {@code nums}. From
     * index {@code i}, any later in-bounds index at distance at most
     * {@code nums[i]} is a legal landing spot. Return {@code true} if a sequence
     * of jumps reaches the final index, or {@code false} otherwise.</p>
     *
     * <h3>Example 1</h3>
     * <pre>
     * Input: nums = [2,3,1,1,4]
     * Output: true
     * </pre>
     * <p><b>Official example.</b> Jump one position to index {@code 1},
     * then three positions to index {@code 4}.</p>
     *
     * <h3>Example 2</h3>
     * <pre>
     * Input: nums = [3,2,1,0,4]
     * Output: false
     * </pre>
     * <p><b>Official example.</b> Every index reachable from the start has
     * a maximum endpoint of index {@code 3}.</p>
     *
     * <h3>Constraints</h3>
     * <ul>
     *   <li>{@code 1 <= nums.length <= 10000}</li>
     *   <li>{@code 0 <= nums[i] <= 100000}</li>
     * </ul>
     *
     * <h2>Approach: Forward Greedy Reach</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>I only need the farthest index reachable from the prefix I have scanned.
     * If I can reach the current index, I can also land at each intervening
     * position covered by its jump. I fold its endpoint into the running
     * maximum. If the next index is beyond that maximum, every processed
     * index falls short, so I return false. If the loop reaches the end, the
     * goal passed the same reachability check. The scan takes linear time in
     * the worst case and constant extra space.</p>
     *
     * <h3>Intuition</h3>
     * <p>Legal jump lengths cover a continuous range of integer positions.
     * Extending a reachable prefix adds another interval with no gap, so a
     * single endpoint summarizes every covered index.</p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code f} to zero, the starting index.</li>
     *   <li>Visit indices in ascending order. Return {@code false} if {@code i > f}.</li>
     *   <li>Otherwise retain the greater of {@code f} and {@code i + nums[i]}.</li>
     *   <li>Return {@code true} after the final index passes the reachability check.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code f} records the greatest numeric endpoint so far. It may exceed
     *       the last index, in which case all remaining in-bounds indices are covered.</li>
     *   <li>{@code i > f} is checked before reading {@code nums[i]} for a jump.
     *       An unreachable position therefore cannot extend the reachable range.</li>
     *   <li>{@code Math.max(f, i + nums[i])} preserves a stronger earlier jump
     *       when the current jump ends sooner.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [3,2,1,0,4]
     * Initial f = 0
     * i=0: Reachable. Endpoint 3 sets f=3.
     * i=1: Reachable. Endpoint 3 leaves f=3.
     * i=2: Reachable. Endpoint 3 leaves f=3.
     * i=3: Reachable. Endpoint 3 leaves f=3.
     * i=4: Beyond f. Return before computing an endpoint.
     * Output: false
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>Before each iteration, the in-bounds portion of {@code [0, f]} is
     * reachable using the processed indices as jump starts. A reachable
     * {@code i} can extend this prefix without a gap. If {@code i > f}, any
     * route to the goal would require a first jump from the prefix to an index
     * at least {@code i}, whose endpoint is beyond every known jump.</p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time:</b> Θ(k) for {@code k} loop iterations, including any iteration
     *       that returns early, with {@code n = nums.length} and
     *       {@code 1 <= k <= n}. The best case is Θ(1) and the worst case is Θ(n).</li>
     *   <li><b>Auxiliary space:</b> O(1) for the endpoint and scan index.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A single element is already the goal, even when it is zero.</li>
     *   <li>An initial zero blocks index {@code 1} when the array has more than one element.</li>
     *   <li>A zero inside the reachable prefix can be crossed when an earlier
     *       endpoint extends beyond it.</li>
     *   <li>Outside the contract, an empty array returns {@code true} and a
     *       {@code null} array throws {@link NullPointerException}.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <p>One integer replaces a reachability array. The implementation can stop
     * at the first gap and leaves {@code nums} intact.</p>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <p>A known reachable goal still leaves the rest of the scan to run. The
     * backward greedy solution also uses constant space and completes its
     * entire scan. Both return a boolean without reconstructing a route.</p>
     */
    record Solution(){
        public boolean canJump(int [] nums){
            int f = 0;
            for (int i = 0; i < nums.length; i++) {
                if(i > f) return false;
                f = Math.max(f, i+nums[i]);
            }
            return true;
        }
    }

    /**
     * Checks last-index reachability by moving a known good destination backward.
     *
     * <h2>LeetCode 55 - Jump Game</h2>
     * <p><b>Difficulty:</b> Medium</p>
     * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game/">Jump Game</a></p>
     *
     * <h3>Problem Statement</h3>
     * <p>Start at index {@code 0} of the integer array {@code nums}. From
     * index {@code i}, any later in-bounds index at distance at most
     * {@code nums[i]} is a legal landing spot. Return {@code true} if a sequence
     * of jumps reaches the final index, or {@code false} otherwise.</p>
     *
     * <h3>Example 1</h3>
     * <pre>
     * Input: nums = [2,3,1,1,4]
     * Output: true
     * </pre>
     * <p><b>Official example.</b> Jump one position to index {@code 1},
     * then three positions to index {@code 4}.</p>
     *
     * <h3>Example 2</h3>
     * <pre>
     * Input: nums = [3,2,1,0,4]
     * Output: false
     * </pre>
     * <p><b>Official example.</b> Every index reachable from the start has
     * a maximum endpoint of index {@code 3}.</p>
     *
     * <h3>Constraints</h3>
     * <ul>
     *   <li>{@code 1 <= nums.length <= 10000}</li>
     *   <li>{@code 0 <= nums[i] <= 100000}</li>
     * </ul>
     *
     * <h2>Approach: Backward Greedy Goal Selection</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>I work from the destination and keep the leftmost processed index that
     * can reach it. Initially that index is the destination itself. If the
     * current position can jump as far as this known good index, it can choose
     * the exact distance and follow the remaining route, so it becomes the new
     * goal. If it falls short, every other known good index is even farther
     * away. After the backward scan, I test whether the goal has moved to
     * index zero. The scan takes linear time and constant extra space.</p>
     *
     * <h3>Intuition</h3>
     * <p>For a candidate to the left of all processed positions, the nearest
     * successful destination is the easiest to hit. A jump that can reach a
     * farther successful destination can also reach the nearest one.</p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Set {@code lastPost} to the last index.</li>
     *   <li>Visit each index from the last one down to zero.</li>
     *   <li>If {@code i + nums[i] >= lastPost}, update {@code lastPost} to {@code i}.</li>
     *   <li>Return whether {@code lastPost == 0}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code lastPost} is the smallest processed index known to reach the goal.</li>
     *   <li>{@code i + nums[i] >= lastPost} checks whether the exact distance is
     *       available, including equality when the longest jump lands on the target.</li>
     *   <li>The first iteration processes the goal itself and leaves
     *       {@code lastPost} unchanged under the nonnegative-value constraint.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [2,3,1,1,4]
     * Initial lastPost = 4
     * i=4: Endpoint 8 covers 4. lastPost stays 4.
     * i=3: Endpoint 4 covers 4. lastPost becomes 3.
     * i=2: Endpoint 3 covers 3. lastPost becomes 2.
     * i=1: Endpoint 4 covers 2. lastPost becomes 1.
     * i=0: Endpoint 2 covers 1. lastPost becomes 0.
     * Output: true
     *
     * For [3,2,1,0,4], the goal stays at 4 after i=4.
     * Each earlier endpoint is 3, so the goal stays at 4 and the result is false.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>At each iteration, a valid route from {@code i} must first land at a
     * successful position to its right, with the goal itself serving as the
     * base case. If any such position is within reach, the leftmost
     * {@code lastPost} is also within reach. The condition therefore identifies
     * all newly successful positions and preserves the leftmost one.</p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time:</b> Θ(n), where {@code n = nums.length}. The loop visits
     *       every index regardless of the outcome.</li>
     *   <li><b>Auxiliary space:</b> O(1) for the scan index and movable goal.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A one-element array starts with the goal at index zero.</li>
     *   <li>A zero before the current goal cannot move the goal backward.</li>
     *   <li>A maximum jump extending past the goal can land exactly on it.</li>
     *   <li>Outside the contract, an empty array returns {@code false} and a
     *       {@code null} array throws {@link NullPointerException}.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <p>The scan uses a single goal variable and leaves the input unchanged.</p>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <p>It always scans the whole array. The forward version can return sooner
     * when the start cannot cross an early gap.</p>
     */
    record Solution2(){
        public boolean canJump(int [] nums){
            int lastPost = nums.length - 1;
            for (int i = nums.length - 1; i >= 0 ; i--) {
                if(i+nums[i] >= lastPost) lastPost = i;
            }
            return lastPost == 0;
        }
    }
}
