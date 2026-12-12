package com.leetcode.solution.besttimetobuysellstock;

/** Best Time to Buy and Sell Stock II. Any number of non-overlapping trades is allowed. */
public class Solution0122_BestTimeToBuySellStock_ll {

    /** Sums all positive daily price changes in O(n) time and O(1) space. */
    public int maxProfit(int[] prices) {
        return unlimitedProfit(prices);
    }

    static int unlimitedProfit(int[] prices) {
        long profit = 0;
        for (int day = 1; day < prices.length; day++) {
            profit += Math.max(0, (long) prices[day] - prices[day - 1]);
        }
        return Math.toIntExact(profit);
    }

    /** Trades from each valley to the next peak in O(n) time and O(1) space. */
    public record PeakValley() {
        public int maxProfit(int[] prices) {
            long profit = 0;
            int day = 0;
            int lastDay = prices.length - 1;
            while (day < lastDay) {
                while (day < lastDay && prices[day] >= prices[day + 1]) {
                    day++;
                }
                int buyPrice = prices[day];
                while (day < lastDay && prices[day] <= prices[day + 1]) {
                    day++;
                }
                profit += (long) prices[day] - buyPrice;
            }
            return Math.toIntExact(profit);
        }
    }

    /** Tracks cash and the value of an open position in O(n) time and O(1) space. */
    public record DynamicProgramming() {
        public int maxProfit(int[] prices) {
            if (prices.length == 0) {
                return 0;
            }

            long cash = 0;
            long holding = -(long) prices[0];
            for (int day = 1; day < prices.length; day++) {
                long price = prices[day];
                long nextCash = Math.max(cash, holding + price);
                holding = Math.max(holding, cash - price);
                cash = nextCash;
            }
            return Math.toIntExact(cash);
        }
    }
}
