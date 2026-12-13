package com.leetcode.solution.besttimetobuysellstock;

import java.util.Arrays;

/**
 * LeetCode 188. Best Time to Buy and Sell Stock IV. Maximizes profit using at most the supplied
 * number of non-overlapping buy-and-sell transactions.
 *
 * <p><a href="https://leetcode.com/problems/best-time-to-buy-and-sell-stock-iv/">LeetCode problem</a></p>
 */
public class Solution0188_BestTimeToBuySellStock_IV {

    /**
     * Maximizes closed profit for at most k trades using arrays of cash and holding states.
     *
     * <h2>Approach: Rolling DP Across Transaction Limits</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I maintain the best cash and holding balance for each allowed number of transactions. Selling
     * uses the holding from yesterday under the same cap. Buying uses yesterday's cash with one
     * fewer allowed trade. I update caps from high to low so that lower cash state is still from
     * yesterday. If k is large enough to cover the maximum possible number of useful trades, I skip
     * the DP and sum positive daily gains. Otherwise this uses time proportional to days times k
     * and storage proportional to k.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Only preceding-day balances are needed, and descending cap order preserves them within the
     * current iteration.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return zero for no days or zero trades. Delegate to unlimited profit when
     *       {@code k >= days / 2}.</li>
     *   <li>Initialize {@code cash} to zero and every {@code holding} slot to the negative first
     *       price.</li>
     *   <li>Scan later days and update {@code cash[trades]} then {@code holding[trades]} for
     *       descending positive caps.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code holding[trades] + price} closes the previously open trade.</li>
     *   <li>{@code cash[trades - 1] - price} opens a trade while reserving capacity for its
     *       eventual sale.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input k = 1, prices = [3,1,5,2], days / 2 = 2.
     * Initial cash[1]/holding[1] = 0/-3, cash[0] = 0.
     * Price 1 gives 0/-1; price 5 gives 4/-1; price 2 keeps 4/-1.
     * Output 4.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each transition chooses a legal action or waiting, with same-day updated states excluded. If
     * the cap cannot bind, all profitable rising runs fit within it.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(nk) for n days on the capped path, O(n) on the unlimited
     *       path, and O(1) on the zero-limit or empty-input path.</li>
     *   <li><b>Auxiliary space complexity</b> is O(k) capped, O(1) otherwise.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>One day and a nonnegative cap produce zero. The approach assumes nonnegative k.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Compresses the transaction table and avoids allocating it when the cap is effectively
     *       unlimited.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Descending order is essential to preserve prior-day dependencies. The profit is
     *       returned through checked int conversion.</li>
     * </ul>
     */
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

    /**
     * Computes the best closed profit per day and trade cap, without re-enumerating buy dates.
     *
     * <h2>Approach: Transaction-by-Day DP With a Running Purchase Balance</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I keep a table whose row is a trade limit and whose column is the ending day. To sell today I
     * need the best prior purchase financed by one fewer allowed transaction. I maintain the best
     * of those balances as I move along the row. The cell chooses between selling and carrying
     * yesterday's closed profit forward. When k cannot bind, the code uses the unlimited greedy
     * method. This makes the recurrence easier to trace than rolled arrays, with more storage on
     * the capped path.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * For a fixed sale day, all earlier purchases add the same sale price, so one maximum purchase
     * balance summarizes them.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Handle zero days or zero trades and check the unlimited shortcut.</li>
     *   <li>Allocate {@code cash[k + 1][days]}. Initialize each row's {@code bestBuyBalance} to the
     *       negative first price.</li>
     *   <li>For each later day, score a sale then incorporate a purchase financed by
     *       {@code cash[trades - 1][day - 1]}.</li>
     *   <li>Return the last cell in row k.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>Row zero and day-zero cash stay at zero.</li>
     *   <li>Updating {@code bestBuyBalance} after scoring ensures the selected buy day precedes the
     *       sale day.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input k = 1 and prices [3,1,5,2]. Balance starts at -3.
     * day 1: cash 0, update balance to -1.
     * day 2: cash becomes 4. day 3: carry 4 forward.
     * Row 1 = [0,0,4,4]. Output 4.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The maximum purchase balance represents all legal buys so far. A schedule that ends before
     * today is covered by the carry, and a schedule whose last sale is today is covered by the best
     * purchase.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(nk) capped for n days, O(n) when k is nonbinding, and O(1)
     *       for no work.</li>
     *   <li><b>Auxiliary space complexity</b> is O(nk) capped and O(1) on the greedy shortcut.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>The zero-trade row is never updated. An empty price array returns before
     *       allocation.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Makes trade cap and day dependencies directly visible in the table.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Stores all prior cells on the capped path, while rolling DP uses O(k). Assumes a
     *       nonnegative cap and an int-representable result.</li>
     * </ul>
     */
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

    /**
     * Evaluates every feasible purchase before each candidate final sale.
     *
     * <h2>Approach: Tabulation With Explicit Final Buy Enumeration</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I fill a table of best closed profits by transaction cap and ending day. In each cell I can
     * keep the previous day's result or finish a trade today. For the latter I enumerate all
     * earlier buy days and add each spread to the optimal earlier profit from before that buy. This
     * follows the scheduling recurrence directly and avoids same-day overlap. The quadratic day
     * loop makes it a useful baseline rather than the fastest capped solution.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Fixing the last trade separates all previous trades into the prefix that ends strictly before
     * its purchase.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return zero for no days or a zero cap. Set {@code limit = Math.min(k, days / 2)}.</li>
     *   <li>For each positive {@code trades} and {@code sell}, initialize {@code best} with the
     *       preceding cell in the row.</li>
     *   <li>Try each {@code buy < sell}, combine its spread with the earlier row through
     *       {@code buy - 1}, and store the maximum.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code buy == 0 ? 0 : cash[trades - 1][buy - 1]} handles the empty prefix before the
     *       first day.</li>
     *   <li>The capped table always allocates on nonempty input and positive k, even if k is
     *       nonbinding.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input k = 1, prices = [3,1,5,2], limit = 1.
     * At sell 1, spread -2 loses to carrying 0.
     * At sell 2, compare gains 2 and 4. Store 4.
     * At sell 3, all candidate gains lose to 4. Output 4.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * For each cell the carry handles schedules with no sale today. The buy loop exhausts all
     * schedules that sell today while respecting capacity and chronological order.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(1 + n(L + 1) + Ln^2) for n days and L = min(k, floor(n/2)),
     *       with an O(1) early return for empty input or zero k.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1 + n(L + 1)) on the table path.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>L can be zero on a one-day input, leaving only the zero cap row.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Shows the exact inner maximum that the running-purchase optimization removes.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Repeats earlier buy scans and lacks the unlimited-case shortcut. Assumes nonnegative k
     *       and returns a checked int.</li>
     * </ul>
     */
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
