package com.leetcode.solution.besttimetobuysellstock;

/**
 * LeetCode 123. Best Time to Buy and Sell Stock III. Maximizes profit using at most two
 * non-overlapping buy-and-sell transactions.
 *
 * <p><a href="https://leetcode.com/problems/best-time-to-buy-and-sell-stock-iii/">LeetCode problem</a></p>
 */
public class Solution0123_BestTimeToBuyStockSell_lll {

    /**
     * Tracks the best balances for opening and closing up to two long transactions.
     *
     * <h2>Approach: Four Rolling States for Two Trades</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I maintain one pair of balances for a first trade and one pair for a second. Each sell can
     * keep the old closed profit or close yesterday's holding. Each buy can keep the old holding or
     * spend today's price using the previous stage's cash. I update the stages backward so
     * earlier-stage values still refer to yesterday when needed. Returning the second sell balance
     * covers zero, one, or two trades because all the limits are at most. It takes one pass and
     * constant space.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * At most two trades require only two cash states and two holding states, with dependencies on
     * the previous day.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return zero for no prices. Initialize buy balances to the negative first price and sell
     *       balances to zero.</li>
     *   <li>For every later price update {@code secondSell}, {@code secondBuy}, {@code firstSell},
     *       and {@code firstBuy} in that order.</li>
     *   <li>Return the checked {@code secondSell}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code secondBuy} can use past {@code firstSell} proceeds. Its initial value also
     *       allows a first-ever purchase under the two-trade budget.</li>
     *   <li>Each sell transition uses the corresponding holding before it is updated that day.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [3,6,1,5], tuple is firstBuy, firstSell, secondBuy, secondSell.
     * Day 0 (-3,0,-3,0).
     * Day 1 (-3,3,-3,3). Day 2 (-1,3,2,3).
     * Day 3 (-1,4,2,7). Output 7.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each state takes the maximum of doing nothing and making its one allowed action from a
     * previous-day state. Strict sequencing prevents overlapping transactions.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n) for n days.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Single-day or decreasing prices yield zero. Earlier gains can fund a later holding
     *       without increasing closed profit until sale.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses scalar state instead of arrays for the fixed trade cap.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The four states are tied to two trades. The generalized k-trade implementation scales
     *       its state arrays with the cap. Checked narrowing can throw.</li>
     * </ul>
     */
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

    /**
     * Combines the best trade to the left of each split with the best trade on its right.
     *
     * <h2>Approach: Split the Timeline Into Two Single-Trade Ranges</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I use a prefix array of best single-trade profits. I fill it using a running minimum purchase
     * price, then scan backward to track the best trade in the suffix using a running maximum sale
     * price. At each split I add the prefix result ending strictly before the current day to the
     * suffix result starting there. A pair of legal trades must admit one of these splits, and each
     * side can choose to skip trading. This takes linear time and one linear array.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The two transactions occupy separate time ranges, so a split decouples their optimization.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return zero for fewer than two days. Build {@code prefixProfit} from the running
     *       {@code minimumPrice}.</li>
     *   <li>Start the reverse pass with the last price as {@code maximumPrice} and zero
     *       {@code suffixProfit}.</li>
     *   <li>At each {@code day}, update the suffix optimum and add {@code earlierProfit} from day
     *       minus one, or zero at day zero.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The forward score happens before updating the minimum, and the backward score before
     *       updating the maximum. These use strictly earlier buys or later sells.</li>
     *   <li>{@code best} initially covers taking just the prefix optimum over the entire
     *       timeline.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [3,6,1,5], prefixProfit = [0,3,3,4].
     * Backwards from day 2, suffixProfit = 4 and earlierProfit = 3, best = 7.
     * Days 1 and 0 preserve best = 7.
     * Output 7.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * A split strictly between the two trades captures both in distinct subproblems. For fee-free
     * trades, a shared sale/buy day can also be represented as one trade of the same gain.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n) for n days.</li>
     *   <li><b>Auxiliary space complexity</b> is O(n) for prefix profits; the suffix state uses
     *       O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Short inputs return zero. If only one trade is profitable, one side may contribute
     *       zero.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>The split formulation makes independence and sequencing explicit.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Stores one value per day, while the four-state variant uses constant space. Checked int
     *       conversion bounds the return range.</li>
     * </ul>
     */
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

    /**
     * Uses the Stock IV tabulation implementation with a fixed transaction cap.
     *
     * <h2>Approach: Delegated Transaction-by-Day Table With a Cap of Two</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I reuse the general transaction-by-day recurrence with a cap of two. The delegate fills a
     * cash row for each allowed number of trades, merging yesterday's result with the best sale
     * available today. It keeps the best purchase balance while advancing through each row. For at
     * most five days, the cap of two cannot restrict a profitable schedule, so the delegate can use
     * the unlimited calculation on those inputs. This exposes the general recurrence with the
     * storage cost of a day table when the cap binds.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Stock III is Stock IV with a fixed trade limit; forwarding the prices and cap preserves the
     * feasible schedules.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Call {@link Solution0188_BestTimeToBuySellStock_IV.Tabulation} with {@code k = 2}.</li>
     *   <li>The delegate returns early for no days or uses unlimited profit when
     *       {@code k >= days / 2}.</li>
     *   <li>Otherwise it fills the two cash rows and returns their final optimum.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>This record owns no table. In the delegate, {@code bestBuyBalance} retains the best
     *       eligible purchase funded by the earlier row.</li>
     *   <li>{@code cash[2][days - 1]} is the maximum closed profit for at most two trades when the
     *       table is used.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [3,6,1,5,2,4], days = 6, cap = 2.
     * The cap requires the table. Row 0 is all zero.
     * cash row 1 becomes [0,3,3,4,4,4].
     * cash row 2 becomes [0,3,3,7,7,7].
     * Output 7.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The delegate chooses each day's optimum from waiting and selling a previously purchased
     * share. The row limit covers zero through two completed trades.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(1 + n) for n days because the number of rows is fixed.</li>
     *   <li><b>Auxiliary space complexity</b> is O(n) on the table path and O(1) on the greedy
     *       path.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input returns zero. At four or five days, the delegate's greedy path is
     *       sufficient.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Shares one general tabulation recurrence and its shortcut across both capped
     *       problems.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The table path retains day-by-day profits that the four-state implementation
     *       compresses. The delegate uses checked narrowing.</li>
     * </ul>
     */
    public record Tabulation() {
        public int maxProfit(int[] prices) {
            return new Solution0188_BestTimeToBuySellStock_IV.Tabulation().maxProfit(2, prices);
        }
    }
}
