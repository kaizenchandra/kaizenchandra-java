package com.kaizenchandra.leetcode.daily;

import java.util.Arrays;
import java.util.Collections;

public class S2088CountFertilePyramidsLand {
    /**
     * <h2>Approach: Dynamic Programming (Bidirectional Grid Traversal)</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>Instead of explicitly enumerating every possible pyramid, use dynamic
     * programming to determine the maximum pyramid height at each fertile cell.
     * A pyramid of height {@code h} contributes exactly {@code h - 1} valid
     * pyramids because single-cell pyramids are excluded.</p>
     *
     * <h3>DP State Definition</h3>
     * <p>{@code dp[i][j]} represents the maximum pyramid height minus one
     * with its apex at cell {@code (i, j)}.</p>
     *
     * <ul>
     *     <li>{@code dp[i][j] = -1}: Barren cell.</li>
     *     <li>{@code dp[i][j] = 0}: Fertile cell forming only a single-cell pyramid.</li>
     *     <li>{@code dp[i][j] > 0}: Number of valid pyramids with this cell as apex.</li>
     * </ul>
     *
     * <h3>State Transition</h3>
     * <p>A pyramid can expand by one level only when all three adjacent
     * sub-pyramids (left, middle and right) support that height.
     * Therefore, the smallest sub-pyramid determines the maximum expansion.</p>
     *
     * <h4>1. Upright Pyramids (Bottom-Up)</h4>
     * <pre>
     * dp[i][j] = 1 + min(
     *     dp[i + 1][j - 1],
     *     dp[i + 1][j],
     *     dp[i + 1][j + 1]
     * );
     * </pre>
     *
     * <h4>2. Inverse Pyramids (Top-Down)</h4>
     * <pre>
     * dp[i][j] = 1 + min(
     *     dp[i - 1][j - 1],
     *     dp[i - 1][j],
     *     dp[i - 1][j + 1]
     * );
     * </pre>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *     <li>Initialize a two-dimensional DP table.</li>
     *     <li>Traverse bottom-up to count all upright pyramids.</li>
     *     <li>Reuse the DP table and traverse top-down to count inverse pyramids.</li>
     *     <li>For barren cells, assign {@code -1}; for fertile boundary cells,
     *         assign {@code 0}.</li>
     *     <li>For every other fertile cell, calculate its DP value using
     *         the minimum of the three adjacent sub-pyramids.</li>
     *     <li>Accumulate the DP values of fertile cells from both passes.</li>
     *     <li>Return the total count of valid pyramids.</li>
     * </ol>
     *
     * <h3>Complexity Analysis</h3>
     * <p>Let {@code M} be the number of rows and {@code N} be the number
     * of columns.</p>
     *
     * <ul>
     *     <li><b>Time Complexity: O(M × N)</b> — Two complete grid traversals,
     *         each performing constant-time work per cell.</li>
     *
     *     <li><b>Auxiliary Space Complexity: O(M × N)</b> — A two-dimensional
     *         DP table is allocated and reused across both traversals.</li>
     *
     *     <li><b>Optimized Space Complexity: O(N)</b> — Each DP state depends
     *         only on the immediately adjacent row. Using two rolling
     *         one-dimensional arrays eliminates the full DP table.</li>
     * </ul>
     *
     * <h3>Key Interview Takeaways</h3>
     * <ul>
     *     <li>Overlapping subproblems enable dynamic programming.</li>
     *     <li>Minimum of three neighboring DP states determines expansion.</li>
     *     <li>One DP state counts multiple nested pyramids simultaneously.</li>
     *     <li>Traversal direction ensures dependent states are computed first.</li>
     *     <li>Reuses DP storage without modifying the original input grid.</li>
     *     <li>Achieves asymptotically optimal time complexity.</li>
     * </ul>
     *
     * @see <a href="https://leetcode.com/problems/count-fertile-pyramids-in-a-land/">
     * LeetCode 2088 - Count Fertile Pyramids in a Land</a>
     */
    class DynamicProgBiDirectionalGridTraversal {

        public int countPyramids(int[][] grid) {

            int m = grid.length;
            int n = grid[0].length;

            int[][] dp = new int[m][n];
            int ans = 0;

            // Count upright pyramids: bottom-up traversal.
            for (int i = m - 1; i >= 0; i--) {
                for (int j = 0; j < n; j++) {

                    if (grid[i][j] == 0) {
                        dp[i][j] = -1;
                    } else if (i == m - 1 || j == 0 || j == n - 1) {
                        dp[i][j] = 0;
                    } else {
                        dp[i][j] = 1 + Math.min(
                                Math.min(dp[i + 1][j - 1], dp[i + 1][j]),
                                dp[i + 1][j + 1]
                        );

                        ans += dp[i][j];
                    }
                }
            }

            // Count inverse pyramids: top-down traversal.
            for (int i = 0; i < m; i++) {
                for (int j = 0; j < n; j++) {

                    if (grid[i][j] == 0) {
                        dp[i][j] = -1;
                    } else if (i == 0 || j == 0 || j == n - 1) {
                        dp[i][j] = 0;
                    } else {
                        dp[i][j] = 1 + Math.min(
                                Math.min(dp[i - 1][j - 1], dp[i - 1][j]),
                                dp[i - 1][j + 1]
                        );

                        ans += dp[i][j];
                    }
                }
            }

            return ans;
        }
    }

    record Solution() {
        public int countPyramids(int[][] grid) {
            int[][] flipped = grid.clone();
            Collections.reverse(Arrays.asList(flipped));
            return count(grid) + count(flipped);
        }

        private int count(int[][] G) {
            int n = G[0].length, ans = 0;
            int[] prv = new int[n], cur = new int[n];
            for (int[] row : G) {
                cur[0] = row[0];
                cur[n - 1] = row[n - 1];
                for (int c = 1; c < n - 1; c++) {
                    int above = Math.min(prv[c], Math.min(prv[c - 1], prv[c + 1]));
                    cur[c] = row[c] * (above + 1);
                    ans += row[c] * above;
                }
                int[] tmp = prv;
                prv = cur;
                cur = tmp;
            }
            return ans;
        }
    }

}
