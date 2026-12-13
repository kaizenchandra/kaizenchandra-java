package com.leetcode.solution;

import java.util.HashMap;
import java.util.Map;

/**
 * LeetCode 2291. Maximum Profit From Trading Stocks. Returns the maximum profit from buying
 * stocks within a shared budget and selling them at their given future prices. Each stock can
 * be bought at most once.
 *
 * <p><a href="https://leetcode.com/problems/maximum-profit-from-trading-stocks/">LeetCode problem</a></p>
 */
public class Solution2291_MaxProfitFromTradingStocks {

    /**
     * Tracks the best profit for each budget in a single array.
     *
     * <h2>Approach: One-Dimensional 0/1 Knapsack</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I treat each stock as a knapsack item with purchase cost and net profit. The best value
     * indexed by budget means the maximum profit I can earn spending at most that amount. I skip
     * losing or unaffordable stocks and update affordable budgets in descending order. That way a
     * paid stock uses the previous stock's smaller-budget result, so I cannot pick it twice. I
     * return the entry at the full budget. The runtime depends on the numeric budget and the
     * rolling array holds one row.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * For each stock, the only decisions are to skip it or spend its price once and add the profit
     * to the remaining capacity's earlier optimum.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate zero-filled {@code best} for capacities through {@code budget}.</li>
     *   <li>Compute {@code cost} and long {@code profit} for each stock. Skip it if nonprofitable
     *       or over budget.</li>
     *   <li>From {@code budget} down to {@code cost}, compare skipping with
     *       {@code best[available - cost] + profit}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>Descending {@code available} leaves smaller capacities untouched for a positive-cost
     *       stock.</li>
     *   <li>A free profitable stock adds its gain once to each cell because each capacity is
     *       assigned once for that stock.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input present = [2,3,0], future = [5,7,1], budget = 3.
     * best starts [0,0,0,0]. Stock 0 yields [0,0,3,3].
     * Stock 1 yields [0,0,3,4]. Free stock yields [1,1,4,5].
     * Output 5.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The rolling array implements one 0/1 transition per stock and capacity. Its update direction
     * preserves the prior-row dependency.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O((n + 1)(B + 1)) for n stocks and budget B; with all stocks
     *       skipped, Theta(n + B + 1). The budget factor is pseudo-polynomial.</li>
     *   <li><b>Auxiliary space complexity</b> is O(B + 1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A zero budget can still admit free stocks. Taking no stocks gives zero if all gains are
     *       nonpositive.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses one dense row and skips items that cannot improve any feasible solution.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Assumes aligned price arrays and nonnegative costs and budget. Large budgets can
     *       exhaust memory or overflow the array dimension, and large profits fail checked
     *       narrowing.</li>
     * </ul>
     */
    public record Solution() {
        public int maximumProfit(int[] present, int[] future, int budget) {
            long[] best = new long[budget + 1];
            for (int stock = 0; stock < present.length; stock++) {
                int cost = present[stock];
                long profit = (long) future[stock] - cost;
                if (profit <= 0 || cost > budget) {
                    continue;
                }

                // Descending budgets prevent using a paid stock twice. A free stock updates each budget once.
                for (int available = budget; available >= cost; available--) {
                    best[available] = Math.max(best[available], best[available - cost] + profit);
                }
            }
            return Math.toIntExact(best[budget]);
        }
    }

    /**
     * Stores the optimum for every prefix of stocks and every available budget.
     *
     * <h2>Approach: Two-Dimensional 0/1 Knapsack</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I use a table where the row tells me how many stocks I have considered and the column is the
     * budget cap. At each cell I can skip the stock and copy the previous row. If its cost fits, I
     * also compare the profit from taking it plus the previous row at the remaining budget.
     * Referencing the previous row handles both paid and free items without letting an item appear
     * twice. The table is easy to trace and consumes space proportional to stocks times budget.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The previous-row cell isolates decisions made before the current stock, leaving exactly the
     * two 0/1 choices.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code best} to zeros with one row for the empty stock prefix.</li>
     *   <li>For each stock and capacity compute {@code skip = best[stock][available]}.</li>
     *   <li>If the stock fits, compare {@code skip} with
     *       {@code best[stock][available - cost] + profit}. Save the result in the next row.</li>
     *   <li>Return the final cell after all stocks.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code cost <= available} prevents negative remaining capacity for nonnegative
     *       prices.</li>
     *   <li>The skip maximum automatically discards negative-profit purchases without a separate
     *       pruning branch.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input present = [2,3,0], future = [5,7,1], budget = 3.
     * Row 0 is [0,0,0,0].
     * Stock 0 row = [0,0,3,3]. Stock 1 row = [0,0,3,4].
     * Free stock row = [1,1,4,5]. Output 5.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Inductively the previous row already maximizes both allowed predecessor budgets. Evaluating
     * the two cases yields the optimum for the next prefix.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta((n + 1)(B + 1)) for n stocks and budget B, including
     *       zero initialization.</li>
     *   <li><b>Auxiliary space complexity</b> is Theta((n + 1)(B + 1)); the dimensions depend on
     *       the numeric capacity.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Zero budget allows free profitable items. A costly item propagates the previous row in
     *       too-small columns.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Makes use-once semantics visible and keeps intermediate capacities for review.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Storage grows quickly on wide budgets and can fail allocation. Requires aligned arrays,
     *       nonnegative cost and budget, and an int-representable result.</li>
     * </ul>
     */
    public record Tabulation() {
        public int maximumProfit(int[] present, int[] future, int budget) {
            long[][] best = new long[present.length + 1][budget + 1];
            for (int stock = 0; stock < present.length; stock++) {
                int cost = present[stock];
                long profit = (long) future[stock] - cost;
                for (int available = 0; available <= budget; available++) {
                    long skip = best[stock][available];
                    best[stock + 1][available] = cost <= available
                            ? Math.max(skip, best[stock][available - cost] + profit)
                            : skip;
                }
            }
            return Math.toIntExact(best[present.length][budget]);
        }
    }

    /**
     * Tracks profitable feasible spending totals in a hash map rather than allocating all budget
     * columns.
     *
     * <h2>Approach: Sparse 0/1 Knapsack by Exact Spending</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I represent a state by exactly how much I have spent and keep only the highest profit for
     * that amount. I start with zero spend and zero profit. For each profitable affordable stock, I
     * copy the current map to keep skip choices, then add purchases only from that original
     * snapshot. I merge same-spend states by profit and track the best value across every feasible
     * spending key. This can save space when a large budget has few reachable spends, though dense
     * coverage and repeated copying reduce the benefit.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * At a fixed spending amount, a lower-profit state has identical remaining options and can be
     * discarded.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Reject negative budget and initialize {@code bestBySpending} with {@code 0 -> 0L}.</li>
     *   <li>For each stock with positive gain and cost within budget, copy the current map into
     *       {@code next}.</li>
     *   <li>For each old state that still fits, add the purchase and merge its profit with
     *       {@code Math::max}.</li>
     *   <li>Update {@code best} and advance to {@code next} after the iteration.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code cost <= budget - spent} bounds spending for nonnegative costs.</li>
     *   <li>Iterating {@code bestBySpending} while updating {@code next} prevents selecting the
     *       same stock twice.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input present = [2,3,0], future = [5,7,1], budget = 3.
     * Initial map {0:0}. After stock 0: {0:0, 2:3}.
     * After stock 1: {0:0, 2:3, 3:4}; spend 2 cannot add cost 3.
     * Free stock improves each key once to {0:1, 2:4, 3:5}.
     * Output 5.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Copying preserves all skips and merging all valid purchases gives the best profit per exact
     * spend. Maximal profit over those keys solves the at-most-budget objective.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n + sum of processed map sizes) expected under ordinary
     *       hashing, bounded by O(n(1 + R)) for n stocks and R maximum reachable totals.</li>
     *   <li><b>Auxiliary space complexity</b> is O(R) across current and next maps. R is at most B
     *       + 1 for nonnegative integer costs and budget B.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A free stock improves each old key without inserting a new spending total. Negative
     *       budget throws explicitly.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Memory tracks reachable spending rather than the full numeric budget.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Dense spending can make maps costlier than the array. The map is copied for every
     *       eligible item. Assumes aligned arrays and nonnegative costs, with checked int
     *       narrowing.</li>
     * </ul>
     */
    public record SparseDynamicProgramming() {
        public int maximumProfit(int[] present, int[] future, int budget) {
            if (budget < 0) {
                throw new IllegalArgumentException("Budget must be nonnegative");
            }

            Map<Integer, Long> bestBySpending = Map.of(0, 0L);
            long best = 0;
            for (int stock = 0; stock < present.length; stock++) {
                int cost = present[stock];
                long profit = (long) future[stock] - cost;
                if (profit <= 0 || cost > budget) {
                    continue;
                }

                Map<Integer, Long> next = new HashMap<>(bestBySpending);
                for (var state : bestBySpending.entrySet()) {
                    int spent = state.getKey();
                    if (cost <= budget - spent) {
                        long candidate = state.getValue() + profit;
                        next.merge(spent + cost, candidate, Math::max);
                        best = Math.max(best, candidate);
                    }
                }
                bestBySpending = next;
            }
            return Math.toIntExact(best);
        }
    }

    /**
     * Explores feasible subsets by advancing one stock per recursive decision.
     *
     * <h2>Approach: Recursive Buy-or-Skip Enumeration</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I recurse on the next stock and the remaining funds. First I consider skipping the stock. If
     * it costs no more than the budget left and would earn a positive gain, I also consider buying
     * it, subtracting its cost, and adding its gain to the best continuation. Both branches advance
     * the stock index, so an item can be taken only once. This is a clear reference implementation,
     * but it repeats subproblems and can take exponential time.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Any feasible optimal subset can omit nonpositive-profit stocks when costs are nonnegative.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Reject negative budget and start {@code search} at stock zero.</li>
     *   <li>Return zero at {@code stock == present.length}. Otherwise compute the skip branch
     *       first.</li>
     *   <li>If the stock fits and is profitable, recurse on the reduced budget and compare taking
     *       it with skipping it.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code budget - cost} applies only to the buy branch, and {@code stock + 1} advances
     *       both branches.</li>
     *   <li>The entry point narrows only the final maximum with {@code Math.toIntExact}.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input present = [2,3,0], future = [5,7,1], budget = 3.
     * Skip stock 0: stock 1 can be taken for 4, and stock 2 adds 1.
     * Take stock 0: remaining budget 1 rules out stock 1; stock 2 still adds 1.
     * Compare 5 with 3 + 1. Output 5.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The recursion covers every useful feasible selection exactly once by handling each stock in
     * fixed order. Taking the larger branch result preserves the optimum.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(2^n) for n stocks in the worst case, or Theta(n + 1) when
     *       no buy branch can be taken.</li>
     *   <li><b>Auxiliary space complexity</b> is O(n + 1) call frames.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Zero budget still allows free stocks. No stocks gives zero.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Directly expresses the recurrence without budget-indexed memory.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>No memoization, so large input can cause exponential work or stack overflow. Assumes
     *       aligned arrays and nonnegative costs, and checks int narrowing.</li>
     * </ul>
     */
    public record BruteForce() {
        public int maximumProfit(int[] present, int[] future, int budget) {
            if (budget < 0) {
                throw new IllegalArgumentException("Budget must be nonnegative");
            }
            return Math.toIntExact(search(present, future, budget, 0));
        }

        private static long search(int[] present, int[] future, int budget, int stock) {
            if (stock == present.length) {
                return 0;
            }

            int cost = present[stock];
            long profit = (long) future[stock] - cost;
            long best = search(present, future, budget, stock + 1);
            if (cost <= budget && profit > 0) {
                best = Math.max(best, profit + search(present, future, budget - cost, stock + 1));
            }
            return best;
        }
    }
}
