package com.leetcode.solution;

import java.util.HashMap;
import java.util.Map;

/** Maximum Profit From Trading Stocks. Each stock can be bought at most once within the budget. */
public class Solution2291_MaxProfitFromTradingStocks {

    /** Uses 0/1 knapsack in O((n + 1) * (budget + 1)) time and O(budget + 1) space. */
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

    /** Keeps one knapsack row per stock in O((n + 1) * (budget + 1)) time and space. */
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

    /** Tracks reachable spending totals in O(n * r) expected time and O(r) space for r totals. */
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

    /** Explores buying or skipping each stock in O(2^n) time and O(n) stack space. */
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
