package com.leetcode.solution.besttimetobuysellstock;

import java.util.Arrays;

/** Best Time to Buy and Sell Stock V. Long and short trades use separate opening and closing days. */
public class Solution3573_BestTimeBuySellStockStock_V {

    /** Rolls cash and both open positions in O(n * k) time and O(k) space. */
    public long maximumProfit(int[] prices, int k) {
        long firstPrice = prices[0];
        int limit = Math.min(k, prices.length / 2);
        long[] cash = new long[limit + 1];
        long[] longPosition = new long[limit + 1];
        long[] shortPosition = new long[limit + 1];
        Arrays.fill(longPosition, -firstPrice);
        Arrays.fill(shortPosition, firstPrice);

        for (int day = 1; day < prices.length; day++) {
            long price = prices[day];
            // Descending order keeps every transition on the previous day's balances.
            for (int trades = limit; trades > 0; trades--) {
                long closedLong = longPosition[trades] + price;
                long closedShort = shortPosition[trades] - price;
                cash[trades] = Math.max(cash[trades], Math.max(closedLong, closedShort));
                longPosition[trades] = Math.max(longPosition[trades], cash[trades - 1] - price);
                shortPosition[trades] = Math.max(shortPosition[trades], cash[trades - 1] + price);
            }
        }
        return cash[limit];
    }

    /** Stores the three states for each transaction count and day in O(n * k) time and space. */
    public record Tabulation() {
        public long maximumProfit(int[] prices, int k) {
            long firstPrice = prices[0];
            int days = prices.length;
            int limit = Math.min(k, days / 2);
            long[][] cash = new long[limit + 1][days];
            long[][] longPosition = new long[limit + 1][days];
            long[][] shortPosition = new long[limit + 1][days];

            for (int trades = 1; trades <= limit; trades++) {
                longPosition[trades][0] = -firstPrice;
                shortPosition[trades][0] = firstPrice;
                for (int day = 1; day < days; day++) {
                    long price = prices[day];
                    long closedLong = longPosition[trades][day - 1] + price;
                    long closedShort = shortPosition[trades][day - 1] - price;
                    cash[trades][day] = Math.max(cash[trades][day - 1], Math.max(closedLong, closedShort));

                    long earlierCash = cash[trades - 1][day - 1];
                    longPosition[trades][day] = Math.max(longPosition[trades][day - 1], earlierCash - price);
                    shortPosition[trades][day] = Math.max(shortPosition[trades][day - 1], earlierCash + price);
                }
            }
            return cash[limit][days - 1];
        }
    }

    /** Enumerates the final opening day in O(k * n^2) time and O(k * n) space. */
    public record EnumerateOpeningDays() {
        public long maximumProfit(int[] prices, int k) {
            int days = prices.length;
            if (days == 0) {
                throw new ArrayIndexOutOfBoundsException(0);
            }

            int limit = Math.min(k, days / 2);
            long[][] cash = new long[limit + 1][days];
            for (int trades = 1; trades <= limit; trades++) {
                for (int close = 1; close < days; close++) {
                    long best = cash[trades][close - 1];
                    for (int open = 0; open < close; open++) {
                        long earlier = open == 0 ? 0 : cash[trades - 1][open - 1];
                        long gain = Math.abs((long) prices[close] - prices[open]);
                        best = Math.max(best, earlier + gain);
                    }
                    cash[trades][close] = best;
                }
            }
            return cash[limit][days - 1];
        }
    }
}
