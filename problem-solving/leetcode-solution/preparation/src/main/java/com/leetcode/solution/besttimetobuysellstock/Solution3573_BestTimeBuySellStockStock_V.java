package com.leetcode.solution.besttimetobuysellstock;

import java.util.Arrays;

/**
 * LeetCode 3573. Best Time to Buy and Sell Stock V. Maximizes closed profit across bounded long or
 * short transactions on distinct days.
 *
 * <h2>Approach: Rolling DP With Long and Short Positions</h2>
 *
 * <h3>Interview Explanation</h3>
 * <p>
 * I keep three profit states per trade cap: closed cash, an open long, and an open short. Buying
 * reduces cash in the long state, while selling first increases the short balance. To close, I add
 * today's price to a long balance or subtract it from a short balance. I update caps downward, so
 * any new position uses cash that was already closed yesterday. This prevents reusing a day to
 * close and reopen. With a cap limited by the number of disjoint day pairs, the arrays only hold
 * the preceding day.
 * </p>
 *
 * <h3>Intuition</h3>
 * <p>
 * The signs of the opening and closing cash flows encode trade direction, while the trade cap
 * enforces the number of closures.
 * </p>
 *
 * <h3>Algorithm</h3>
 * <ol>
 *   <li>Read {@code firstPrice} and cap {@code limit} at {@code prices.length / 2}.</li>
 *   <li>Start cash at zero and initialize long and short balances to the negative and positive
 *       first price respectively.</li>
 *   <li>For each later day and descending positive cap, update cash from the two possible closes,
 *       then improve both open balances from the lower cap.</li>
 *   <li>Return {@code cash[limit]}.</li>
 * </ol>
 *
 * <h3>Code Walkthrough</h3>
 * <ul>
 *   <li>{@code closedLong = longPosition[trades] + price} and
 *       {@code closedShort = shortPosition[trades] - price} settle the positions.</li>
 *   <li>{@code cash[trades - 1]} is still yesterday's during both opening updates.</li>
 * </ul>
 *
 * <h3>Dry Run</h3>
 * <pre>
 * Input prices = [6,1,2,8], k = 2, limit = 2.
 * Day 0 cash = 0, long/short = -6/6 at both positive caps.
 * Day 1 closing a short makes cash 5 under both caps.
 * Day 2 at cap 2, cash remains 5; open long with prior cap-1 cash, balance 5 - 2 = 3.
 * Day 3 closes that long for 3 + 8 = 11. Output 11.
 * </pre>
 *
 * <h3>Why This Approach Works</h3>
 * <p>
 * The three states exhaust all end-of-day positions. Each transition uses an earlier day, so a
 * trade is closed before a new one opens and each closing stays within the cap.
 * </p>
 *
 * <h3>Complexity Analysis</h3>
 * <ul>
 *   <li><b>Time complexity</b> is O(1 + n(L + 1)) for n days and L = min(k, floor(n/2)). Even with
 *       L = 0 the outer day loop runs.</li>
 *   <li><b>Auxiliary space complexity</b> is O(L + 1) for three rolling arrays.</li>
 * </ul>
 *
 * <h3>Edge Cases</h3>
 * <ul>
 *   <li>A zero cap and nonempty prices yields zero. Empty prices throw on the initial read.</li>
 * </ul>
 *
 * <h3>Advantages</h3>
 * <ul>
 *   <li>Compresses the day-by-day model while maintaining separate long and short balances.</li>
 * </ul>
 *
 * <h3>Limitations and Trade-offs</h3>
 * <ul>
 *   <li>Assumes nonempty prices and a nonnegative cap. The rolling states do not retain the final
 *       trade schedule.</li>
 * </ul>
 *
 * <p><a href="https://leetcode.com/problems/best-time-to-buy-and-sell-stock-v/">LeetCode problem</a></p>
 */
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

    /**
     * Stores closed cash, open long, and open short balances at each trade cap and day.
     *
     * <h2>Approach: Three-State Transaction-by-Day Table</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I lay out the position recurrence in three tables. Each cash cell chooses between the
     * previous cash and closing either previous-day position. Each opening cell chooses between
     * keeping a previous position and opening with the previous day's cash from one lower cap. The
     * explicit row and column coordinates make the sequencing clear and preserve all daily states
     * for inspection. The cost is three tables rather than three rolling arrays.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Every trade must open before closing and a new one may only begin on a later day, so every
     * transition reads the preceding column.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Read the first price and set {@code limit = Math.min(k, days / 2)}.</li>
     *   <li>For each positive cap, initialize the first-day long and short balances, leaving cash
     *       zero.</li>
     *   <li>Fill each day from the previous day's states and the previous row's earlier cash.
     *       Return the last cash at the final cap.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code earlierCash = cash[trades - 1][day - 1]} pays for the opening or receives the
     *       short sale's proceeds.</li>
     *   <li>Cash rows represent at most the cap, so no exact-count feasibility sentinels are needed
     *       for the positive rows.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [6,1,2,8], k = 2.
     * At cap 1, day 0 positions are -6/6 and the cash row ends [0,5,5,7].
     * At cap 2, day 1 cash = 5. Day 2 longPosition = 5 - 2 = 3.
     * Day 3 closes that position, so cash row 2 is [0,5,5,11].
     * Output 11.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each cell takes the best allowed previous action for its position. Reading the preceding
     * column prevents overlapping trades and same-day close/reopen.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n(L + 1)) for n days and L = min(k, floor(n/2)), including
     *       zero-initialized tables.</li>
     *   <li><b>Auxiliary space complexity</b> is O(n(L + 1)).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A zero cap retains only row zero and yields zero for nonempty prices. Empty input fails
     *       before table allocation.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Keeps each trade cap's time history visible without relying on an in-place update
     *       order.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Allocates three full tables, even row zero on the zero-cap path. Requires a nonnegative
     *       transaction cap.</li>
     * </ul>
     */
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

    /**
     * Enumerates the start of the final transaction and chooses long or short through the absolute
     * price change.
     *
     * <h2>Approach: Explicit Final Open/Close Enumeration</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I store only a table of closed profits. To end a trade today, I enumerate earlier opening
     * days and combine the optimal closed profit before opening with the absolute change between
     * the two prices. That change is attainable by taking a long when the price rises and a short
     * when it falls. I also allow today's cash to carry yesterday's result. This makes the
     * scheduling rule explicit, but the repeated search over opening days adds a quadratic factor.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * With both directions permitted, the best trade between any fixed two days earns their
     * absolute price difference.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Reject empty prices and clamp {@code limit} to half the day count.</li>
     *   <li>For every positive cap and {@code close}, initialize the cell with the preceding day's
     *       cash.</li>
     *   <li>For each {@code open < close}, add {@code gain} to the lower-cap cash through
     *       {@code open - 1}, then retain the best candidate.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code open == 0 ? 0 : cash[trades - 1][open - 1]} prevents reusing a closing day to
     *       open another trade.</li>
     *   <li>The difference is widened before {@code Math.abs}, accommodating the full int price
     *       range.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [6,1,2,8], k = 2.
     * Row 1 cash = [0,5,5,7]. Row 2 begins [0,5,5,...].
     * At close 3, opening on day 2 gives earlier cash 5 plus abs(8 - 2) = 6.
     * Output 11.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The last action is either waiting or closing a trade with an enumerated opening date.
     * Combining with the best disjoint prefix gives the optimum for that date.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n(L + 1) + Ln^2) for n days and L = min(k,
     *       floor(n/2)).</li>
     *   <li><b>Auxiliary space complexity</b> is O(n(L + 1)) for the cash table.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input throws {@code ArrayIndexOutOfBoundsException} explicitly. A zero cap on
     *       nonempty input returns zero.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Offers a direct recurrence to compare against the compressed long and short
     *       states.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Repeatedly scans opening dates, even when the cap is nonbinding. Assumes k is
     *       nonnegative.</li>
     * </ul>
     */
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
