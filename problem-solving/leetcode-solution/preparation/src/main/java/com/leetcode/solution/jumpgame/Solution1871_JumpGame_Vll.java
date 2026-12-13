package com.leetcode.solution.jumpgame;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Contains four approaches to reachability with bounded forward jumps.
 *
 * <h2>LeetCode 1871 - Jump Game VII</h2>
 * <p><b>Difficulty:</b> Medium</p>
 * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game-vii/">Jump Game VII</a></p>
 *
 * <h3>Problem Statement</h3>
 * <p>Start at index {@code 0} of the zero-indexed binary string {@code s}.
 * A jump from {@code i} may land on an in-bounds index {@code j} containing
 * {@code '0'} if {@code minJump <= j - i <= maxJump}. Return {@code true} if
 * the final index is reachable, or {@code false} otherwise.</p>
 *
 * <h3>Example 1</h3>
 * <pre>
 * Input: s = "011010", minJump = 2, maxJump = 3
 * Output: true
 * </pre>
 * <p><b>Official example.</b> The route {@code 0 -> 3 -> 5} uses
 * legal jumps of lengths {@code 3} and {@code 2}.</p>
 *
 * <h3>Example 2</h3>
 * <pre>
 * Input: s = "01101110", minJump = 2, maxJump = 3
 * Output: false
 * </pre>
 * <p><b>Official example.</b> From index {@code 0} the only legal landing
 * is index {@code 3}. Its candidates at indices {@code 5} and {@code 6}
 * are both blocked.</p>
 *
 * <h3>Constraints</h3>
 * <ul>
 *   <li>{@code 2 <= s.length() <= 100000}</li>
 *   <li>Each character is {@code '0'} or {@code '1'}, and {@code s.charAt(0) == '0'}.</li>
 *   <li>{@code 1 <= minJump <= maxJump < s.length()}</li>
 * </ul>
 *
 * <p>The approaches scan predecessors directly ({@link DynamicProgNestedLoops}),
 * explore destinations in breadth-first order ({@link BFSRangePruning}), or
 * count reachable predecessors with {@link DynamicProgPrefixSum} and
 * {@link DynamicProgSlidingWindow}.</p>
 */
public class Solution1871_JumpGame_Vll {
    /**
     * Checks reachability by scanning the eligible predecessors of each open position.
     *
     * <h2>LeetCode 1871 - Jump Game VII</h2>
     * <p><b>Difficulty:</b> Medium</p>
     * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game-vii/">Jump Game VII</a></p>
     *
     * <h3>Problem Statement</h3>
     * <p>Start at index {@code 0} of the zero-indexed binary string {@code s}.
     * A jump from {@code i} may land on an in-bounds index {@code j} containing
     * {@code '0'} if {@code minJump <= j - i <= maxJump}. Return {@code true} if
     * the final index is reachable, or {@code false} otherwise.</p>
     *
     * <h3>Example 1</h3>
     * <pre>
     * Input: s = "011010", minJump = 2, maxJump = 3
     * Output: true
     * </pre>
     * <p><b>Official example.</b> The route {@code 0 -> 3 -> 5} uses
     * legal jumps of lengths {@code 3} and {@code 2}.</p>
     *
     * <h3>Example 2</h3>
     * <pre>
     * Input: s = "01101110", minJump = 2, maxJump = 3
     * Output: false
     * </pre>
     * <p><b>Official example.</b> From index {@code 0} the only legal landing
     * is index {@code 3}. Its candidates at indices {@code 5} and {@code 6}
     * are both blocked.</p>
     *
     * <h3>Constraints</h3>
     * <ul>
     *   <li>{@code 2 <= s.length() <= 100000}</li>
     *   <li>Each character is {@code '0'} or {@code '1'}, and {@code s.charAt(0) == '0'}.</li>
     *   <li>{@code 1 <= minJump <= maxJump < s.length()}</li>
     * </ul>
     *
     * <h2>Approach: Dynamic Programming with Direct Predecessor Scans</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>I work left to right and store whether each index is reachable in a
     * boolean array. All jumps advance, so by the time I inspect an open
     * landing spot, I know which earlier positions are reachable. I scan only
     * the predecessors whose jump distances fit the bounds, and stop at the
     * first true entry. The last boolean answers the problem. This makes the
     * recurrence easy to explain, but overlapping windows can repeat enough
     * checks to make the algorithm quadratic. The table uses linear space.</p>
     *
     * <h3>Intuition</h3>
     * <p>A zero at index {@code i} is reachable if its last jump can come from
     * some reachable index in {@code [i - maxJump, i - minJump]}. This is a
     * boolean recurrence with a known base case at zero.</p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate {@code dp} and set {@code dp[0]} to true.</li>
     *   <li>Visit the remaining indices in increasing order. Skip a blocked {@code '1'}.</li>
     *   <li>For a zero, scan from {@code Math.max(0, i - maxJump)} through
     *       {@code i - minJump}, inclusive.</li>
     *   <li>Set {@code dp[i]} to true and break at the first reachable predecessor.</li>
     *   <li>Return {@code dp[n - 1]}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code n} gives both the table length and the end of the scan.</li>
     *   <li>Unassigned {@code dp[i]} entries remain false, including blocked
     *       positions and positions with no candidate in range.</li>
     *   <li>{@code Math.max(0, i - maxJump)} keeps {@code j} in the array.
     *       When the upper bound is negative, the inner loop has zero iterations.</li>
     *   <li>{@code break} stops searching once {@code dp[j]} certifies reachability.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "011010", minJump = 2, maxJump = 3
     * Initial dp = [T,F,F,F,F,F]
     * i=1 and i=2: Blocked. Skip both.
     * i=3: Check [0,1]. dp[0] is true. Set dp[3]=T and stop the inner loop.
     * i=4: Blocked. Skip.
     * i=5: Check [2,3]. dp[2] is false, then dp[3] is true. Set dp[5]=T.
     * Final dp = [T,F,F,T,F,T]
     * Output: true
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>Index zero is reachable without a jump. For each subsequent index a
     * legal route must finish at a zero and arrive from a previously processed
     * reachable predecessor in the scanned range. Conversely, any such
     * predecessor supplies a legal final jump. Induction over the string
     * therefore makes every stored boolean exact.</p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time:</b> With {@code n = s.length()} and
     *       {@code w = maxJump - minJump + 1}, time is Θ(n + C), where
     *       {@code C} is the actual number of predecessor checks and
     *       {@code C <= (n - 1) * w}. It is Θ(n) when scans are skipped or
     *       short, and can be Θ(n²) for wide windows and many unreachable zeros.</li>
     *   <li><b>Auxiliary space:</b> Θ(n) for the boolean table.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Indices less than {@code minJump} have no earlier legal predecessor.</li>
     *   <li>When the jump bounds are equal, each landing spot checks at most one index.</li>
     *   <li>A final {@code '1'} stays false, but the method still processes earlier positions.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <p>The loop mirrors the recurrence and stops each successful search
     * as soon as it finds a valid predecessor.</p>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <p>Wide windows can cause repeated checks and exceed practical time limits.
     * The sliding-window and prefix-sum versions answer the same range query
     * in constant time per position.</p>
     */
    record DynamicProgNestedLoops() {

        public boolean canReach(String s, int minJump, int maxJump) {
            int n = s.length();

            boolean[] dp = new boolean[n];
            dp[0] = true;

            for (int i = 1; i < n; i++) {

                if (s.charAt(i) == '1') {
                    continue;
                }

                for (int j = Math.max(0, i - maxJump);
                     j <= i - minJump; j++) {

                    if (dp[j]) {
                        dp[i] = true;
                        break;
                    }
                }
            }

            return dp[n - 1];
        }
    }

    /**
     * Checks reachability with a breadth-first queue and a cursor that skips scanned destinations.
     *
     * <h2>LeetCode 1871 - Jump Game VII</h2>
     * <p><b>Difficulty:</b> Medium</p>
     * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game-vii/">Jump Game VII</a></p>
     *
     * <h3>Problem Statement</h3>
     * <p>Start at index {@code 0} of the zero-indexed binary string {@code s}.
     * A jump from {@code i} may land on an in-bounds index {@code j} containing
     * {@code '0'} if {@code minJump <= j - i <= maxJump}. Return {@code true} if
     * the final index is reachable, or {@code false} otherwise.</p>
     *
     * <h3>Example 1</h3>
     * <pre>
     * Input: s = "011010", minJump = 2, maxJump = 3
     * Output: true
     * </pre>
     * <p><b>Official example.</b> The route {@code 0 -> 3 -> 5} uses
     * legal jumps of lengths {@code 3} and {@code 2}.</p>
     *
     * <h3>Example 2</h3>
     * <pre>
     * Input: s = "01101110", minJump = 2, maxJump = 3
     * Output: false
     * </pre>
     * <p><b>Official example.</b> From index {@code 0} the only legal landing
     * is index {@code 3}. Its candidates at indices {@code 5} and {@code 6}
     * are both blocked.</p>
     *
     * <h3>Constraints</h3>
     * <ul>
     *   <li>{@code 2 <= s.length() <= 100000}</li>
     *   <li>Each character is {@code '0'} or {@code '1'}, and {@code s.charAt(0) == '0'}.</li>
     *   <li>{@code 1 <= minJump <= maxJump < s.length()}</li>
     * </ul>
     *
     * <h2>Approach: Breadth-First Search with Range Pruning</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>I enqueue reachable zero positions. A dequeue gives me an entire
     * interval of possible next landings, and those intervals can overlap.
     * I scan only the part beyond the largest right boundary already processed.
     * The queue receives positions in increasing order, so later jump intervals
     * start no earlier. Any newly skipped indices were either scanned from a
     * reachable position or lie before the next interval's lower bound. This
     * lets me test each candidate at most once and return as soon as I
     * discover the goal. The queue can still grow with the jump bound.</p>
     *
     * <h3>Intuition</h3>
     * <p>Landing eligibility depends only on the destination character once
     * a reachable position offers a jump to it. A blocked landing stays
     * blocked, and an open landing needs to be enqueued only once.</p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return {@code false} immediately if the final character is {@code '1'}.</li>
     *   <li>Enqueue zero and set {@code scannedThrough = 0}.</li>
     *   <li>Poll {@code i} and scan from
     *       {@code Math.max(i + minJump, scannedThrough + 1)} to
     *       {@code Math.min(i + maxJump, n - 1)}, inclusive.</li>
     *   <li>For every open position, return {@code true} if it is the goal.
     *       Otherwise enqueue it.</li>
     *   <li>Update {@code scannedThrough} with the scan's right bound.
     *       Return {@code false} if the queue empties.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code queue} is a FIFO of reachable indices. Positions are appended
     *       in increasing order across scans and polled in the same order.</li>
     *   <li>{@code start} respects both the minimum jump and the cursor.
     *       {@code end} caps the maximum jump at the final index.</li>
     *   <li>{@code start > end} makes the loop empty. The
     *       {@code Math.max(scannedThrough, end)} update preserves the cursor.</li>
     *   <li>{@code j == n - 1} is checked only after the zero test and returns
     *       before enqueuing the goal or updating the cursor.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Independently derived input: s = "0000000", minJump = 2, maxJump = 3
     * Initial queue = [0], scannedThrough = 0
     * Poll 0: Scan [2,3], enqueue 2 then 3. Queue = [2,3], cursor = 3.
     * Poll 2: Scan [4,5], enqueue 4 then 5. Queue = [3,4,5], cursor = 5.
     * Poll 3: Its legal range is [5,6]. Start at 6 because 5 was scanned.
     *         Index 6 is open and is the goal. Return before enqueuing it.
     * Output: true
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>Every enqueue is justified by a legal jump from a reachable index.
     * Since enumerated candidates increase, newly reachable indices are
     * enqueued in order and raw interval starts are nondecreasing. Any gap
     * skipped to the left of a scanned interval also lies before all later
     * interval starts. Inside a later legal range, every position through the
     * cursor has therefore already had its eligibility checked. Even with
     * pruning, each reachable zero is discovered.</p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time:</b> O(n) worst case for {@code n = s.length()}, because all
     *       nonempty scans inspect disjoint candidates and each index is enqueued
     *       once at most. Deque insertions are amortized constant time. A blocked
     *       goal takes Θ(1).</li>
     *   <li><b>Auxiliary space:</b> O(maxJump) for the queue. After processing
     *       {@code i}, pending indices are greater than {@code i} and at most
     *       {@code i + maxJump}. This bound is also O(n).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A blocked final character is rejected before queue allocation.</li>
     *   <li>A nonempty raw interval may be fully covered by an earlier scan.</li>
     *   <li>A reachable zero near the end can have an empty legal range after clipping.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <p>The cursor replaces a visited array and the method can stop upon goal
     * discovery. It explores only ranges offered by reachable positions.</p>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <p>Pruning relies on ordered discovery and fixed jump bounds. The queue
     * stores boxed indices, while the sliding-window and prefix-sum versions
     * use primitive arrays and predictable left-to-right passes.</p>
     */
    class BFSRangePruning {

        public boolean canReach(String s, int minJump, int maxJump) {
            int n = s.length();

            if (s.charAt(n - 1) == '1') {
                return false;
            }

            Queue<Integer> queue = new ArrayDeque<>();
            queue.offer(0);

            int scannedThrough = 0;

            while (!queue.isEmpty()) {

                int i = queue.poll();

                int start = Math.max(
                        i + minJump, scannedThrough + 1
                );

                int end = Math.min(i + maxJump, n - 1);

                for (int j = start; j <= end; j++) {

                    if (s.charAt(j) == '0') {

                        if (j == n - 1) {
                            return true;
                        }

                        queue.offer(j);
                    }
                }

                scannedThrough = Math.max(scannedThrough, end);
            }

            return false;
        }
    }

    /**
     * Checks reachability using prefix counts of reachable indices.
     *
     * <h2>LeetCode 1871 - Jump Game VII</h2>
     * <p><b>Difficulty:</b> Medium</p>
     * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game-vii/">Jump Game VII</a></p>
     *
     * <h3>Problem Statement</h3>
     * <p>Start at index {@code 0} of the zero-indexed binary string {@code s}.
     * A jump from {@code i} may land on an in-bounds index {@code j} containing
     * {@code '0'} if {@code minJump <= j - i <= maxJump}. Return {@code true} if
     * the final index is reachable, or {@code false} otherwise.</p>
     *
     * <h3>Example 1</h3>
     * <pre>
     * Input: s = "011010", minJump = 2, maxJump = 3
     * Output: true
     * </pre>
     * <p><b>Official example.</b> The route {@code 0 -> 3 -> 5} uses
     * legal jumps of lengths {@code 3} and {@code 2}.</p>
     *
     * <h3>Example 2</h3>
     * <pre>
     * Input: s = "01101110", minJump = 2, maxJump = 3
     * Output: false
     * </pre>
     * <p><b>Official example.</b> From index {@code 0} the only legal landing
     * is index {@code 3}. Its candidates at indices {@code 5} and {@code 6}
     * are both blocked.</p>
     *
     * <h3>Constraints</h3>
     * <ul>
     *   <li>{@code 2 <= s.length() <= 100000}</li>
     *   <li>Each character is {@code '0'} or {@code '1'}, and {@code s.charAt(0) == '0'}.</li>
     *   <li>{@code 1 <= minJump <= maxJump < s.length()}</li>
     * </ul>
     *
     * <h2>Approach: Dynamic Programming with Prefix Sums</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>For each zero I need to know whether its predecessor interval contains
     * a reachable index. I store cumulative reachability counts and subtract
     * the count before the interval from the count at its far edge. A positive
     * difference establishes reachability. I carry the running count forward
     * and add one only when the current position is reachable. At the end I
     * check whether the last position increased the count. Each range query
     * takes constant time, so the pass is linear, with an integer array for
     * the prefix counts.</p>
     *
     * <h3>Intuition</h3>
     * <p>Represent a reachable index as a contribution of one and an unreachable
     * index as zero. Subtracting two cumulative counts answers the existence
     * question without repeating a predecessor scan.</p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate {@code prefix} with length {@code n + 1} and set
     *       {@code prefix[1] = 1} for the reachable start.</li>
     *   <li>For each index from {@code 1}, compute the clipped predecessor bounds.</li>
     *   <li>For an open position with a nonempty range, use prefix subtraction
     *       to test whether the range contains a reachable predecessor.</li>
     *   <li>Copy the count before the current index and increment it if reachable.</li>
     *   <li>Return {@code prefix[n] > prefix[n - 1]}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code prefix[k]} counts reachable indices strictly below {@code k}.
     *       {@code prefix[0]} starts at zero.</li>
     *   <li>{@code left = Math.max(0, i - maxJump)} and
     *       {@code right = i - minJump} are inclusive bounds in the input.</li>
     *   <li>Short-circuit evaluation checks the character and {@code right >= left}
     *       before reading {@code prefix[right + 1] - prefix[left]}.</li>
     *   <li>{@code prefix[i + 1] = prefix[i] + (reachable ? 1 : 0)} records the
     *       current decision without allocating a separate boolean table.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "011010", minJump = 2, maxJump = 3
     * Initial prefix = [0,1,0,0,0,0,0]
     * i   [left,right]  Decision                          Written slot
     * 1   [0,-1]        Blocked                           prefix[2]=1
     * 2   [0,0]         Blocked                           prefix[3]=1
     * 3   [0,1]         Open, prefix[2] - prefix[0] = 1   prefix[4]=2
     * 4   [1,2]         Blocked                           prefix[5]=2
     * 5   [2,3]         Open, prefix[4] - prefix[2] = 1   prefix[6]=3
     * Final comparison: prefix[6] = 3 and prefix[5] = 2
     * Output: true
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>Before processing {@code i}, the prefix counts up to {@code prefix[i]}
     * are exact. Every predecessor is earlier because {@code minJump >= 1},
     * so the two counts used in a valid query are already available. Their
     * difference certifies that a legal predecessor exists. Adding one exactly
     * on success preserves the prefix invariant, and the last subtraction
     * isolates the goal's contribution.</p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time:</b> Θ(n), where {@code n = s.length()}. All
     *       {@code n - 1} updates take constant time, including blocked positions.</li>
     *   <li><b>Auxiliary space:</b> Θ(n) for the {@code n + 1} integer counters.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A zero at {@code i < minJump} has an empty predecessor range
     *       and leaves the count unchanged.</li>
     *   <li>Equal jump bounds yield a one-position query once the range is in bounds.</li>
     *   <li>A blocked or unreachable goal leaves the last two prefix counts equal.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <p>Each query takes two prefix reads and one subtraction. The same array
     * holds both historical counts and the information needed for the final answer.</p>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <p>The array stores integer counts for the entire string. The sliding-window
     * version keeps boolean entries and one rolling count. This method also
     * finishes the full pass when the goal is blocked.</p>
     */
    record DynamicProgPrefixSum() {

        public boolean canReach(String s, int minJump, int maxJump) {
            int n = s.length();

            int[] prefix = new int[n + 1];
            prefix[1] = 1;

            for (int i = 1; i < n; i++) {

                int left = Math.max(0, i - maxJump);
                int right = i - minJump;

                boolean reachable =
                        s.charAt(i) == '0'
                                && right >= left
                                && prefix[right + 1] - prefix[left] > 0;

                prefix[i + 1] = prefix[i] + (reachable ? 1 : 0);
            }

            return prefix[n] > prefix[n - 1];
        }
    }
    /**
     * Checks reachability by maintaining a running count of eligible reachable predecessors.
     *
     * <h2>LeetCode 1871 - Jump Game VII</h2>
     * <p><b>Difficulty:</b> Medium</p>
     * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game-vii/">Jump Game VII</a></p>
     *
     * <h3>Problem Statement</h3>
     * <p>Start at index {@code 0} of the zero-indexed binary string {@code s}.
     * A jump from {@code i} may land on an in-bounds index {@code j} containing
     * {@code '0'} if {@code minJump <= j - i <= maxJump}. Return {@code true} if
     * the final index is reachable, or {@code false} otherwise.</p>
     *
     * <h3>Example 1</h3>
     * <pre>
     * Input: s = "011010", minJump = 2, maxJump = 3
     * Output: true
     * </pre>
     * <p><b>Official example.</b> The route {@code 0 -> 3 -> 5} uses
     * legal jumps of lengths {@code 3} and {@code 2}.</p>
     *
     * <h3>Example 2</h3>
     * <pre>
     * Input: s = "01101110", minJump = 2, maxJump = 3
     * Output: false
     * </pre>
     * <p><b>Official example.</b> From index {@code 0} the only legal landing
     * is index {@code 3}. Its candidates at indices {@code 5} and {@code 6}
     * are both blocked.</p>
     *
     * <h3>Constraints</h3>
     * <ul>
     *   <li>{@code 2 <= s.length() <= 100000}</li>
     *   <li>Each character is {@code '0'} or {@code '1'}, and {@code s.charAt(0) == '0'}.</li>
     *   <li>{@code 1 <= minJump <= maxJump < s.length()}</li>
     * </ul>
     *
     * <h2>Approach: Dynamic Programming with a Sliding Window</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>I store one boolean per index and maintain the number of reachable
     * positions inside the active predecessor window. As the destination moves
     * right, one index becomes eligible and one expires. I add or subtract
     * their contributions before testing the current character. A zero with a
     * positive window count is reachable, so I can record it and continue.
     * The scan takes linear time and the boolean table takes linear space.
     * The main implementation detail is updating the window even at a blocked
     * position so it stays correct for the next index.</p>
     *
     * <h3>Intuition</h3>
     * <p>Consecutive legal predecessor ranges differ only at their endpoints.
     * Maintaining a count of true values uses that overlap and avoids rescanning
     * the middle of the window.</p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return {@code false} when the destination is blocked.</li>
     *   <li>Allocate {@code dp}, mark index zero reachable, and start the
     *       window count at zero.</li>
     *   <li>At each later index, add the newly eligible reachable predecessor
     *       and remove the one falling outside the range.</li>
     *   <li>Set the current boolean from the landing character and positive-count test.</li>
     *   <li>Return the last boolean.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code dp[i]} records whether index {@code i} can be reached.
     *       {@code reachableCount} excludes index zero until that index enters the window.</li>
     *   <li>{@code entering = i - minJump} is the new right edge.
     *       {@code leaving = i - maxJump - 1} was the previous left edge.</li>
     *   <li>The two {@code >= 0} guards exclude nonexistent predecessors. The
     *       jump bounds ensure any remaining predecessor is earlier than {@code i}.</li>
     *   <li>{@code s.charAt(i) == '0' && reachableCount > 0} decides the state
     *       after both updates, including when the current character is blocked.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "011010", minJump = 2, maxJump = 3
     * Goal is open. Initial dp = [T,F,F,F,F,F], count = 0.
     * i   entering  leaving  Change                    Count  dp[i]
     * 1      -1       -3     Neither index exists.        0     F
     * 2       0       -2     Add reachable index 0.       1     F
     * 3       1       -1     Index 1 is unreachable.      1     T
     * 4       2        0     Remove reachable index 0.    0     F
     * 5       3        1     Add reachable index 3.       1     T
     * Final dp = [T,F,F,T,F,T]
     * Output: true
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>After each update, {@code reachableCount} equals the number of
     * reachable indices in the in-bounds part of
     * {@code [i - maxJump, i - minJump]}. The initial window at index zero
     * contains no valid predecessor, and moving each boundary by one preserves
     * that invariant. Because all candidate states are earlier, a zero is
     * reachable exactly when this count is positive.</p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time:</b> Θ(n) for an open destination, where {@code n = s.length()}.
     *       Each step updates at most two contributions. A blocked goal takes Θ(1).</li>
     *   <li><b>Auxiliary space:</b> Θ(n) for the boolean array on a full scan.
     *       A blocked goal returns before allocating it and uses O(1) space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Before {@code minJump}, the predecessor window stays empty.</li>
     *   <li>With equal jump bounds, the window contains at most one predecessor.</li>
     *   <li>Blocked positions still advance the count, allowing later zero
     *       positions to use the right window.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <p>It replaces repeated predecessor searches with constant work per
     * position and avoids allocating the prefix-sum implementation's integer table.</p>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <p>The implementation stores all previous boolean states. The rolling count
     * answers only the current moving-window query, while prefix sums retain
     * counts for other finalized intervals.</p>
     */
    record DynamicProgSlidingWindow() {

        public boolean canReach(String s, int minJump, int maxJump) {
            int n = s.length();

            if (s.charAt(n - 1) == '1') {
                return false;
            }

            boolean[] dp = new boolean[n];
            dp[0] = true;

            int reachableCount = 0;

            for (int i = 1; i < n; i++) {

                int entering = i - minJump;
                int leaving = i - maxJump - 1;

                // Add the newly eligible predecessor.
                if (entering >= 0 && dp[entering]) {
                    reachableCount++;
                }

                // Remove the predecessor outside the window.
                if (leaving >= 0 && dp[leaving]) {
                    reachableCount--;
                }

                // Determine whether the current index is reachable.
                dp[i] = s.charAt(i) == '0'
                        && reachableCount > 0;
            }

            return dp[n - 1];
        }
    }
}
