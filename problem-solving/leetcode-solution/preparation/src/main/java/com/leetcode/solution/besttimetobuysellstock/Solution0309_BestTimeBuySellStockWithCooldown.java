package com.leetcode.solution.besttimetobuysellstock;

/** Best Time to Buy and Sell Stock With Cooldown. Buying requires a full day after a sale. */
public class Solution0309_BestTimeBuySellStockWithCooldown {

    /** Rolls the cash and holding states in O(n) time and O(1) space. */
    public record Solution() {
        public int maxProfit(int[] prices) {
            if (prices.length == 0) {
                return 0;
            }

            long cash = 0;
            long cashTwoDaysAgo = 0;
            long holding = -(long) prices[0];
            for (int day = 1; day < prices.length; day++) {
                long price = prices[day];
                long nextCash = Math.max(cash, holding + price);
                holding = Math.max(holding, cashTwoDaysAgo - price);
                cashTwoDaysAgo = cash;
                cash = nextCash;
            }
            return Math.toIntExact(cash);
        }
    }

    /** Stores cash and holding states by day in O(n) time and space. */
    public record Tabulation() {
        public int maxProfit(int[] prices) {
            int days = prices.length;
            if (days == 0) {
                return 0;
            }

            long[] cash = new long[days];
            long[] holding = new long[days];
            holding[0] = -(long) prices[0];
            for (int day = 1; day < days; day++) {
                long available = day < 2 ? 0 : cash[day - 2];
                holding[day] = Math.max(holding[day - 1], available - prices[day]);
                cash[day] = Math.max(cash[day - 1], holding[day - 1] + prices[day]);
            }
            return Math.toIntExact(cash[days - 1]);
        }
    }

    /** Enumerates the final purchase day in O(n^2) time and O(n) space. */
    public record EnumerateBuyDays() {
        public int maxProfit(int[] prices) {
            int days = prices.length;
            if (days == 0) {
                return 0;
            }

            long[] cash = new long[days];
            for (int sell = 1; sell < days; sell++) {
                long best = cash[sell - 1];
                for (int buy = 0; buy < sell; buy++) {
                    long earlier = buy < 2 ? 0 : cash[buy - 2];
                    best = Math.max(best, earlier + (long) prices[sell] - prices[buy]);
                }
                cash[sell] = best;
            }
            return Math.toIntExact(cash[days - 1]);
        }
    }
}
