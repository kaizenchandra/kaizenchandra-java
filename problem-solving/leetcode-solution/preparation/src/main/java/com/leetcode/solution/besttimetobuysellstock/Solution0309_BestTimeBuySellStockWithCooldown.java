package com.leetcode.solution.besttimetobuysellstock;

/**
 * LeetCode 309. Best Time to Buy and Sell Stock with Cooldown. Maximizes profit with a full
 * cooldown day after each sale before buying again.
 *
 * <p><a href="https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-cooldown/">LeetCode problem</a></p>
 */
public class Solution0309_BestTimeBuySellStockWithCooldown {

    /**
     * Uses the cash from two days earlier when considering a new purchase.
     *
     * <h2>Approach: Rolling Cash and Holding With a Two-Day Lag</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I track the best closed profit and best balance while holding a share. A sale can use
     * yesterday's holding, but a purchase cannot use yesterday's cash because that cash could
     * include a sale from the cooldown day. I carry the cash from two days earlier separately when
     * considering a purchase. After both transitions I shift the cash values forward. This enforces
     * the cooldown in a single pass with constant working state.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * At day d, closing uses the previous day's holding, while opening may only build on a sale
     * completed by day d minus two.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return zero for empty input. Set {@code cash} and {@code cashTwoDaysAgo} to zero, and
     *       {@code holding} to the negative first price.</li>
     *   <li>Each day compute {@code nextCash} from prior cash or a sale, then improve
     *       {@code holding} with {@code cashTwoDaysAgo - price}.</li>
     *   <li>Shift the cash history and return the best closed balance.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The separate {@code nextCash} keeps both past cash values available until transitions
     *       finish.</li>
     *   <li>The initial lag of zero represents the days before the first possible sale.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [1,2,3,0,2]. Columns show cash/holding after the day.
     * Day 0: 0/-1. Day 1: 1/-1. Day 2: 2/-1.
     * Day 3: 2/1 using day 1 cash. Day 4: 3/1.
     * Output 3.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The two values maximize over holding, selling, buying legally, and waiting. The lag prevents
     * the only transition forbidden by the one-day cooldown.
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
     *   <li>A single day permits no sale. A zero price can be used to open a legal trade
     *       cheaply.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Represents the cooldown without an explicit per-day cooldown state or arrays.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The lag is fixed to a one-day cooldown. The closed balance can exceed int capacity on
     *       generalized prices and is narrowed with a check.</li>
     * </ul>
     */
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

    /**
     * Stores the best cash and holding on each day, looking back two days when buying.
     *
     * <h2>Approach: Day-Indexed DP With Cooldown-Eligible Cash</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I store two arrays so each cell represents a clear end-of-day decision. For holding today, I
     * either carry the previous holding or buy using cash available before yesterday. For cash
     * today, I either wait or sell a share already held yesterday. I keep separate arrays because
     * the inputs to the two updates come from different days. The final cash entry is the answer.
     * This is linear in days and makes the cooldown dependency explicit.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A purchase funded by cash at day d minus two leaves day d minus one free as the required
     * cooldown.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return zero for empty prices, allocate {@code cash} and {@code holding}, and initialize
     *       {@code holding[0]} from the first price.</li>
     *   <li>For each later day compute {@code available} from two days back or zero for day
     *       one.</li>
     *   <li>Fill {@code holding[day]} using available cash and {@code cash[day]} using yesterday's
     *       holding, each allowing a carry.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code day < 2 ? 0 : cash[day - 2]} handles the initial boundary.</li>
     *   <li>The two transitions read distinct already filled columns, so computing today's holding
     *       first is safe.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [1,2,3,0,2]. Start cash[0] = 0, holding[0] = -1.
     * After days 1 and 2, cash is [0,1,2,...].
     * Day 3 uses cash[1] = 1 to set holding[3] = 1.
     * Day 4 sells using holding[3]; cash[4] = 3. Output 3.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The recurrence lists the possible final actions for each state with the correct previous-day
     * or two-day dependency. Induction gives the optimal closed result.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n) for n days.</li>
     *   <li><b>Auxiliary space complexity</b> is O(n) for the two arrays.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input returns before allocation. A single day leaves the first cash cell at
     *       zero.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Keeps daily states visible for an interview trace and easier to inspect than scalar
     *       overwrites.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Older table cells are retained after their final use. Rolling DP uses constant space.
     *       An out-of-range int result throws.</li>
     * </ul>
     */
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

    /**
     * Compares each possible final purchase before every sale, respecting the cooldown in the
     * earlier prefix.
     *
     * <h2>Approach: Tabulation by Enumerating the Last Buy</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I keep one cash value per day, meaning the best profit with no open share. For a candidate
     * sell date, I can keep yesterday's result or choose any earlier buy. If I buy on day b, the
     * earlier schedule must have finished by b minus two. I add that earlier profit to the
     * buy-to-sell gain and take the best. This directly enumerates legal last trades and is a clear
     * derivation of the faster holding-state recurrence.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Once the last purchase and sale are fixed, all earlier trades fit independently into the
     * prefix ending two days before that purchase.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return zero for empty input. For each {@code sell}, start {@code best} from yesterday's
     *       cash.</li>
     *   <li>Try each {@code buy} before {@code sell}. Add the spread to {@code cash[buy - 2]} or
     *       zero if that prefix is empty.</li>
     *   <li>Write {@code cash[sell]} and return the checked final entry.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code buy < 2 ? 0 : cash[buy - 2]} encodes the cooldown.</li>
     *   <li>A nonprofitable sale can always lose to the carry value.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [1,2,3,0,2], cash initially all zero.
     * sell 1 gives 1. sell 2 gives 2. sell 3 carries 2.
     * sell 4, buy 3 combines cash[1] = 1 with 2 - 0 = 2.
     * cash becomes [0,1,2,2,3]. Output 3.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every optimal schedule either omits a sale today or has a final trade with one of the
     * enumerated buys. The earlier cash value enforces the required gap.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n^2) for n days on nontrivial inputs.</li>
     *   <li><b>Auxiliary space complexity</b> is O(n) for closed profit by day.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A single price leaves cash at zero. Unprofitable ranges can leave the entire table at
     *       zero.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Makes the buy eligibility boundary explicit and needs only one kind of DP cell.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Re-evaluates earlier buys for each sale. Holding-state DP avoids this repeated work.
     *       Checked int conversion can throw.</li>
     * </ul>
     */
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
