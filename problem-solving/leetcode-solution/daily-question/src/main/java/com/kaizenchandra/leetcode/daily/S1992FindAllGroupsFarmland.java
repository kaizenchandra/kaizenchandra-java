package com.kaizenchandra.leetcode.daily;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * <h2>LeetCode 1992 - Find All Groups of Farmland</h2>
 * <p>Given a binary {@code m x n} grid, return the bounding coordinates
 * {@code [topRow, leftCol, bottomRow, rightCol]} of every rectangular
 * group of farmland. Distinct groups are not four-directionally adjacent.</p>
 *
 * <table>
 *   <caption>Approach comparison (excluding output space)</caption>
 *   <thead>
 *     <tr><th>Approach</th><th>Time</th><th>Auxiliary space</th><th>Mutates input</th></tr>
 *   </thead>
 *   <tbody>
 *     <tr><td>DFS</td><td>O(m * n)</td><td>O(m * n)</td><td>No</td></tr>
 *     <tr><td>BFS</td><td>O(m * n)</td><td>O(m * n)</td><td>No</td></tr>
 *     <tr><td>Greedy</td><td>O(m * n)</td><td>O(1)</td><td>Yes</td></tr>
 *   </tbody>
 * </table>
 */

public class S1992FindAllGroupsFarmland {

    /**
     * <h2>Approach: Greedy Rectangle Traversal (In-place)</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>Since every farmland group is guaranteed to be rectangular and
     * no two groups are four-directionally adjacent, graph traversal
     * using DFS or BFS is unnecessary.</p>
     *
     * <p>Traverse the matrix in row-major order. Whenever a cell containing
     * {@code 1} is encountered, it represents the top-left corner of an
     * unprocessed farmland group.</p>
     *
     * <ol>
     *     <li>Traverse downward to determine the bottom-most row.</li>
     *     <li>Traverse rightward to determine the right-most column.</li>
     *     <li>Mark all cells within the identified rectangle as {@code 0}
     *         to prevent duplicate processing.</li>
     *     <li>Collect the top-left and bottom-right coordinates as
     *         {@code [row, col, maxRow, maxCol]}.</li>
     * </ol>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *     <li><b>Time Complexity: O(M × N)</b> — The matrix is scanned
     *         once, and each farmland cell is processed a constant
     *         number of times during boundary detection and marking.</li>
     *
     *     <li><b>Auxiliary Space Complexity: O(1)</b> — Uses only constant
     *         extra variables without a visited matrix, recursion stack,
     *         or traversal queue, excluding the output.</li>
     *
     *     <li><b>Output Space Complexity: O(K)</b> — Where K is the
     *         number of distinct farmland groups.</li>
     * </ul>
     *
     * <h3>Trade-offs</h3>
     * <ul>
     *     <li>Optimal time and auxiliary space complexity.</li>
     *     <li>Modifies the original input matrix.</li>
     *     <li>Relies on the rectangular farmland guarantee.</li>
     *     <li>Eliminates recursion and stack overflow risks.</li>
     * </ul>
     *
     * @see <a href="https://leetcode.com/problems/find-all-groups-of-farmland/">
     *      LeetCode 1992 - Find All Groups of Farmland</a>
     */
    record DFSSolution() {
        public static int[] dfs(int[][] land, int row, int col) {

            int mr = row;
            int mc = col;

            for (int i = row; i < land.length; i++) {
                if (land[i][col] != 1) {
                    break;
                }
                mr = i;
            }

            for (int j = col; j < land[0].length; j++) {
                if (land[row][j] != 1) {
                    break;
                }
                mc = j;
            }

            for (int i = row; i <= mr; i++) {
                for (int j = col; j <= mc; j++) {
                    land[i][j] = 0;
                }
            }

            return new int[]{row, col, mr, mc};
        }

        public int[][] findFarmland(int[][] land) {

            int m = land.length;
            int n = land[0].length;

            List<int[]> ans = new ArrayList<>();

            for (int i = 0; i < m; i++) {
                for (int j = 0; j < n; j++) {
                    if (land[i][j] == 1) {
                        int[] temp = dfs(land, i, j);
                        ans.add(temp);
                    }
                }
            }

            return ans.toArray(new int[ans.size()][]);
        }

    }

    private static final int[][] DIRECTIONS = {
            {-1, 0}, {0, -1}, {0, 1}, {1, 0}
    };

    /**
     * <p>LeetCode entry point. Uses greedy traversal for constant auxiliary space.</p>
     * <p><strong>Side effect:</strong> Changes farmland cells from 1 to 0.
     * Use {@link #findFarmlandBFS(int[][])} to preserve the input.</p>
     *
     * @param land non-empty rectangular binary grid
     * @return bounding coordinates of all farmland groups
     */
    public int[][] findFarmland(int[][] land) {
        return findFarmlandGreedy(land);
    }

    /**
     * <h4>Approach 1: Depth-First Search (DFS)</h4>
     * <p>Scan in row-major order. The first unvisited 1 is the top-left
     * corner of a new rectangle.</p>
     * <ol>
     *   <li>Recursively visit all four-connected farmland cells.</li>
     *   <li>Track the maximum row and column as the bottom-right corner.</li>
     *   <li>Add the rectangle to the result.</li>
     * </ol>
     * <p><strong>Time:</strong> O(m * n). Each cell is processed at most once.</p>
     * <p><strong>Space:</strong> O(m * n) for visited cells and recursion stack.</p>
     * <p><strong>Trade-off:</strong> Preserves input, but deep recursion may
     * cause {@code StackOverflowError} on large groups.</p>
     *
     * @param land non-empty rectangular binary grid
     * @return bounding coordinates of all farmland groups
     */
    public int[][] findFarmlandDFS(int[][] land) {
        int m = land.length, n = land[0].length;
        boolean[][] visited = new boolean[m][n];
        List<int[]> result = new ArrayList<>();

        for (int r = 0; r < m; r++) {
            for (int c = 0; c < n; c++) {
                if (land[r][c] == 1 && !visited[r][c]) {
                    int[] bounds = {r, c, r, c};
                    dfs(land, visited, r, c, bounds);
                    result.add(bounds);
                }
            }
        }
        return result.toArray(int[][]::new);
    }

    private void dfs(int[][] land, boolean[][] visited, int r, int c, int[] bounds) {
        visited[r][c] = true;
        bounds[2] = Math.max(bounds[2], r);
        bounds[3] = Math.max(bounds[3], c);

        for (int[] dir : DIRECTIONS) {
            int nr = r + dir[0], nc = c + dir[1];
            if (isUnvisitedFarmland(land, visited, nr, nc)) {
                dfs(land, visited, nr, nc, bounds);
            }
        }
    }

    /**
     * <h4>Approach 2: Breadth-First Search (BFS)</h4>
     * <p>Scan in row-major order and start BFS at each unvisited farmland cell.</p>
     * <ol>
     *   <li>Enqueue the top-left cell and mark it visited immediately.</li>
     *   <li>Process its four-connected neighbors using a FIFO queue.</li>
     *   <li>Use the last dequeued cell as the bottom-right corner: it is the
     *       unique farthest cell by Manhattan distance in a full rectangle.</li>
     * </ol>
     * <p><strong>Time:</strong> O(m * n). Each farmland cell is enqueued once.</p>
     * <p><strong>Space:</strong> O(m * n) including the visited matrix and queue.</p>
     * <p><strong>Trade-off:</strong> Preserves input and avoids recursion overflow;
     * the last-cell rule depends on the rectangular farmland guarantee.</p>
     *
     * @param land non-empty rectangular binary grid
     * @return bounding coordinates of all farmland groups
     */
    public int[][] findFarmlandBFS(int[][] land) {
        int m = land.length, n = land[0].length;
        boolean[][] visited = new boolean[m][n];
        List<int[]> result = new ArrayList<>();
        Queue<int[]> queue = new ArrayDeque<>();

        for (int r = 0; r < m; r++) {
            for (int c = 0; c < n; c++) {
                if (land[r][c] != 1 || visited[r][c]) {
                    continue;
                }

                queue.offer(new int[]{r, c});
                visited[r][c] = true;
                int[] last = {r, c};

                while (!queue.isEmpty()) {
                    last = queue.remove();
                    for (int[] dir : DIRECTIONS) {
                        int nr = last[0] + dir[0], nc = last[1] + dir[1];
                        if (isUnvisitedFarmland(land, visited, nr, nc)) {
                            visited[nr][nc] = true;
                            queue.offer(new int[]{nr, nc});
                        }
                    }
                }
                result.add(new int[]{r, c, last[0], last[1]});
            }
        }
        return result.toArray(int[][]::new);
    }

    /**
     * <h4>Approach 3: Greedy (In-place)</h4>
     * <p>Exploit the rectangular farmland guarantee instead of graph traversal.</p>
     * <ol>
     *   <li>Scan in row-major order to identify the top-left corner.</li>
     *   <li>Walk down the first column and across each row, clearing every
     *       farmland cell to prevent duplicate processing.</li>
     *   <li>Record the last valid row and column as the bottom-right corner.</li>
     * </ol>
     * <p><strong>Time:</strong> O(m * n). Each farmland cell is cleared once.</p>
     * <p><strong>Space:</strong> O(1) auxiliary space, excluding output.</p>
     * <p><strong>Trade-off:</strong> Optimal auxiliary space, but destroys the
     * original farmland values. Requires rectangular, non-adjacent groups.</p>
     *
     * @param land non-empty rectangular binary grid, modified in place
     * @return bounding coordinates of all farmland groups
     */
    public int[][] findFarmlandGreedy(int[][] land) {
        int m = land.length, n = land[0].length;
        List<int[]> result = new ArrayList<>();

        for (int r = 0; r < m; r++) {
            for (int c = 0; c < n; c++) {
                if (land[r][c] != 1) {
                    continue;
                }

                int bottom = r, right = c;
                while (bottom < m && land[bottom][c] == 1) {
                    right = c;
                    while (right < n && land[bottom][right] == 1) {
                        land[bottom][right++] = 0;
                    }
                    bottom++;
                }
                result.add(new int[]{r, c, bottom - 1, right - 1});
            }
        }
        return result.toArray(int[][]::new);
    }

    private boolean isUnvisitedFarmland(int[][] land, boolean[][] visited, int r, int c) {
        return r >= 0 && r < land.length && c >= 0 && c < land[0].length
                && land[r][c] == 1 && !visited[r][c];
    }
}
