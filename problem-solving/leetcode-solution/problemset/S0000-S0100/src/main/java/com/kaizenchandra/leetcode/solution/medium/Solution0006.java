package com.kaizenchandra.leetcode.solution.medium;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0006;

import java.util.Objects;

/**
 * LeetCode 6. Zigzag Conversion.
 * Converts text by writing it in a zigzag and collecting the rows from top to bottom.
 *
 * @see <a href="https://leetcode.com/problems/zigzag-conversion/description/">LeetCode problem</a>
 */
public class Solution0006 {

    /**
     * <h2>Approach: Zigzag Matrix Simulation</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I model the zigzag as a grid. Starting in the top-left cell, I write straight down until the bottom
     * and then diagonally upward until the top. A position record carries the row, column, and direction,
     * which makes the turning rules explicit. I read the row contents back in order, skipping unwritten
     * cells. It's easy to trace on paper, but scanning and storing the rectangular grid costs rows times
     * input length.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Separate placement and row-major readout give the requested order as long as each traversal
     * coordinate is visited once.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Validate a non-null string and positive row count, then return the input for one row or when
     *       every character already has its own row.</li>
     *   <li>Build {@code matrix} and visit one coordinate per input character.</li>
     *   <li>Use {@code extractResult()} to append nonempty cells row by row.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code Position.next()} moves down within a column or up while increasing the column.</li>
     *   <li>At row zero it resumes a downward walk. At the bottom it switches upward.</li>
     *   <li>The extraction step treats {@code '\0'} as an unwritten cell.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "ABCDE", numRows = 3
     * Start: position = (row 0, column 0, down).
     * A, B, C occupy (0,0), (1,0), (2,0).
     * Bottom turn: D goes to (1,1) and E to (0,2).
     * Read row strings "AE", "BD", "C".
     * Output: "AEBDC".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The row and column transitions reproduce the vertical and upward diagonal segments. Within each row
     * the occupied coordinates appear in input order, so row-major extraction preserves that order.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(rn) for r rows and n input units on the matrix path.</li>
     *   <li><b>Auxiliary space.</b> O(rn) for the matrix, plus O(n) for input copying and the result
     *       builder. The returned string is O(n). The identity path takes O(1) time and space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Nonpositive row counts throw {@code IllegalArgumentException} , and null throws
     *       {@code NullPointerException} .</li>
     *   <li>An embedded NUL disappears on the matrix path because it shares the empty-cell marker.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Faithfully models coordinates and can be traced visually.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The matrix contains many unused cells. Row simulation avoids the grid and preserves embedded
     *       NUL characters.</li>
     * </ul>
     */
    record BruteForce() implements LeetcodeProblem0006 {
        private static char[][] buildZigzagMatrix(
                final String input, final int numRows) {

            final char[][] matrix = new char[numRows][input.length()];

            var position = new Position(0, 0, true);

            for (final char character : input.toCharArray()) {

                matrix[position.row()][position.column()] = character;

                position = position.next(numRows);
            }

            return matrix;
        }

        private static String extractResult(
                final char[][] matrix, final int length) {

            final var result = new StringBuilder(length);

            for (final char[] row : matrix) {
                for (final char character : row) {
                    if (character != '\0') {
                        result.append(character);
                    }
                }
            }

            return result.toString();
        }

        private static void validateInputs(
                final String input, final int numRows) {

            Objects.requireNonNull(input, "Input must not be null");

            if (numRows <= 0) {
                throw new IllegalArgumentException(
                        "Number of rows must be greater than zero");
            }
        }

        @Override
        public String convert(final String s, final int numRows) {

            validateInputs(s, numRows);

            final int length = s.length();

            if (numRows == 1 || numRows >= length) {
                return s;
            }

            final char[][] matrix = buildZigzagMatrix(s, numRows);

            return extractResult(matrix, length);
        }

        /**
         * Tracks placement in the zigzag grid.
         *
         * @param row the current grid row
         * @param column the current grid column
         * @param goingDown whether the cursor was moving down when it reached this position
         */
        private record Position(
                int row,
                int column,
                boolean goingDown) {

            private Position next(final int numRows) {

                final boolean nextDirection = switch (row) {
                    case 0 -> true;
                    default -> row != numRows - 1 && goingDown;
                };

                return nextDirection
                        ? new Position(row + 1, column, true)
                        : new Position(row - 1, column + 1, false);
            }
        }
    }

    /**
     * <h2>Approach: Zigzag Simulation with Row Builders</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I only need the row order for the output, so I keep one builder per row and drop the column
     * coordinate. I walk a row index down and up, flipping direction at the extremes. Each input character
     * is appended to its destination as I encounter it, and I concatenate the builders from top to bottom.
     * This reduces time and auxiliary space to linear for a nontrivial conversion.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Appending in input order preserves the correct within-row ordering throughout the zigzag.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Read the input length and handle the identity cases.</li>
     *   <li>Allocate and initialize {@code rows} , then set {@code currentRow = 0} and
     *       {@code direction = 1} .</li>
     *   <li>Append each code unit to the active row, correct the direction at endpoints, and advance the
     *       row.</li>
     *   <li>Append the row builders to {@code result} .</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code direction} is {@code 1} during descent and {@code -1} during ascent.</li>
     *   <li>The top and bottom tests run after the append so each turning character belongs to the
     *       endpoint row.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "ABCDE", numRows = 3
     * Start: rows = ["", "", ""], currentRow = 0, direction = 1.
     * A, B, C fill rows 0, 1, 2. At C, direction becomes -1.
     * D extends row 1 to "BD". E extends row 0 to "AE", resetting direction to 1.
     * Output: "AEBDC".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The row cursor visits exactly the same row sequence as the zigzag. Each builder receives its row's
     * units in their original order, which is how that row is read.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(n + r) for n input units and r rows, including assembly, when
     *       {@code 1 < numRows < n} .</li>
     *   <li><b>Auxiliary space.</b> O(n + r) for builders and aggregation, plus O(n) returned output. The
     *       identity path is O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Returns the original string for one row, empty input with positive rows, or at least as many
     *       rows as units.</li>
     *   <li>With nonempty input, zero rows cause an indexing failure and negative rows cause an allocation
     *       failure.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses linear storage and retains all code units, including NUL.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Both the per-row builders and final builder temporarily hold the data. Validation differs from
     *       the matrix version. Null is dereferenced, and nonpositive rows are unsupported.</li>
     * </ul>
     */
    record OptimizedRowSimulation() implements LeetcodeProblem0006 {
        @Override
        public String convert(String s, int numRows) {
            int n = s.length();

            if (numRows == 1 || numRows >= n) {
                return s;
            }
            StringBuilder[] rows = new StringBuilder[numRows];
            for (int i = 0; i < numRows; i++) {
                rows[i] = new StringBuilder();
            }
            int currentRow = 0;
            int direction = 1;
            for (int i = 0; i < n; i++) {
                rows[currentRow].append(s.charAt(i));
                if (currentRow == 0) {
                    direction = 1;
                } else if (currentRow == numRows - 1) {
                    direction = -1;
                }
                currentRow += direction;
            }
            StringBuilder result = new StringBuilder(n);
            for (StringBuilder row : rows) {
                result.append(row);
            }
            return result.toString();
        }
    }

    /**
     * <h2>Approach: Direct Index Traversal by Zigzag Cycle</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I compute which source positions belong to each output row. A down-and-up cycle has length twice the
     * number of rows minus two. A middle row is visited once on the vertical leg and once on the diagonal
     * leg, so I append the diagonal index between successive vertical ones. The first and last rows are
     * visited once per cycle. This gives a linear pass over the positions with a single character buffer
     * and no row builders.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The periodic row pattern lets each row enumerate its own input indices in increasing order.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return early for the identity cases, then allocate {@code result} and compute {@code cycleLen}
     *       .</li>
     *   <li>For each row, start at its vertical index and jump by a full cycle after each append.</li>
     *   <li>On middle rows, compute and append the diagonal index when it is in range.</li>
     *   <li>Construct a string from the filled array.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code j} is a vertical visit and {@code j + cycleLen - 2 * row} is the following diagonal
     *       visit.</li>
     *   <li>{@code index} counts the entries written in row-major order.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: s = "ABCDE", numRows = 3
     * Start: cycleLen = 4, index = 0.
     * Row 0: vertical indices 0 and 4 give "AE".
     * Row 1: j = 1, diagonal = 3. Append "BD".
     * Row 2: index 2 gives "C".
     * Output: "AEBDC".
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * For an interior row, the diagonal visit falls strictly between two successive vertical visits. End
     * rows have a single visit per cycle, so the algorithm emits every input index exactly once.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(n) for n input units on the conversion path, where the row count is less than
     *       n.</li>
     *   <li><b>Auxiliary space.</b> O(n) for the intermediate buffer, distinct from the returned string.
     *       The identity path is O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An incomplete cycle is handled by the input-length checks.</li>
     *   <li>Zero or negative row counts on nonempty input leave the allocated buffer full of NULs. A
     *       one-row call can return null directly when its input is null.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Produces the result without builder growth or coordinate simulation.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Requires positive rows and cycle arithmetic within {@code int} bounds. Very large inputs can
     *       overflow the cycle or index updates.</li>
     * </ul>
     */
    record IndexCalcCycleBasedTraversal() implements LeetcodeProblem0006 {

        @Override
        public String convert(String s, int numRows) {
            if (numRows == 1 || s.length() <= numRows) return s;
            int n = s.length();
            char[] result = new char[n];
            int index = 0;
            int cycleLen = 2 * numRows - 2;

            for (int row = 0; row < numRows; row++) {
                for (int j = row; j < n; j += cycleLen) {
                    // append vertical
                    result[index++] = s.charAt(j);

                    // append diagonal element if not top or bottom row

                    int diagIndex = j + cycleLen - 2 * row;
                    if (row != 0 && row != numRows - 1 && diagIndex < n) {
                        result[index++] = s.charAt(diagIndex);
                    }

                }
            }
            return new String(result);
        }
    }
}
