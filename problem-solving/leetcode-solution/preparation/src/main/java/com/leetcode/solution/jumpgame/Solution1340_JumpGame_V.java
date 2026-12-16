package com.leetcode.solution.jumpgame;

public class Solution1340_JumpGame_V {

    /**
     * <h2>Approach: Depth-First Search with Top-Down Memoization</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>I model each array index as a node in a directed acyclic graph.
     * A valid jump creates an edge from a higher-valued index to a
     * lower-valued index. Since every jump strictly decreases the value,
     * cycles are impossible. I use DFS to calculate the maximum number
     * of indices that can be visited starting from each position.
     * For every index, I explore both directions within distance
     * {@code d}, stopping immediately when I encounter an equal or
     * greater value. Memoization ensures that each index's optimal
     * result is computed only once. Finally, I return the maximum
     * result across all starting positions. This requires O(n * d)
     * time and O(n) auxiliary space.</p>
     *
     * <h3>Intuition</h3>
     * <p>The maximum number of indices that can be visited from a
     * particular position depends on the optimal results of all
     * positions reachable through valid jumps.</p>
     *
     * <p>The same destination may be reachable from multiple starting
     * positions, creating overlapping subproblems. Memoization avoids
     * repeatedly exploring these subproblems.</p>
     *
     * <p>An equal or greater value acts as a barrier. Once such a
     * barrier is encountered, neither that index nor any index beyond
     * it in the same direction can be reached directly.</p>
     *
     * <h3>Dynamic Programming State</h3>
     * <p>{@code memo[i]} represents the maximum number of indices
     * that can be visited starting from index {@code i}, including
     * the starting index itself.</p>
     *
     * <pre>
     * dp[i] = 1 + max(dp[j])
     *
     * Where j satisfies:
     *
     * 1. j is within the array boundaries.
     * 2. 0 &lt; |i - j| &lt;= d.
     * 3. arr[j] &lt; arr[i].
     * 4. Every intermediate value is smaller than arr[i].
     *
     * Base case:
     * dp[i] = 1, when no valid jump is possible.
     *
     * Final result:
     * max(dp[0], dp[1], ..., dp[n - 1])
     * </pre>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize a memoization array of size {@code n}.</li>
     *   <li>Initialize the global maximum visited count to zero.</li>
     *   <li>For each index, invoke DFS to calculate its optimal result.</li>
     *   <li>If the result is already memoized, return it immediately.</li>
     *   <li>Initialize the current result to one, counting the
     *       starting index itself.</li>
     *   <li>Explore valid jumps toward the left within distance
     *       {@code d}.</li>
     *   <li>Stop exploring the left direction when an equal or
     *       greater value is encountered.</li>
     *   <li>Repeat the same process toward the right.</li>
     *   <li>For each valid destination, update the current maximum
     *       using {@code 1 + dfs(destination)}.</li>
     *   <li>Store the computed result in the memoization array.</li>
     *   <li>Return the maximum result across all starting indices.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code memo[i]} stores the optimal result starting
     *       from index {@code i}.</li>
     *   <li>{@code memo[i] != 0} indicates that the subproblem
     *       has already been computed.</li>
     *   <li>{@code maxVisited = 1} counts the current starting
     *       position, even when no further jump is possible.</li>
     *   <li>{@code i - j <= d} restricts leftward jumps to the
     *       maximum allowed distance.</li>
     *   <li>{@code j - i <= d} restricts rightward jumps to the
     *       maximum allowed distance.</li>
     *   <li>{@code arr[j] >= arr[i]} identifies a blocking
     *       position that cannot be crossed.</li>
     *   <li>{@code break} terminates exploration in the current
     *       direction because all farther positions are blocked.</li>
     *   <li>{@code 1 + dfs(arr, d, j, memo)} represents the
     *       current index followed by the optimal sequence
     *       starting from destination {@code j}.</li>
     *   <li>{@code memo[i] = maxVisited} caches the optimal
     *       result for future recursive calls.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input:
     * arr = [6,4,14,6,8,13,9,7,10,6,12]
     * d = 2
     *
     * Index:  0  1   2  3  4   5  6  7   8  9  10
     * Value:  6  4  14  6  8  13  9  7  10  6  12
     *
     * Consider an optimal sequence starting at index 10:
     *
     * dfs(10), value = 12
     *     Jump to index 8, value = 10
     *
     * dfs(8), value = 10
     *     Jump to index 6, value = 9
     *
     * dfs(6), value = 9
     *     Jump to index 7, value = 7
     *
     * dfs(7), value = 7
     *     No valid jump.
     *     memo[7] = 1
     *
     * Recursive results:
     *
     * memo[7]  = 1
     * memo[6]  = 1 + memo[7] = 2
     * memo[8]  = 1 + memo[6] = 3
     * memo[10] = 1 + memo[8] = 4
     *
     * Optimal path:
     * Index: 10 -> 8 -> 6 -> 7
     * Value: 12 -> 10 -> 9 -> 7
     *
     * Final memoization array:
     * [2,1,4,1,2,3,2,1,3,1,4]
     *
     * Output: 4
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>Every valid jump strictly decreases the current value.
     * Therefore, the implicit directed graph contains no cycles,
     * and every recursive path eventually terminates.</p>
     *
     * <p>Any optimal sequence starting from index {@code i}
     * consists of the current index followed by an optimal
     * sequence starting from one of its valid destinations.</p>
     *
     * <p>The DFS evaluates every valid destination and selects
     * the destination producing the maximum visited count.
     * Memoization preserves these optimal subproblem results.</p>
     *
     * <p>By induction over increasing array values, the algorithm
     * correctly computes the maximum visited count for every
     * starting position. Taking the maximum across all positions
     * therefore produces the globally optimal result.</p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Best-case time:</b> Θ(n), when neighboring values
     *       immediately block further exploration or d is constant.</li>
     *   <li><b>Worst-case time:</b> Θ(n * d), because each index
     *       is computed once and examines up to d positions
     *       in each direction, assuming {@code d <= n}.</li>
     *   <li><b>Memoization space:</b> Θ(n), for storing the
     *       optimal result of every starting position.</li>
     *   <li><b>Recursion stack:</b> O(n), because a strictly
     *       decreasing sequence may contain every index.</li>
     *   <li><b>Total auxiliary space:</b> Θ(n), including
     *       memoization and the recursion stack.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A one-element array returns {@code 1}.</li>
     *   <li>An array containing identical values returns
     *       {@code 1}, because strictly decreasing jumps
     *       are impossible.</li>
     *   <li>A strictly decreasing array can visit every
     *       index through consecutive rightward jumps.</li>
     *   <li>A strictly increasing array can visit every
     *       index through consecutive leftward jumps.</li>
     *   <li>An equal or greater value blocks all farther
     *       destinations in the same direction.</li>
     *   <li>When {@code d = 1}, only adjacent positions
     *       can be considered.</li>
     *   <li>When {@code d} covers the entire array, array
     *       boundaries and blocking values still restrict jumps.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Eliminates repeated computation through memoization.</li>
     *   <li>Explores all valid destinations in both directions.</li>
     *   <li>Terminates directional exploration at blocking values.</li>
     *   <li>Does not require an explicit adjacency list.</li>
     *   <li>Does not require cycle detection or a visited set.</li>
     *   <li>Does not require sorting the input array.</li>
     *   <li>Does not modify the input array.</li>
     *   <li>Provides a straightforward correctness argument
     *       based on optimal substructure and DAG properties.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <p>The recursive implementation consumes call-stack space
     * proportional to the longest valid jump sequence. For very
     * large inputs, this may lead to {@link StackOverflowError}.</p>
     *
     * <p>An iterative bottom-up dynamic programming approach,
     * processing indices in ascending order of their values,
     * eliminates recursion but introduces sorting overhead.</p>
     *
     * <p>A more advanced monotonic-stack-based dynamic programming
     * approach can achieve O(n) time and O(n) auxiliary space,
     * but introduces more complex dependency management,
     * particularly for duplicate values.</p>
     *
     * <p>This implementation returns the maximum visited count
     * without reconstructing the actual optimal jump sequence.</p>
     */
    record Solution() {

        public int maxJumps(int[] arr, int d) {
            int n = arr.length;
            int[] memo = new int[n];
            int maxVisited = 0;

            for (int i = 0; i < n; i++) {
                maxVisited = Math.max(
                        maxVisited,
                        dfs(arr, d, i, memo)
                );
            }

            return maxVisited;
        }

        private int dfs(int[] arr, int d, int i, int[] memo) {

            if (memo[i] != 0) {
                return memo[i];
            }

            int maxVisited = 1;

            // Explore valid jumps toward the left.
            maxVisited = exploreValidJumpTowardLeft(arr, d, i, memo, maxVisited);

            // Explore valid jumps toward the right.
            maxVisited = exploreValidJumpTowardRight(arr, d, i, memo, maxVisited);

            return memo[i] = maxVisited;
        }

        private int exploreValidJumpTowardRight(int[] arr, int d, int i, int[] memo, int maxVisited) {
            for (int j = i + 1; j < arr.length && j - i <= d; j++) {

                if (isValid(arr, i, j)) break;
                maxVisited = getMaxVisited(arr, d, memo, maxVisited, j);
            }
            return maxVisited;
        }

        private int exploreValidJumpTowardLeft(int[] arr, int d, int i, int[] memo, int maxVisited) {
            for (int j = i - 1; j >= 0 && i - j <= d; j--) {

                if (isValid(arr, i, j)) break;

                maxVisited = getMaxVisited(arr, d, memo, maxVisited, j);
            }
            return maxVisited;
        }

        private int getMaxVisited(int[] arr, int d, int[] memo, int maxVisited, int j) {
            maxVisited = Math.max(
                    maxVisited,
                    1 + dfs(arr, d, j, memo)
            );
            return maxVisited;
        }

        private boolean isValid(int[] arr, int i, int j) {
            return arr[j] >= arr[i];
        }
    }

    class DynamicProg {
        int[] dp;

        public int maxJumps(int[] arr, int d) {
            dp = new int[arr.length];
            int max = 1;
            for (int i = 0; i < arr.length; i++) {
                max = Math.max(max, dfs(i, arr, d));
            }
            return max;
        }

        int dfs(int i, int[] arr, int d) {
            int best = 1;
            if (dp[i] != 0) {
                return dp[i];
            }
            for (int j = i + 1; j <= Math.min(arr.length - 1, i + d); j++) {
                if (arr[i] <= arr[j]) {
                    break;
                }
                best = Math.max(best, 1 + dfs(j, arr, d));
            }
            for (int j = i - 1; j >= Math.max(0, i - d); j--) {
                if (arr[i] <= arr[j]) {
                    break;
                }

                best = Math.max(best, 1 + dfs(j, arr, d));

            }
            return dp[i] = best;
        }
    }


}
