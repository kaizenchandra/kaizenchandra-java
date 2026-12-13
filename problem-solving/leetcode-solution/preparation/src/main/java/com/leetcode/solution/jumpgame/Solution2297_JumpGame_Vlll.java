package com.leetcode.solution.jumpgame;

import java.util.Arrays;

/**
 * Contains two dynamic programming approaches to minimum-cost forward jumps.
 *
 * <h2>LeetCode 2297 - Jump Game VIII</h2>
 * <p><b>Difficulty:</b> Medium</p>
 * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game-viii/">Jump Game VIII</a></p>
 * <p>LeetCode lists the title and difficulty publicly. The problem details below
 * use the supplied source and the public
 * <a href="https://leetcode.doocs.org/en/lc/2297/">LeetCode Wiki reference</a>
 * because the official statement requires Premium access.</p>
 *
 * <h3>Problem Statement</h3>
 * <p>Given equally sized zero-indexed arrays {@code nums} and {@code costs},
 * start at index {@code 0} for free. From index {@code i}, the allowed forward
 * destinations are the following indices, when they exist:</p>
 * <ul>
 *   <li>The first later index {@code j} with {@code nums[j] >= nums[i]}.
 *       Every intervening value is strictly below {@code nums[i]}.</li>
 *   <li>The first later index {@code j} with {@code nums[j] < nums[i]}.
 *       Every intervening value is at least {@code nums[i]}.</li>
 * </ul>
 * <p>Pay {@code costs[j]} when landing on {@code j}. Return the least total
 * cost to reach the final index. For one element, the cost is zero.</p>
 *
 * <h3>Example 1</h3>
 * <pre>
 * Input: nums = [3,2,4,4,1], costs = [3,7,6,4,2]
 * Output: 8
 * </pre>
 * <p><b>Supplied example.</b> The route {@code 0 -> 2 -> 4} costs
 * {@code 6 + 2}. Landing at index {@code 1} or taking the extra step
 * through index {@code 3} would cost more.</p>
 *
 * <h3>Example 2</h3>
 * <pre>
 * Input: nums = [0,1,2], costs = [1,1,1]
 * Output: 2
 * </pre>
 * <p><b>Supplied example.</b> Each next greater-or-equal destination is
 * the adjacent index, so both landings are required.</p>
 *
 * <h3>Constraints</h3>
 * <ul>
 *   <li>{@code n == nums.length == costs.length}</li>
 *   <li>{@code 1 <= n <= 100000}</li>
 *   <li>{@code 0 <= nums[i] <= 100000} and {@code 0 <= costs[i] <= 100000}</li>
 * </ul>
 *
 * <p>{@link DynamicProgLinearSolution} scans for outgoing jumps.
 * {@link DynamicProgTwoMonotonicStack} finds incoming jumps with two stacks.</p>
 */
public class Solution2297_JumpGame_Vlll {

    /**
     * Computes minimum landing cost by scanning for the first destination of each jump type.
     *
     * <h2>LeetCode 2297 - Jump Game VIII</h2>
     * <p><b>Difficulty:</b> Medium</p>
     * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game-viii/">Jump Game VIII</a></p>
     * <p>LeetCode lists the title and difficulty publicly. The problem details below
     * use the supplied source and the public
     * <a href="https://leetcode.doocs.org/en/lc/2297/">LeetCode Wiki reference</a>
     * because the official statement requires Premium access.</p>
     *
     * <h3>Problem Statement</h3>
     * <p>Given equally sized zero-indexed arrays {@code nums} and {@code costs},
     * start at index {@code 0} for free. From index {@code i}, the allowed forward
     * destinations are the following indices, when they exist:</p>
     * <ul>
     *   <li>The first later index {@code j} with {@code nums[j] >= nums[i]}.
     *       Every intervening value is strictly below {@code nums[i]}.</li>
     *   <li>The first later index {@code j} with {@code nums[j] < nums[i]}.
     *       Every intervening value is at least {@code nums[i]}.</li>
     * </ul>
     * <p>Pay {@code costs[j]} when landing on {@code j}. Return the least total
     * cost to reach the final index. For one element, the cost is zero.</p>
     *
     * <h3>Example 1</h3>
     * <pre>
     * Input: nums = [3,2,4,4,1], costs = [3,7,6,4,2]
     * Output: 8
     * </pre>
     * <p><b>Supplied example.</b> The route {@code 0 -> 2 -> 4} costs
     * {@code 6 + 2}. Landing at index {@code 1} or taking the extra step
     * through index {@code 3} would cost more.</p>
     *
     * <h3>Example 2</h3>
     * <pre>
     * Input: nums = [0,1,2], costs = [1,1,1]
     * Output: 2
     * </pre>
     * <p><b>Supplied example.</b> Each next greater-or-equal destination is
     * the adjacent index, so both landings are required.</p>
     *
     * <h3>Constraints</h3>
     * <ul>
     *   <li>{@code n == nums.length == costs.length}</li>
     *   <li>{@code 1 <= n <= 100000}</li>
     *   <li>{@code 0 <= nums[i] <= 100000} and {@code 0 <= costs[i] <= 100000}</li>
     * </ul>
     *
     * <h2>Approach: Dynamic Programming with Linear Destination Searches</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>I view the indices as a weighted directed graph whose jumps always go
     * right, so processing indices in order processes every source after all
     * its possible predecessors. I keep the cheapest known cost per index.
     * From each source I scan the suffix until I find the first greater-or-equal
     * value and the first strictly smaller value. For each first match, I add
     * its landing cost and keep the cheaper route already available. This
     * directly implements the two jump rules and uses one cost array. If one
     * of the jump types is missing from many suffixes, the repeated searches
     * can take quadratic time.</p>
     *
     * <h3>Intuition</h3>
     * <p>The first match for a comparison is the only destination of that type.
     * Since all edges point right, a forward pass can propagate already
     * finalized minima to their destinations.</p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize all entries in {@code dp} to {@code Long.MAX_VALUE}
     *       and set {@code dp[0] = 0}.</li>
     *   <li>For each source through {@code n - 2}, clear the two destination flags.</li>
     *   <li>Scan later positions and relax the first greater-or-equal match
     *       and the first strictly smaller match.</li>
     *   <li>Break after both matches or finish at the end of the suffix.</li>
     *   <li>Return {@code dp[n - 1]}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code dp[i]} is the lowest known accumulated cost to land at index
     *       {@code i}. The {@code long} type accommodates sums exceeding
     *       {@link Integer#MAX_VALUE}.</li>
     *   <li>{@code foundGreater} includes equality because the first branch
     *       checks {@code nums[j] >= nums[i]}. {@code foundSmaller} uses
     *       {@code nums[j] < nums[i]}, so one index cannot fill both roles.</li>
     *   <li>{@code Math.min(dp[j], dp[i] + costs[j])} retains the best incoming
     *       cost and charges for the destination.</li>
     *   <li>{@code dp[i]} is finite when used, because every adjacent successor
     *       qualifies for one of the two jump types. The sentinel is therefore
     *       never used as the left-hand cost in an addition for valid input.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [3,2,4,4,1], costs = [3,7,6,4,2]
     * Initial dp = [0,INF,INF,INF,INF]
     * i=0: j=1 is smaller, set dp[1]=7. j=2 is greater, set dp[2]=6. Break.
     * i=1: j=2 is greater, keep dp[2]=min(6,13)=6.
     *      j=3 repeats that jump type. j=4 is smaller, set dp[4]=9. Break.
     * i=2: j=3 is equal, set dp[3]=10. j=4 is smaller, improve dp[4] to 8. Break.
     * i=3: j=4 is smaller, keep dp[4]=min(8,12)=8. The suffix ends.
     * Final dp = [0,7,6,10,8]
     * Output: 8
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>Scanning left to right from a source selects exactly the allowed first
     * match for each comparison. When processing source {@code i}, every
     * incoming edge to it has already been relaxed by an earlier source, so
     * {@code dp[i]} is optimal. Relaxing all its outgoing edges preserves the
     * minimum cost for later processing, and the last entry gives the answer.</p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time:</b> For {@code n = nums.length}, the best case is Θ(n)
     *       when both types appear nearby, as in alternating rising peaks and
     *       falling troughs. The worst case is Θ(n²). For example, a nondecreasing
     *       array has no strictly smaller successor, so each full suffix is scanned.</li>
     *   <li><b>Auxiliary space:</b> Θ(n) for the cost table. The result is a single {@code long}.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>One element skips the source loop and returns zero.</li>
     *   <li>Equal values fill the greater-or-equal branch and may leave the
     *       smaller branch unresolved through the rest of the suffix.</li>
     *   <li>Zero landing costs are valid and can tie competing paths.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <p>The direct scan is easy to relate to the jump rules and uses one
     * primitive array. It leaves both input arrays intact.</p>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <p>The early break helps only once both jump types appear. The two-stack
     * approach uses two additional arrays to discover the same edges in
     * linear time.</p>
     */
    record DynamicProgLinearSolution() {

        public long minCost(int[] nums, int[] costs) {
            int n = nums.length;

            long[] dp = new long[n];
            Arrays.fill(dp, Long.MAX_VALUE);

            dp[0] = 0;

            for (int i = 0; i < n - 1; i++) {

                boolean foundGreater = false;
                boolean foundSmaller = false;

                for (int j = i + 1; j < n; j++) {

                    if (!foundGreater && nums[j] >= nums[i]) {

                        dp[j] = Math.min(dp[j], dp[i] + costs[j]);
                        foundGreater = true;

                    } else if (!foundSmaller && nums[j] < nums[i]) {

                        dp[j] = Math.min(dp[j], dp[i] + costs[j]);
                        foundSmaller = true;
                    }

                    if (foundGreater && foundSmaller) {
                        break;
                    }
                }
            }

            return dp[n - 1];
        }
    }


    /**
     * Computes minimum landing cost with dynamic programming and two monotonic stacks.
     *
     * <h2>LeetCode 2297 - Jump Game VIII</h2>
     * <p><b>Difficulty:</b> Medium</p>
     * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game-viii/">Jump Game VIII</a></p>
     * <p>LeetCode lists the title and difficulty publicly. The problem details below
     * use the supplied source and the public
     * <a href="https://leetcode.doocs.org/en/lc/2297/">LeetCode Wiki reference</a>
     * because the official statement requires Premium access.</p>
     *
     * <h3>Problem Statement</h3>
     * <p>Given equally sized zero-indexed arrays {@code nums} and {@code costs},
     * start at index {@code 0} for free. From index {@code i}, the allowed forward
     * destinations are the following indices, when they exist:</p>
     * <ul>
     *   <li>The first later index {@code j} with {@code nums[j] >= nums[i]}.
     *       Every intervening value is strictly below {@code nums[i]}.</li>
     *   <li>The first later index {@code j} with {@code nums[j] < nums[i]}.
     *       Every intervening value is at least {@code nums[i]}.</li>
     * </ul>
     * <p>Pay {@code costs[j]} when landing on {@code j}. Return the least total
     * cost to reach the final index. For one element, the cost is zero.</p>
     *
     * <h3>Example 1</h3>
     * <pre>
     * Input: nums = [3,2,4,4,1], costs = [3,7,6,4,2]
     * Output: 8
     * </pre>
     * <p><b>Supplied example.</b> The route {@code 0 -> 2 -> 4} costs
     * {@code 6 + 2}. Landing at index {@code 1} or taking the extra step
     * through index {@code 3} would cost more.</p>
     *
     * <h3>Example 2</h3>
     * <pre>
     * Input: nums = [0,1,2], costs = [1,1,1]
     * Output: 2
     * </pre>
     * <p><b>Supplied example.</b> Each next greater-or-equal destination is
     * the adjacent index, so both landings are required.</p>
     *
     * <h3>Constraints</h3>
     * <ul>
     *   <li>{@code n == nums.length == costs.length}</li>
     *   <li>{@code 1 <= n <= 100000}</li>
     *   <li>{@code 0 <= nums[i] <= 100000} and {@code 0 <= costs[i] <= 100000}</li>
     * </ul>
     *
     * <h2>Approach: Dynamic Programming with Two Monotonic Stacks</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>I scan potential destinations from left to right and keep two stacks of
     * earlier indices waiting for their first match. One stack resolves the next
     * greater-or-equal value, and the other resolves the next strictly smaller
     * value. When I pop an index, the current index is its first valid landing
     * of that type, so I relax the current cost using the popped index's finalized
     * cost. I handle both stacks before adding the current position. This
     * combines edge discovery and shortest-path computation in one pass.
     * Each index is pushed and popped at most once per stack, giving linear
     * time in exchange for two extra arrays.</p>
     *
     * <h3>Intuition</h3>
     * <p>The legal jumps are edges in an acyclic graph ordered by index.
     * Monotonic stacks keep unresolved sources in value order so all sources
     * satisfied by the current value form a suffix of the relevant stack.</p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Set {@code dp[0]} to zero, initialize the remaining costs to
     *       {@code Long.MAX_VALUE}, and start with two empty stacks.</li>
     *   <li>For each index, pop from {@code decreasing} while its top value
     *       is at most the current value. Relax the current cost for every pop.</li>
     *   <li>Pop from {@code increasing} while its top value is strictly greater.
     *       Again, relax for every pop.</li>
     *   <li>Push the current index onto both stacks after processing incoming jumps.</li>
     *   <li>Return the final cost entry.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code decreasing} stores indices with strictly decreasing values
     *       from bottom to top. The condition
     *       {@code nums[decreasing[decSize - 1]] <= nums[i]} pops equality too.</li>
     *   <li>{@code increasing} stores indices with nondecreasing values.
     *       The condition {@code nums[increasing[incSize - 1]] > nums[i]}
     *       keeps equal values in this stack.</li>
     *   <li>{@code decSize} and {@code incSize} track occupied slots in two
     *       primitive arrays. Decrementing a size before indexing pops its top.</li>
     *   <li>{@code prev} is the source of a newly discovered edge. The update
     *       {@code Math.min(dp[i], dp[prev] + costs[i])} charges only for landing
     *       at {@code i}. Each index has a route via adjacent positions, so source
     *       costs are finite and the {@code long} values accommodate large totals.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [3,2,4,4,1], costs = [3,7,6,4,2]
     * Initial dp = [0,INF,INF,INF,INF]. Both stacks empty.
     * Stacks list indices from bottom to top.
     *
     * i   Pops and cost updates                         After push: decreasing | increasing
     * 0   No pops                                       [0]   | [0]
     * 1   Increasing pops 0. dp[1]=0+7=7.               [0,1] | [1]
     * 2   Decreasing pops 1 then 0. dp[2]: 13, then 6.   [2]   | [1,2]
     * 3   Decreasing pops 2 on equality. dp[3]=6+4=10.   [3]   | [1,2,3]
     * 4   Increasing pops 3, 2, 1. dp[4]: 12, 8, 8.      [3,4] | [4]
     *
     * Final dp = [0,7,6,10,8]
     * Output: 8
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>Each stack holds sources whose first qualifying successor for its
     * comparison has yet to appear. For the greater-or-equal stack, if the
     * top value exceeds the current value, all deeper values do too. For the
     * strictly smaller stack, if the top value is at most the current value,
     * all deeper values are also at most the current value. The pop loops
     * therefore find every source whose first match occurs here. All popped
     * indices are earlier and already have finalized costs. Taking the minimum
     * of all incoming candidates finalizes the current cost before it is pushed.</p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time:</b> Θ(n), where {@code n = nums.length}. The outer loop
     *       visits all indices, and the inner loops perform at most one pop
     *       per index per stack over the entire scan.</li>
     *   <li><b>Auxiliary space:</b> Θ(n) for one {@code long[]} cost table and
     *       two {@code int[]} stacks. The result is a single {@code long}.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A single index is pushed onto both stacks and the free starting
     *       cost is returned.</li>
     *   <li>Equal values pop from the decreasing stack and accumulate in the
     *       nondecreasing stack until a smaller value arrives.</li>
     *   <li>Strictly monotone input can leave one stack unresolved through the
     *       final index. No further landing exists for those pending jumps.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <p>The algorithm discovers and relaxes edges without building adjacency
     * lists, boxing indices, or modifying either input array.</p>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <p>Two full-size stacks increase memory use over the direct-scan dynamic
     * program. Correct duplicate handling depends on using the inclusive and
     * strict comparisons on their respective stacks.</p>
     */
    record DynamicProgTwoMonotonicStack(){

            public long minCost(int[] nums, int[] costs) {
                int n = nums.length;

                long[] dp = new long[n];
                Arrays.fill(dp, Long.MAX_VALUE);
                dp[0] = 0;

                // Monotonic stacks implemented using primitive arrays.
                int[] decreasing = new int[n];
                int[] increasing = new int[n];

                int decSize = 0;
                int incSize = 0;

                for (int i = 0; i < n; i++) {

                    // Next greater-or-equal destination.
                    while (decSize > 0
                            && nums[decreasing[decSize - 1]] <= nums[i]) {

                        int prev = decreasing[--decSize];

                        dp[i] = Math.min(
                                dp[i], dp[prev] + costs[i]
                        );
                    }

                    // Next strictly smaller destination.
                    while (incSize > 0
                            && nums[increasing[incSize - 1]] > nums[i]) {

                        int prev = increasing[--incSize];

                        dp[i] = Math.min(
                                dp[i], dp[prev] + costs[i]
                        );
                    }

                    // Current index waits for its future destinations.
                    decreasing[decSize++] = i;
                    increasing[incSize++] = i;
                }

                return dp[n - 1];
            }

    }
}
