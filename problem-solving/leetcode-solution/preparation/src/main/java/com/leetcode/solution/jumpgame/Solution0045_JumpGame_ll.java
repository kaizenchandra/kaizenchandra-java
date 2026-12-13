package com.leetcode.solution.jumpgame;

/**
 * Contains two greedy frontier implementations for minimum-jump counting.
 *
 * <h2>LeetCode 45 - Jump Game II</h2>
 * <p><b>Difficulty:</b> Medium</p>
 * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game-ii/">Jump Game II</a></p>
 *
 * <h3>Problem Statement</h3>
 * <p>Start at index {@code 0} of the zero-indexed array {@code nums}. From
 * index {@code i}, a jump of length {@code d} lands at {@code i + d} if
 * {@code 0 <= d <= nums[i]} and the destination is inside the array.
 * Return the minimum number of jumps to reach the last index. A one-element
 * array requires zero jumps.</p>
 *
 * <h3>Example 1</h3>
 * <pre>
 * Input: nums = [2,3,1,1,4]
 * Output: 2
 * </pre>
 * <p><b>Official example.</b> Index {@code 4} lies beyond the first jump.
 * The route {@code 0 -> 1 -> 4} takes two jumps.</p>
 *
 * <h3>Example 2</h3>
 * <pre>
 * Input: nums = [2,3,0,1,4]
 * Output: 2
 * </pre>
 * <p><b>Official example.</b> Index {@code 0} cannot reach index {@code 4}
 * directly. The route {@code 0 -> 1 -> 4} bypasses the zero at index {@code 2}.</p>
 *
 * <h3>Constraints</h3>
 * <ul>
 *   <li>{@code 1 <= nums.length <= 10000}</li>
 *   <li>{@code 0 <= nums[i] <= 1000}</li>
 *   <li>The final index is guaranteed to be reachable.</li>
 * </ul>
 *
 * <p>{@link Solution} scans explicit layers and has a frontier-update defect.
 * {@link Solution2} accumulates the next boundary in one pass.</p>
 */
public class Solution0045_JumpGame_ll {
    /**
     * Attempts to count the minimum jumps by expanding ranges of reachable indices.
     *
     * <h2>LeetCode 45 - Jump Game II</h2>
     * <p><b>Difficulty:</b> Medium</p>
     * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game-ii/">Jump Game II</a></p>
     *
     * <h3>Problem Statement</h3>
     * <p>Start at index {@code 0} of the zero-indexed array {@code nums}. From
     * index {@code i}, a jump of length {@code d} lands at {@code i + d} if
     * {@code 0 <= d <= nums[i]} and the destination is inside the array.
     * Return the minimum number of jumps to reach the last index. A one-element
     * array requires zero jumps.</p>
     *
     * <h3>Example 1</h3>
     * <pre>
     * Input: nums = [2,3,1,1,4]
     * Output: 2
     * </pre>
     * <p><b>Official example.</b> Index {@code 4} lies beyond the first jump.
     * The route {@code 0 -> 1 -> 4} takes two jumps.</p>
     *
     * <h3>Example 2</h3>
     * <pre>
     * Input: nums = [2,3,0,1,4]
     * Output: 2
     * </pre>
     * <p><b>Official example.</b> Index {@code 0} cannot reach index {@code 4}
     * directly. The route {@code 0 -> 1 -> 4} bypasses the zero at index {@code 2}.</p>
     *
     * <h3>Constraints</h3>
     * <ul>
     *   <li>{@code 1 <= nums.length <= 10000}</li>
     *   <li>{@code 0 <= nums[i] <= 1000}</li>
     *   <li>The final index is guaranteed to be reachable.</li>
     * </ul>
     *
     * <h2>Approach: Greedy Breadth-First Layers with a Frontier Defect</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>I group positions by how many jumps it takes to reach them. Because each
     * position permits every shorter jump, I only need the bounds of the current
     * layer. I scan that layer for the widest reach and count one jump to advance.
     * This implementation compares each candidate with the old boundary, so a
     * later position can overwrite a better reach from the same layer. The range
     * representation needs constant space, but this update can overcount jumps or
     * stall even when the destination is reachable.</p>
     *
     * <h3>Intuition</h3>
     * <p>With the correct maximum over a layer, the farthest reach defines the
     * entire next reachable prefix. The first layer covering the last index
     * therefore gives the minimum jump count.</p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start with {@code near = 0}, {@code far = 0}, and {@code jump = 0}.</li>
     *   <li>While {@code far} falls short of the last index, reset {@code farthest}
     *       to zero and scan the inclusive range {@code [near, far]}.</li>
     *   <li>On every iteration assign {@code farthest = Math.max(far, i + nums[i])}.</li>
     *   <li>Set {@code near} to one beyond the old {@code far}, assign
     *       {@code farthest} to {@code far}, and increment {@code jump}.</li>
     *   <li>Return {@code jump} if the loop reaches the final index.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code near} and {@code far} delimit the indices assigned to the current
     *       layer. Initially only index {@code 0} is available.</li>
     *   <li>{@code Math.max(far, i + nums[i])} uses the fixed boundary
     *       {@code far}. After a nonempty scan, only the last candidate and that
     *       boundary determine {@code farthest}.</li>
     *   <li>{@code near = far + 1} uses the old boundary before {@code far} changes.
     *       If the range fails to advance, the next scan is empty and the zero
     *       initializer becomes the new {@code far}.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [2,3,1,1,4]
     * Initial (near, far, jump) = (0,0,0)
     * Scan [0,0]: i=0 sets farthest=2. State becomes (1,2,1).
     * Scan [1,2]: i=1 sets farthest=4, then i=2 overwrites it with 3.
     *             State becomes (3,3,2).
     * Scan [3,3]: i=3 sets farthest=4. State becomes (4,4,3).
     * Actual output: 3. Contract output: 2.
     *
     * Input: nums = [2,3,0,1,4]
     * The first layer reaches 2. The next scan sets farthest to 4, then 2.
     * State becomes (3,2,2). Empty scans change (near, far) to (3,0),
     * then (1,0). The bounds remain (1,0) as the loop keeps running.
     * Actual behavior: no return. Contract output: 2.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>The intended proof relies on taking the maximum reach of every index in
     * the current layer. When the last candidate preserves that maximum in
     * each layer, the implementation advances by correct breadth-first layers.
     * The dry runs show how the assignment breaks that invariant when an
     * earlier candidate reaches farther.</p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time:</b> For {@code n = nums.length}, terminating runs scan disjoint
     *       advancing layers with O(n) worst-case time and O(1) time for a single
     *       element or one direct jump. Some valid inputs never terminate.</li>
     *   <li><b>Auxiliary space:</b> O(1) for the bounds, counter, and loop variables.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A single element returns {@code 0} because the loop is skipped.</li>
     *   <li>A direct jump from index {@code 0} returns {@code 1} for arrays
     *       with more than one element.</li>
     *   <li>A usable earlier position followed by a weaker one can lose a frontier
     *       extension even when the last index is reachable.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <p>The layer representation uses scalar bounds and avoids allocating a
     * queue or modifying {@code nums}.</p>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <p>The result depends on the last candidate in each layer. The sibling
     * single-pass approach keeps a running maximum for the whole layer.</p>
     */
    record Solution() {
        public int jump(int[] nums) {
            int far = 0, near = 0, jump = 0;
            while (far < nums.length - 1) {
                int farthest = 0;
                for (int i = near; i <= far; i++) {
                    farthest = Math.max(far, i + nums[i]);
                }
                near = far + 1;
                far = farthest;
                jump++;
            }
            return jump;
        }
    }

    /**
     * Counts the minimum jumps with a single forward scan and two reach boundaries.
     *
     * <h2>LeetCode 45 - Jump Game II</h2>
     * <p><b>Difficulty:</b> Medium</p>
     * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game-ii/">Jump Game II</a></p>
     *
     * <h3>Problem Statement</h3>
     * <p>Start at index {@code 0} of the zero-indexed array {@code nums}. From
     * index {@code i}, a jump of length {@code d} lands at {@code i + d} if
     * {@code 0 <= d <= nums[i]} and the destination is inside the array.
     * Return the minimum number of jumps to reach the last index. A one-element
     * array requires zero jumps.</p>
     *
     * <h3>Example 1</h3>
     * <pre>
     * Input: nums = [2,3,1,1,4]
     * Output: 2
     * </pre>
     * <p><b>Official example.</b> Index {@code 4} lies beyond the first jump.
     * The route {@code 0 -> 1 -> 4} takes two jumps.</p>
     *
     * <h3>Example 2</h3>
     * <pre>
     * Input: nums = [2,3,0,1,4]
     * Output: 2
     * </pre>
     * <p><b>Official example.</b> Index {@code 0} cannot reach index {@code 4}
     * directly. The route {@code 0 -> 1 -> 4} bypasses the zero at index {@code 2}.</p>
     *
     * <h3>Constraints</h3>
     * <ul>
     *   <li>{@code 1 <= nums.length <= 10000}</li>
     *   <li>{@code 0 <= nums[i] <= 1000}</li>
     *   <li>The final index is guaranteed to be reachable.</li>
     * </ul>
     *
     * <h2>Approach: Greedy Breadth-First Layers in One Pass</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>I treat all positions reachable with the same number of jumps as a
     * layer. Each jump can land at any distance up to its limit, so I represent
     * the current layer by its right boundary. As I scan it, I record the
     * farthest position any of its indices can reach in one more jump. At the
     * boundary I commit that next reach and count one jump. The first layer
     * that covers the goal gives the minimum. This takes linear time and
     * constant extra space, and the input guarantee lets me count on progress.</p>
     *
     * <h3>Intuition</h3>
     * <p>The reachable set after at most a given number of jumps forms a prefix.
     * Only newly reached indices can extend that prefix beyond the current
     * boundary, since earlier indices already contributed their farthest reach.</p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize both reach boundaries and the jump count to zero.</li>
     *   <li>Scan indices {@code 0} through {@code n - 2}, updating the next reach
     *       with {@code i + nums[i]}.</li>
     *   <li>When the scan meets the current boundary, commit the next boundary
     *       and increment the jump count.</li>
     *   <li>Return the accumulated count after the scan.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code maxWhereICanReach} is the committed endpoint after
     *       {@code jumps} jumps.</li>
     *   <li>{@code maxWhereICanReachNext} accumulates the maximum of its previous
     *       value and {@code nums[i] + i}.</li>
     *   <li>{@code i == maxWhereICanReach} means all candidates through the
     *       current boundary have contributed, including index {@code i}.</li>
     *   <li>{@code i < n - 1} excludes the goal from the scan. Once a committed
     *       boundary covers the goal, no remaining iteration can count another jump.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [2,3,1,1,4]
     * Initial (current reach, next reach, jumps) = (0,0,0)
     * i=0: Candidate 2. At the boundary, commit 2 and count jump 1.
     * i=1: Candidate 4. Remember 4 and keep the current boundary 2.
     * i=2: Candidate 3. Remember 4. At the boundary, commit 4 and count jump 2.
     * i=3: Candidate 4. No boundary change.
     * Output: 2
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>At each commit, all possible starts reachable with the current jump
     * count have contributed. The next endpoint is the maximum of their
     * forward endpoints, and the legal shorter jumps fill the intervening
     * positions. By induction, each committed boundary is the farthest
     * possible after its jump count. The first boundary covering the last
     * index therefore yields the minimum.</p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time:</b> Θ(n), where {@code n = nums.length}. The loop processes
     *       {@code n - 1} entries even when the destination is covered early.</li>
     *   <li><b>Auxiliary space:</b> O(1) for the two boundaries and counters.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A one-element array returns {@code 0}.</li>
     *   <li>A zero inside the reachable range can be bypassed when another
     *       index in the same layer reaches farther.</li>
     *   <li>A first jump long enough to cover the goal is counted once.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <p>A running maximum preserves the strongest candidate from each layer.
     * The scan uses constant space and leaves the array intact.</p>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <p>The code relies on guaranteed reachability and has no failure sentinel
     * for an unreachable array. It returns a count and keeps no path
     * information. An explicit layer loop can stop as soon as a frontier
     * covers the goal, while this implementation finishes its scan.</p>
     */
    class Solution2 {
        public int jump(int[] nums) {
            int n = nums.length;
            int maxWhereICanReach = 0;
            int maxWhereICanReachNext = 0;
            int jumps = 0;
            for(int i=0;i<n-1;i++) {
                maxWhereICanReachNext = Math.max(maxWhereICanReachNext, nums[i]+i);
                if(i == maxWhereICanReach) {
                    maxWhereICanReach = maxWhereICanReachNext;
                    jumps++;
                }

            }
            return jumps;
        }
    }
}
