package com.leetcode.solution.besttimetobuysellstock;

import java.util.Arrays;

/** Best Time to Buy and Sell Stock IV. At most k trades are allowed. */
public class Solution0188_BestTimeToBuySellStock_IV {

    /** Rolls the buy and sell states in O(n * k) time and O(k) space. */
    public record Solution() {
        public int maxProfit(int k, int[] prices) {
            int days = prices.length;
            if (days == 0 || k == 0) {
                return 0;
            }
            if (k >= days / 2) {
                return Solution0122_BestTimeToBuySellStock_ll.unlimitedProfit(prices);
            }

            long[] holding = new long[k + 1];
            long[] cash = new long[k + 1];
            Arrays.fill(holding, -(long) prices[0]);
            for (int day = 1; day < days; day++) {
                long price = prices[day];
                for (int trades = k; trades > 0; trades--) {
                    cash[trades] = Math.max(cash[trades], holding[trades] + price);
                    holding[trades] = Math.max(holding[trades], cash[trades - 1] - price);
                }
            }
            return Math.toIntExact(cash[k]);
        }
    }

    /** Keeps a transaction-by-day table in O(n * k) time and space. */
    public record Tabulation() {
        public int maxProfit(int k, int[] prices) {
            int days = prices.length;
            if (days == 0 || k == 0) {
                return 0;
            }
            if (k >= days / 2) {
                return Solution0122_BestTimeToBuySellStock_ll.unlimitedProfit(prices);
            }

            long[][] cash = new long[k + 1][days];
            for (int trades = 1; trades <= k; trades++) {
                long bestBuyBalance = -(long) prices[0];
                for (int day = 1; day < days; day++) {
                    cash[trades][day] = Math.max(cash[trades][day - 1], bestBuyBalance + prices[day]);
                    bestBuyBalance = Math.max(bestBuyBalance, cash[trades - 1][day - 1] - prices[day]);
                }
            }
            return Math.toIntExact(cash[k][days - 1]);
        }
    }

    /** Enumerates the final purchase day in O(k * n^2) time and O(k * n) space. */
    public record EnumerateBuyDays() {
        public int maxProfit(int k, int[] prices) {
            int days = prices.length;
            if (days == 0 || k == 0) {
                return 0;
            }
            int limit = Math.min(k, days / 2);
            long[][] cash = new long[limit + 1][days];
            for (int trades = 1; trades <= limit; trades++) {
                for (int sell = 1; sell < days; sell++) {
                    long best = cash[trades][sell - 1];
                    for (int buy = 0; buy < sell; buy++) {
                        long earlier = buy == 0 ? 0 : cash[trades - 1][buy - 1];
                        best = Math.max(best, earlier + (long) prices[sell] - prices[buy]);
                    }
                    cash[trades][sell] = best;
                }
            }
            return Math.toIntExact(cash[limit][days - 1]);
        }
    }
}
