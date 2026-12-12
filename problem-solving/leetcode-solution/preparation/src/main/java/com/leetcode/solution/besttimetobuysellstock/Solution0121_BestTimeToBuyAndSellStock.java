package com.leetcode.solution.besttimetobuysellstock;

/** Best Time to Buy and Sell Stock. At most one trade is allowed. */
public class Solution0121_BestTimeToBuyAndSellStock {

    /** Tracks the cheapest earlier purchase in O(n) time and O(1) space. */
    public int maxProfit(int[] prices) {
        long best = 0;
        int minimumPrice = Integer.MAX_VALUE;
        for (int price : prices) {
            minimumPrice = Math.min(minimumPrice, price);
            best = Math.max(best, (long) price - minimumPrice);
        }
        return Math.toIntExact(best);
    }

    /** Checks all buy and sell days in O(n^2) time and O(1) space. */
    public record BruteForce() {
        public int maxProfit(int[] prices) {
            long best = 0;
            for (int buy = 0; buy < prices.length - 1; buy++) {
                for (int sell = buy + 1; sell < prices.length; sell++) {
                    best = Math.max(best, (long) prices[sell] - prices[buy]);
                }
            }
            return Math.toIntExact(best);
        }
    }

    /** Scans backward to track the best later sale in O(n) time and O(1) space. */
    public record SuffixMaximum() {
        public int maxProfit(int[] prices) {
            long best = 0;
            int maximumPrice = Integer.MIN_VALUE;
            for (int day = prices.length - 1; day >= 0; day--) {
                maximumPrice = Math.max(maximumPrice, prices[day]);
                best = Math.max(best, (long) maximumPrice - prices[day]);
            }
            return Math.toIntExact(best);
        }
    }

    /** Applies Kadane's algorithm to daily price changes in O(n) time and O(1) space. */
    public record DailyChanges() {
        public int maxProfit(int[] prices) {
            long endingToday = 0;
            long best = 0;
            for (int day = 1; day < prices.length; day++) {
                long change = (long) prices[day] - prices[day - 1];
                endingToday = Math.max(0, endingToday + change);
                best = Math.max(best, endingToday);
            }
            return Math.toIntExact(best);
        }
    }
}
