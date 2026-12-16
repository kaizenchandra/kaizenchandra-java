package com.leetcode.solution;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * LeetCode 200. Given a rectangular grid of land cells ({@code '1'}) and water cells
 * ({@code '0'}), count the islands. An island consists of land connected horizontally
 * or vertically.
 */
public class Solution0200_NumberOfIslands {
    private static final int[] DIRECTIONS = {-1, 0, 1, 0, -1};

    /**
     * Counts islands with an explicit depth-first stack.
     *
     * <h2>Approach</h2>
     * <p>Iterative depth-first flood fill.</p>
     * <h3>Interview Explanation</h3>
     * <p>Every unvisited land cell begins a new island. I mark cells before adding them
     * to the stack so they are processed once. The explicit stack lets me traverse a deep
     * island without growing the Java call stack.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Scan the cells row by row. At each remaining land cell, increment the count,
     *       mark it as water, and push it onto the stack.</li>
     *   <li>Pop cells and discover their land neighbors. Mark discovered cells as water
     *       before pushing them.</li>
     *   <li>Resume the scan after the stack empties. This consumes the input's land markers.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * Grid rows: "110", "010", "001".
     * The stack from (0,0) visits (0,1) and then (1,1).
     * The next unvisited land cell is (2,2). Return 2.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(rows × columns) time and O(rows × columns) worst-case auxiliary stack space.</p>
     */
    public class Solution {
        public int numIslands(char[][] grid) {
            Deque<Integer> stack = new ArrayDeque<>();
            return countIslands(grid, (cells, row, col) -> floodIteratively(cells, row, col, stack, false));
        }
    }

    /**
     * Counts islands by visiting each connected component recursively.
     *
     * <h2>Approach</h2>
     * <p>Recursive depth-first flood fill.</p>
     * <h3>Interview Explanation</h3>
     * <p>I mark a land cell before visiting its four neighbors. Each recursive call
     * follows one branch of the same island, and the row-major scan resumes when
     * the entire island has been marked.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Scan the grid and increment the count for each unvisited land cell encountered.</li>
     *   <li>During flood fill, return immediately at a grid boundary or a water cell.</li>
     *   <li>Mark every visited land cell as water before recursively exploring its four neighbors.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * Grid rows: "110", "010", "001".
     * DFS from (0,0) recurses into (0,1) and (1,1), then returns to the scan.
     * DFS from (2,2) marks the isolated land cell. Return 2.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(rows × columns) time and O(rows × columns) worst-case call stack space.
     * A sufficiently deep island can exhaust the Java call stack.</p>
     */
    public record DFSSolution() {
        public int numIslands(char[][] grid) {
            return countIslands(grid, this::flood);
        }

        private void flood(char[][] grid, int row, int col) {
            if (row < 0 || row >= grid.length || col < 0 || col >= grid[0].length
                    || grid[row][col] != '1') {
                return;
            }

            grid[row][col] = '0';
            flood(grid, row - 1, col);
            flood(grid, row + 1, col);
            flood(grid, row, col - 1);
            flood(grid, row, col + 1);
        }
    }

    /**
     * Counts islands using a queue to explore land in breadth-first order.
     *
     * <h2>Approach</h2>
     * <p>Breadth-first flood fill.</p>
     * <h3>Interview Explanation</h3>
     * <p>A queue visits each island in waves from its starting cell. I mark cells upon
     * discovery so two cells in the same wave cannot schedule the same neighbor twice.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Scan for unvisited land. Count the island, mark the starting cell as water,
     *       and enqueue it.</li>
     *   <li>Remove cells from the front of the queue. Mark adjacent land as water and
     *       add it to the back.</li>
     *   <li>Resume scanning once the queue is empty. The flooded grid retains only water.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * Grid rows: "110", "010", "001".
     * Dequeue (0,0) and enqueue (0,1). Dequeue (0,1) and enqueue (1,1).
     * That queue drains, and (2,2) starts a separate queue. Return 2.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(rows × columns) time and O(rows × columns) worst-case auxiliary queue space.</p>
     */
    public record BFSSolution() {
        public int numIslands(char[][] grid) {
            Deque<Integer> queue = new ArrayDeque<>();
            return countIslands(grid, (cells, row, col) -> floodIteratively(cells, row, col, queue, true));
        }
    }

    /**
     * Counts connected land components while leaving the grid available to the caller.
     *
     * <h2>Approach</h2>
     * <p>Union-find with path compression and union by size.</p>
     * <h3>Interview Explanation</h3>
     * <p>I start a component whenever I encounter land. Joining two previously distinct
     * components reduces the count by one. During a row-major scan, the upper and left
     * neighbors account for every undirected connection exactly once.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Assign a one-dimensional ID to each grid position.</li>
     *   <li>For each land cell, start a set for its ID and increment the component count.</li>
     *   <li>Union the set with each land neighbor above or to its left. Decrement the count
     *       only when a union connects different roots.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * Grid rows: "110", "010", "001".
     * Each of (0,1) and (1,1) adds a set and then joins the set starting at (0,0).
     * (2,2) adds a set without joining. Return 2.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(N α(N)) amortized time and O(N) auxiliary space for N grid cells,
     * where α is the inverse Ackermann function.</p>
     */
    public record UnionFindSolution() {
        public int numIslands(char[][] grid) {
            if (isEmpty(grid)) {
                return 0;
            }

            int columns = grid[0].length;
            DisjointSets sets = new DisjointSets(grid.length * columns);
            int islands = 0;
            for (int row = 0; row < grid.length; row++) {
                for (int col = 0; col < columns; col++) {
                    if (grid[row][col] != '1') {
                        continue;
                    }

                    int cell = row * columns + col;
                    sets.add(cell);
                    islands++;
                    if (row > 0 && grid[row - 1][col] == '1' && sets.union(cell, cell - columns)) {
                        islands--;
                    }
                    if (col > 0 && grid[row][col - 1] == '1' && sets.union(cell, cell - 1)) {
                        islands--;
                    }
                }
            }
            return islands;
        }
    }

    private static boolean isEmpty(char[][] grid) {
        return grid == null || grid.length == 0 || grid[0].length == 0;
    }

    private static int countIslands(char[][] grid, FloodFill floodFill) {
        if (isEmpty(grid)) {
            return 0;
        }

        int islands = 0;
        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[0].length; col++) {
                if (grid[row][col] == '1') {
                    islands++;
                    floodFill.visit(grid, row, col);
                }
            }
        }
        return islands;
    }

    private static void floodIteratively(char[][] grid, int row, int col, Deque<Integer> pending,
                                         boolean breadthFirst) {
        int columns = grid[0].length;
        grid[row][col] = '0';
        pending.addLast(row * columns + col);

        while (!pending.isEmpty()) {
            int cell = breadthFirst ? pending.removeFirst() : pending.removeLast();
            int currentRow = cell / columns;
            int currentCol = cell % columns;
            for (int direction = 0; direction < DIRECTIONS.length - 1; direction++) {
                int nextRow = currentRow + DIRECTIONS[direction];
                int nextCol = currentCol + DIRECTIONS[direction + 1];
                if (nextRow >= 0 && nextRow < grid.length && nextCol >= 0 && nextCol < columns
                        && grid[nextRow][nextCol] == '1') {
                    grid[nextRow][nextCol] = '0';
                    pending.addLast(nextRow * columns + nextCol);
                }
            }
        }
    }

    @FunctionalInterface
    private interface FloodFill {
        void visit(char[][] grid, int row, int col);
    }

    private static final class DisjointSets {
        private final int[] parents;
        private final int[] sizes;

        DisjointSets(int cellCount) {
            parents = new int[cellCount];
            sizes = new int[cellCount];
        }

        void add(int cell) {
            parents[cell] = cell;
            sizes[cell] = 1;
        }

        boolean union(int first, int second) {
            int firstRoot = find(first);
            int secondRoot = find(second);
            if (firstRoot == secondRoot) {
                return false;
            }

            if (sizes[firstRoot] < sizes[secondRoot]) {
                parents[firstRoot] = secondRoot;
                sizes[secondRoot] += sizes[firstRoot];
            } else {
                parents[secondRoot] = firstRoot;
                sizes[firstRoot] += sizes[secondRoot];
            }
            return true;
        }

        private int find(int cell) {
            while (parents[cell] != cell) {
                parents[cell] = parents[parents[cell]];
                cell = parents[cell];
            }
            return cell;
        }
    }
}
