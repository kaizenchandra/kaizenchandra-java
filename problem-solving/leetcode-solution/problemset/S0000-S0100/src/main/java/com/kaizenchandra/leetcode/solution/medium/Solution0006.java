package com.kaizenchandra.leetcode.solution.medium;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0006;

import java.util.Objects;

public class Solution0006 {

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
