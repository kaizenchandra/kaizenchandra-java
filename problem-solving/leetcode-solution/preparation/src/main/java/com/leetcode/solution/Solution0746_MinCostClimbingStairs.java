package com.leetcode.solution;

import java.util.Arrays;

/**
 * LeetCode 746. An array gives the cost of stepping on each stair. You may start at index
 * zero or one and move up one or two stairs after paying for the current stair. Return
 * the minimum cost to reach the top, which is just beyond the last index.
 */
public class Solution0746_MinCostClimbingStairs {

    /**
     * Records the minimum cost for every stair reached and paid for.
     *
     * <h4>Approach</h4>
     * <p>Bottom-up dynamic programming with a cost table.</p>
     * <h5>Interview Explanation</h5>
     * <p>To arrive at a stair, I can come from either of the previous two stairs. I choose
     * the cheaper predecessor and add the current stair's cost. The top itself is free, so
     * the final move can leave from either of the last two stairs.</p>
     * <h5>Algorithm</h5>
     * <ol>
     *   <li>Set the first two table entries to the corresponding stair prices.</li>
     *   <li>For every later stair, add its price to the cheaper of the two previous entries.</li>
     *   <li>Return the smaller of the last two entries.</li>
     * </ol>
     * <h5>Dry Run</h5>
     * <pre>
     * cost = [10,15,20]. Start the table with [10,15].
     * Entry 2 is 20 + min(10,15) = 30. Return min(15,30) = 15.
     * </pre>
     * <h5>Time and Space Complexity</h5>
     * <p>O(n) time and O(n) auxiliary space for n stairs.</p>
     */
    public int minCostClimbingStairs(int[] cost) {
        int[] minCost = new int[cost.length];
        minCost[0] = cost[0];
        minCost[1] = cost[1];
        for (int step = 2; step < cost.length; step++) {
            minCost[step] = cost[step] + Math.min(minCost[step - 1], minCost[step - 2]);
        }
        return Math.min(minCost[cost.length - 1], minCost[cost.length - 2]);
    }

    /**
     * Tracks the cheapest costs for the two preceding stairs.
     *
     * <h2>Approach</h2>
     * <p>Bottom-up dynamic programming with rolling variables.</p>
     * <h3>Interview Explanation</h3>
     * <p>Computing a stair's minimum cost requires only the previous two costs. I carry
     * those forward in two variables and apply the same cheaper-predecessor rule for the top.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize the pair with the first two costs.</li>
     *   <li>For each later stair, compute its total and shift the pair forward.</li>
     *   <li>Return the smaller of the final pair.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * cost = [10,15,20]. The starting pair (10,15) becomes (15,30).
     * Choose 15 and take two steps to the top.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) time and O(1) auxiliary space.</p>
     */
    public record SpaceOptimizedSolution() {
        public int minCostClimbingStairs(int[] cost) {
            int twoStepsBack = cost[0];
            int oneStepBack = cost[1];
            for (int step = 2; step < cost.length; step++) {
                int current = cost[step] + Math.min(twoStepsBack, oneStepBack);
                twoStepsBack = oneStepBack;
                oneStepBack = current;
            }
            return Math.min(twoStepsBack, oneStepBack);
        }
    }

    /**
     * Caches the cheapest remaining cost from each starting stair.
     *
     * <h2>Approach</h2>
     * <p>Top-down recursion with memoization.</p>
     * <h3>Interview Explanation</h3>
     * <p>From a stair, I pay its cost and choose the better of moving forward one or two
     * steps. The two choices can reach the same later stair, so I cache the remaining
     * cost from each stair before comparing the two permitted starts.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize a memo table with a sentinel of -1, which is below any valid cost.</li>
     *   <li>Return zero at or beyond the top. For a stair, cache its price plus the smaller
     *       memoized cost of moving forward one or two steps.</li>
     *   <li>Compare the remaining costs from stair zero and stair one.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * cost = [10,15,20].
     * From step 2 the cost is 20. From step 1 it is 15 + min(20,0) = 15.
     * From step 0 it is 10 + min(15,20) = 25. Return 15.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) time and O(n) auxiliary space for the memo table and recursion stack.</p>
     */
    public record MemoizationSolution() {
        public int minCostClimbingStairs(int[] cost) {
            int[] memo = new int[cost.length];
            Arrays.fill(memo, -1);
            return Math.min(minCostFrom(cost, 0, memo), minCostFrom(cost, 1, memo));
        }

        private int minCostFrom(int[] cost, int step, int[] memo) {
            if (step >= cost.length) {
                return 0;
            }
            if (memo[step] == -1) {
                memo[step] = cost[step]
                        + Math.min(minCostFrom(cost, step + 1, memo), minCostFrom(cost, step + 2, memo));
            }
            return memo[step];
        }
    }
}
