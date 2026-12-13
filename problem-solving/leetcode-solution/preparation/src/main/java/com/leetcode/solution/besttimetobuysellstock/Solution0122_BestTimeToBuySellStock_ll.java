package com.leetcode.solution.besttimetobuysellstock;

/**
 * LeetCode 122. Best Time to Buy and Sell Stock II. Returns the maximum profit from any
 * number of trades while holding at most one share at a time.
 *
 * <h2>Approach: Greedy Sum of Positive Daily Gains</h2>
 *
 * <h3>Interview Explanation</h3>
 * <p>
 * I look at the gain from holding across each pair of adjacent days. With no cap, fee, or cooldown,
 * I can collect every positive movement and skip negative ones. On a run of increases, buying once
 * at the start and selling once at the end gives the same gain as summing the daily increases. I
 * compute those changes in one pass with no trade list and return the total checked as an int.
 * </p>
 *
 * <h3>Intuition</h3>
 * <p>
 * Any trade telescopes into adjacent changes, and the positive changes bound what any
 * non-overlapping schedule can earn.
 * </p>
 *
 * <h3>Algorithm</h3>
 * <ol>
 *   <li>Delegate from {@code maxProfit} to {@code unlimitedProfit}.</li>
 *   <li>Start {@code profit = 0} and visit every adjacent pair in chronological order.</li>
 *   <li>Add {@code Math.max(0, (long) prices[day] - prices[day - 1])}, then narrow the final
 *       sum.</li>
 * </ol>
 *
 * <h3>Code Walkthrough</h3>
 * <ul>
 *   <li>{@code unlimitedProfit} is also the large-cap shortcut used by Stock IV.</li>
 *   <li>Widen before subtraction so each daily gain is represented exactly.</li>
 * </ul>
 *
 * <h3>Dry Run</h3>
 * <pre>
 * Input [4,1,3,3,2,5], profit = 0.
 * Daily changes -3,+2,0,-1,+3 add 0,2,0,0,3.
 * Output 5.
 * </pre>
 *
 * <h3>Why This Approach Works</h3>
 * <p>
 * Holding across increasing runs realizes the sum of positives. Any other legal schedule uses a
 * subset of adjacent changes and can never exceed that sum.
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
 *   <li>Empty, single-day, flat, or decreasing input yields zero.</li>
 * </ul>
 *
 * <h3>Advantages</h3>
 * <ul>
 *   <li>A single pass captures the optimum without reconstructing trades.</li>
 * </ul>
 *
 * <h3>Limitations and Trade-offs</h3>
 * <ul>
 *   <li>A binding cap, fee, or cooldown would change the optimization. The long total must fit in
 *       the int return type.</li>
 * </ul>
 *
 * <p><a href="https://leetcode.com/problems/best-time-to-buy-and-sell-stock-ii/">LeetCode problem</a></p>
 */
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

    /**
     * Accumulates profits on successive nondecreasing runs after locating their valleys.
     *
     * <h2>Approach: Greedy Valley-to-Peak Runs</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I skip decreasing or flat steps until I reach a valley. I record that price, then walk
     * forward through increasing or flat steps until a drop marks the peak. I add the
     * peak-minus-valley spread and repeat from the current day. This makes each greedy gain
     * correspond to an explicit buy and sale conceptually. The scan is linear because both loops
     * share a single cursor that never moves backward.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * One trade can capture the entire increase of a nondecreasing run, and skipping declines
     * avoids losing profit between such runs.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start at {@code day = 0} with {@code profit = 0}.</li>
     *   <li>While a later day exists, scan nonincreasing steps, save {@code buyPrice}, then scan
     *       nondecreasing steps.</li>
     *   <li>Add the difference between the ending price and the valley price.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code lastDay} guards both {@code day + 1} accesses.</li>
     *   <li>Equality in the two scans lets flat stretches attach to either neighboring run without
     *       changing gains.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [4,1,3,3,2,5], day = 0.
     * Skip to day 1 at price 1, climb to day 3 at price 3. gain = 2.
     * Skip to day 4 at price 2, climb to day 5 at price 5. gain = 3.
     * Output 5.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each gain equals the sum of positive movements in its climbing run. Together the runs account
     * for all positive steps, the achievable upper bound.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n) for n days since the cursor advances across every
     *       gap at most once.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A final descent reaches the last day and contributes zero. Empty input never accesses a
     *       price.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Valleys and peaks give an explicit interpretation of where gains arise.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Has more loop control than summing positive deltas and still returns profit only. A
     *       large total may fail checked narrowing.</li>
     * </ul>
     */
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

    /**
     * Tracks the best balance with and without one share at the end of each day.
     *
     * <h2>Approach: Rolling Cash and Holding States</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I keep two states, cash when I hold nothing and holding when I own one share. The new cash is
     * the better of doing nothing and selling yesterday's holding. The new holding is the better of
     * retaining it and buying with yesterday's cash. I compute next cash separately so today's sale
     * cannot fund today's buy through the update order. The final result is the best closed
     * balance. This is linear with constant working space and exposes the recurrence used by
     * constrained stock variants.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Future opportunities depend on whether a share is held and the best balance in that state,
     * independent of the earlier trade sequence.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return zero for empty prices. Initialize {@code cash = 0} and
     *       {@code holding = -(long) prices[0]}.</li>
     *   <li>For each later price compute {@code nextCash}, update {@code holding} with the old
     *       cash, then commit {@code cash}.</li>
     *   <li>Return {@code Math.toIntExact(cash)}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code holding + price} closes a share, and {@code cash - price} opens one.</li>
     *   <li>The temporary {@code nextCash} separates prior-day balances from current-day
     *       values.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [3,1,4,2,5].
     * Day 0 cash/holding = 0/-3.
     * Day 1 gives 0/-1; day 2 gives 3/-1.
     * Day 3 gives 3/1 by reinvesting old cash; day 4 gives 6/1.
     * Output 6.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Taking the best legal predecessor in each state preserves the optimal balance by induction.
     * Same-day sell and rebuy at one price add no advantage, so these transitions suffice.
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
     *   <li>Single-day input leaves cash zero. Empty input returns before reading a price.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>State transitions provide a basis for transaction bounds and cooldown constraints.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Uses more state than the greedy delta sum for the unlimited case. A large closed
     *       balance throws on conversion.</li>
     * </ul>
     */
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
