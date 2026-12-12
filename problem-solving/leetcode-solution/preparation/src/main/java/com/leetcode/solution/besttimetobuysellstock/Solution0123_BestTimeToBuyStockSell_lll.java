package com.leetcode.solution.besttimetobuysellstock;

/** Best Time to Buy and Sell Stock III. At most two trades are allowed. */
public class Solution0123_BestTimeToBuyStockSell_lll {

    /** Updates four buy and sell states in O(n) time and O(1) space. */
    public record Solution() {
        public int maxProfit(int[] prices) {
            if (prices.length == 0) {
                return 0;
            }

            long firstBuy = -(long) prices[0];
            long firstSell = 0;
            long secondBuy = firstBuy;
            long secondSell = 0;
            for (int day = 1; day < prices.length; day++) {
                long price = prices[day];
                secondSell = Math.max(secondSell, secondBuy + price);
                secondBuy = Math.max(secondBuy, firstSell - price);
                firstSell = Math.max(firstSell, firstBuy + price);
                firstBuy = Math.max(firstBuy, -price);
            }
            return Math.toIntExact(secondSell);
        }
    }

    /** Splits the timeline into two single-trade ranges in O(n) time and O(n) space. */
    public record PrefixSuffix() {
        public int maxProfit(int[] prices) {
            int days = prices.length;
            if (days < 2) {
                return 0;
            }

            long[] prefixProfit = new long[days];
            int minimumPrice = prices[0];
            for (int day = 1; day < days; day++) {
                prefixProfit[day] = Math.max(prefixProfit[day - 1], (long) prices[day] - minimumPrice);
                minimumPrice = Math.min(minimumPrice, prices[day]);
            }

            int maximumPrice = prices[days - 1];
            long suffixProfit = 0;
            long best = prefixProfit[days - 1];
            for (int day = days - 2; day >= 0; day--) {
                suffixProfit = Math.max(suffixProfit, (long) maximumPrice - prices[day]);
                maximumPrice = Math.max(maximumPrice, prices[day]);
                long earlierProfit = day == 0 ? 0 : prefixProfit[day - 1];
                best = Math.max(best, earlierProfit + suffixProfit);
            }
            return Math.toIntExact(best);
        }
    }

    /** Uses the transaction-by-day table with a limit of two in O(n) time and O(n) space. */
    public record Tabulation() {
        public int maxProfit(int[] prices) {
            return new Solution0188_BestTimeToBuySellStock_IV.Tabulation().maxProfit(2, prices);
        }
    }
}
