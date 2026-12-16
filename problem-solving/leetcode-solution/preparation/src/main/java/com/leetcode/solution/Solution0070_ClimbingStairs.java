package com.leetcode.solution;

import java.util.HashMap;
import java.util.Map;

/**
 * LeetCode 70. Given a staircase with {@code n} steps, where {@code 1 <= n <= 45},
 * return the number of distinct ways to reach the top by taking one or two steps at a time.
 */
public class Solution0070_ClimbingStairs {

    /**
     * Counts arrangements using only the two latest states.
     *
     * <h2>Approach</h2>
     * <p>Bottom-up dynamic programming with rolling variables.</p>
     * <h3>Interview Explanation</h3>
     * <p>The final move comes from one or two steps below the destination. The two sets of
     * paths are disjoint, so I add their counts. Each new count needs only the previous two.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Use counts 1 and 2 for the first two steps.</li>
     *   <li>For each later step, add the two counts and shift the rolling variables.</li>
     *   <li>Return the most recent count.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * n = 5. Start with (1,2).
     * The rolling pairs become (2,3), (3,5), and (5,8). Return 8.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) time and O(1) auxiliary space.</p>
     */
    public record Solution() {
        public int climbStairs(int n) {
            if (n <= 2) {
                return n;
            }

            int twoStepsBack = 1;
            int oneStepBack = 2;
            for (int step = 3; step <= n; step++) {
                int ways = oneStepBack + twoStepsBack;
                twoStepsBack = oneStepBack;
                oneStepBack = ways;
            }
            return oneStepBack;
        }
    }

    /**
     * Computes the Fibonacci term that equals the staircase count.
     *
     * <h2>Approach</h2>
     * <p>Fibonacci fast doubling.</p>
     * <h3>Interview Explanation</h3>
     * <p>The count for n stairs equals Fibonacci term {@code F(n + 1)} with
     * {@code F(0) = 0} and {@code F(1) = 1}. From a consecutive pair at index k,
     * the doubling identities yield the pair at index 2k in constant time.
     * I halve the requested index on each recursive call.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return the pair (0,1) at Fibonacci index zero.</li>
     *   <li>Recursively compute {@code a = F(k)} and {@code b = F(k + 1)} for
     *       {@code k = index / 2}. Compute {@code F(2k) = a * (2b - a)} and
     *       {@code F(2k + 1) = a² + b²}.</li>
     *   <li>Use that pair for an even index or shift it one term for an odd index.
     *       Return the second value in the pair computed for n.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * n = 5. The pairs for indices 0,1,2,5 are (0,1), (1,1), (1,2), and (5,8).
     * Return the second value, 8.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(log n) time and O(log n) auxiliary space for recursive frames and pairs,
     * using fixed-width arithmetic within the problem bounds.</p>
     */
    public record Solution2() {
        public int climbStairs(int n) {
            if (n <= 2) {
                return n;
            }
            return Math.toIntExact(fibonacciPair(n).next());
        }

        private FibonacciPair fibonacciPair(int index) {
            if (index == 0) {
                return new FibonacciPair(0, 1);
            }

            FibonacciPair half = fibonacciPair(index / 2);
            long current = half.current();
            long next = half.next();
            long evenTerm = current * (2 * next - current);
            long oddTerm = current * current + next * next;
            if (index % 2 == 0) {
                return new FibonacciPair(evenTerm, oddTerm);
            }
            return new FibonacciPair(oddTerm, evenTerm + oddTerm);
        }

        private record FibonacciPair(long current, long next) {
        }
    }

    /**
     * Stores the number of ways to reach each step in a map.
     *
     * <h2>Approach</h2>
     * <p>Bottom-up dynamic programming keyed by step number.</p>
     * <h3>Interview Explanation</h3>
     * <p>I store already computed counts under their step numbers. Each step looks up
     * the two predecessor counts and sums them, so no state is computed twice.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Seed steps 1 and 2 with their known counts when n is larger than two.</li>
     *   <li>For steps 3 through n, store the sum of the previous two map entries.</li>
     *   <li>Read the entry for n.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * n = 5. Start with {1=1,2=2}.
     * Write 3=3, 4=5, and 5=8. Return 8.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) expected time for hash map operations and O(n) auxiliary space.</p>
     */
    public record SolutionMap() {
        public int climbStairs(int n) {
            if (n <= 2) {
                return n;
            }

            Map<Integer, Integer> ways = new HashMap<>();
            ways.put(1, 1);
            ways.put(2, 2);
            for (int step = 3; step <= n; step++) {
                ways.put(step, ways.get(step - 1) + ways.get(step - 2));
            }
            return ways.get(n);
        }
    }

    /**
     * Computes every step count in index order using an array.
     *
     * <h2>Approach</h2>
     * <p>Bottom-up dynamic programming with an array.</p>
     * <h3>Interview Explanation</h3>
     * <p>The steps have consecutive integer indices, so I can store each subproblem
     * directly in an array slot. This makes the recurrence and its evaluation order explicit.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return the known count for a staircase of at most two steps.</li>
     *   <li>Seed array entries 1 and 2, then fill each remaining entry from its predecessors.</li>
     *   <li>Return entry n.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * n = 5. Table entries for steps 1 through 5 become [1,2,3,5,8]. Return 8.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) time and O(n) auxiliary space.</p>
     */
    public record TabulationSolution() {
        public int climbStairs(int n) {
            if (n <= 2) {
                return n;
            }

            int[] ways = new int[n + 1];
            ways[1] = 1;
            ways[2] = 2;
            for (int step = 3; step <= n; step++) {
                ways[step] = ways[step - 1] + ways[step - 2];
            }
            return ways[n];
        }
    }

    /**
     * Computes step counts on demand and caches the results.
     *
     * <h2>Approach</h2>
     * <p>Top-down recursion with memoization.</p>
     * <h3>Interview Explanation</h3>
     * <p>The recurrence asks for the same smaller staircases from both branches. Caching
     * a count after its first computation lets later calls reuse it.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate a memo array indexed by the requested step count.</li>
     *   <li>Return 1 or 2 at the base cases. For other steps, compute and store the sum
     *       of the two smaller counts if the memo entry is still zero.</li>
     *   <li>Return the saved value.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * n = 5. Computing ways(4) fills memo[3] = 3 and stores memo[4] = 5.
     * ways(5) reuses memo[3] and stores 5 + 3 = 8. Return 8.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(n) time and O(n) auxiliary space for the memo array and recursion stack.</p>
     */
    public record MemoizationSolution() {
        public int climbStairs(int n) {
            if (n <= 2) {
                return n;
            }
            return countWays(n, new int[n + 1]);
        }

        private int countWays(int step, int[] memo) {
            if (step <= 2) {
                return step;
            }
            if (memo[step] == 0) {
                memo[step] = countWays(step - 1, memo) + countWays(step - 2, memo);
            }
            return memo[step];
        }
    }
}
