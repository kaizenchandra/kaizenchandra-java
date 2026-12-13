package com.leetcode.solution.besttimetobuysellstock;

/**
 * LeetCode 121. Best Time to Buy and Sell Stock. Finds the best profit from at most one purchase
 * and a later sale.
 *
 * <h2>Approach: Forward Scan With a Running Minimum</h2>
 *
 * <h3>Interview Explanation</h3>
 * <p>
 * I treat each price as a potential sale and keep the lowest purchase price I have seen. That is
 * the only prior price I need because every candidate selling today gets the same sale proceeds.
 * The code admits today's price into the minimum before scoring, which can only contribute zero for
 * a same-day candidate. Zero also represents making no trade. I keep the best gain across the scan
 * in constant space.
 * </p>
 *
 * <h3>Intuition</h3>
 * <p>
 * For a fixed sale, a cheaper eligible purchase can only improve its net profit.
 * </p>
 *
 * <h3>Algorithm</h3>
 * <ol>
 *   <li>Initialize {@code best = 0} and {@code minimumPrice = Integer.MAX_VALUE}.</li>
 *   <li>At each price lower the running minimum if needed, then score the spread.</li>
 *   <li>Return {@code Math.toIntExact(best)}.</li>
 * </ol>
 *
 * <h3>Code Walkthrough</h3>
 * <ul>
 *   <li>{@code (long) price - minimumPrice} widens subtraction, and a new minimum produces
 *       zero.</li>
 *   <li>The enhanced loop takes prices in trading-day order.</li>
 * </ul>
 *
 * <h3>Dry Run</h3>
 * <pre>
 * Input [7,2,5,1,6], best = 0, minimumPrice = MAX.
 * At 7,2: keep lowering the minimum, best remains 0.
 * At 5: gain 3. At 1: reset minimum, keep best = 3.
 * At 6: gain 5. Output 5.
 * </pre>
 *
 * <h3>Why This Approach Works</h3>
 * <p>
 * Every positive optimal trade is considered at its sale day with an equal or better purchase.
 * Updating with today's price cannot invent a positive trade.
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
 *   <li>Empty, single-day, and decreasing inputs return zero.</li>
 * </ul>
 *
 * <h3>Advantages</h3>
 * <ul>
 *   <li>No arrays, second pass, or trade enumeration are needed.</li>
 * </ul>
 *
 * <h3>Limitations and Trade-offs</h3>
 * <ul>
 *   <li>Returns profit only. For prices outside the problem's bounds, checked conversion can throw
 *       {@code ArithmeticException}.</li>
 * </ul>
 *
 * <p><a href="https://leetcode.com/problems/best-time-to-buy-and-sell-stock/">LeetCode problem</a></p>
 */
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

    /**
     * Computes the spread of every legal pair of trading days.
     *
     * <h2>Approach: Enumerate Every Buy and Later Sale</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I enumerate each possible buy day, then every strictly later sale day. For each pair I
     * subtract the buy price from the selling price, widen the arithmetic, and keep the best gain.
     * I start at zero because a loss is always worse than skipping the trade. This gives a direct
     * correctness reference with constant working space, and it checks a quadratic number of pairs
     * even if prices are already monotone.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A one-trade schedule is identified by its ordered pair of days.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code best = 0}.</li>
     *   <li>For each eligible {@code buy}, iterate {@code sell} from {@code buy + 1} to the last
     *       day.</li>
     *   <li>Score {@code (long) prices[sell] - prices[buy]} and return the checked maximum.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The inner loop begins at {@code buy + 1}, enforcing distinct chronological days.</li>
     *   <li>No input values are reordered.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [5,1,4], best = 0.
     * buy 0: gains -4 and -1. best stays 0.
     * buy 1: gain 3. Output 3.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The two loops enumerate precisely all legal trades. The initial zero covers the decision to
     * skip them all.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n^2) for n days, with n(n - 1)/2 spreads
     *       evaluated.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Fewer than two days yield zero. A flat or decreasing sequence never improves the
     *       initial best.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Straightforward to compare with optimized scans on small examples.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Repeats purchase and sale comparisons that a prefix minimum eliminates. A result
     *       outside the int range throws.</li>
     * </ul>
     */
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

    /**
     * Evaluates each possible buy price against the best sale seen to its right.
     *
     * <h2>Approach: Backward Scan With a Running Maximum</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I scan the timeline backward so the highest price I have already visited is a feasible later
     * sale. I update that running maximum and subtract the current buy price to get the best
     * candidate spread for this position. Including the current day in the maximum only adds a zero
     * candidate. I track the best result across positions. This is the suffix counterpart of a
     * forward minimum scan, with linear time and constant auxiliary state.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * For any fixed purchase, the best sale uses the highest price at or after that day, and only a
     * later day can yield a positive spread.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Set {@code maximumPrice} to {@code Integer.MIN_VALUE} and {@code best} to zero.</li>
     *   <li>Scan {@code day} from the last index down to zero, updating the maximum before
     *       scoring.</li>
     *   <li>Return the checked maximum of all gains.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code (long) maximumPrice - prices[day]} avoids overflow in the subtraction.</li>
     *   <li>{@code maximumPrice} is one suffix aggregate, with no suffix array.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [4,1,5,2], max = MIN, best = 0.
     * day 3 makes maximumPrice 2, best 0.
     * day 2 makes maximumPrice 5, best 0.
     * day 1 yields 5 - 1 = 4; day 0 yields 5 - 4 = 1.
     * Output 4.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The suffix maximum dominates any other feasible selling price for each buy. All buy positions
     * are checked, and zero covers making no trade.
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
     *   <li>Empty and single-day inputs yield zero. A new suffix maximum scores zero on that
     *       iteration.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Pairs naturally with suffix-oriented DP and requires only one pass.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Requires traversing backward and returns no dates. The checked result can exceed int
     *       capacity on generalized inputs.</li>
     * </ul>
     */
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

    /**
     * Finds the best one-trade spread as the largest nonnegative sum of consecutive daily changes.
     *
     * <h2>Approach: Kadane's Algorithm on Adjacent Price Changes</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I convert the buy-to-sell gain into the sum of daily changes between those dates, without
     * storing a new array. On each day I can extend the best run of changes ending yesterday or
     * reset to zero when that extension is harmful. A separate maximum records the highest run
     * total seen. Zero expresses the option to skip a trade. This is Kadane's algorithm applied to
     * prices and still uses a single pass.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Adjacent price differences telescope to the later sale price minus the earlier buy price.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code endingToday = best = 0}.</li>
     *   <li>Start at day one and compute the signed difference from yesterday as a long.</li>
     *   <li>Set {@code endingToday = Math.max(0, endingToday + change)}, update {@code best}, and
     *       narrow at return.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code change} is the gain from holding across one day boundary.</li>
     *   <li>A reset to zero leaves the next day free to begin another candidate run.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [5,2,4,3,7].
     * Initially endingToday = best = 0.
     * Changes -3,2,-1,4 produce endingToday 0,2,1,5.
     * Best progresses 0,2,2,5. Output 5.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every nonempty contiguous change run corresponds to a legal buy/sell pair. The recurrence
     * keeps the best eligible run at each endpoint and a zero alternative.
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
     *   <li>Fewer than two days yield zero without computing a difference.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Connects the trading formulation to maximum subarray without allocating a difference
     *       array.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Computes consecutive differences even on decreasing input. An out-of-int-range optimum
     *       throws.</li>
     * </ul>
     */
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
