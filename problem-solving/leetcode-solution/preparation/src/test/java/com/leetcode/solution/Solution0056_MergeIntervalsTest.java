package com.leetcode.solution;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0056_MergeIntervalsTest {

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("mergeInvocations")
    void merge_closedIntervals_returnsUnionAsDisjointIntervals(
            UnaryOperator<int[][]> implementation, MergeCase testCase) {
        int[][] actual = implementation.apply(toArray(testCase.intervals()));
        Arrays.sort(actual, Comparator.comparingInt(interval -> interval[0]));

        assertArrayEquals(toArray(testCase.expected()), actual);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("implementations")
    void merge_nullInput_throwsNullPointerException(UnaryOperator<int[][]> implementation) {
        assertThrowsExactly(NullPointerException.class, () -> implementation.apply(null));
    }

    private static Stream<Arguments> mergeInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                new MergeCase("no intervals", List.of(), List.of()),
                new MergeCase("single point", List.of(List.of(0, 0)), List.of(List.of(0, 0))),
                new MergeCase("reverse order with a gap",
                        List.of(List.of(4, 5), List.of(1, 3)), List.of(List.of(1, 3), List.of(4, 5))),
                new MergeCase("touching endpoints and an isolated point",
                        List.of(List.of(2, 5), List.of(1, 2), List.of(8, 8)), List.of(List.of(1, 5), List.of(8, 8))),
                new MergeCase("late interval joins previously disjoint ranges",
                        List.of(List.of(1, 3), List.of(7, 9), List.of(3, 7)), List.of(List.of(1, 9))),
                new MergeCase("nested intervals, equal starts and duplicates",
                        List.of(List.of(-2, 4), List.of(-2, 6), List.of(0, 1), List.of(-2, 6)),
                        List.of(List.of(-2, 6))),
                new MergeCase("sparse coordinates spanning the signed int range",
                        List.of(List.of(Integer.MAX_VALUE, Integer.MAX_VALUE), List.of(Integer.MIN_VALUE, -1),
                                List.of(-1, 0)),
                        List.of(List.of(Integer.MIN_VALUE, 0), List.of(Integer.MAX_VALUE, Integer.MAX_VALUE)))
        ).map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Named<UnaryOperator<int[][]>>> implementations() {
        return Stream.of(
                named("Solution", new Solution0056_MergeIntervals.Solution()::merge),
                named("Sorting", new Solution0056_MergeIntervals.Sorting()::merge),
                named("ConnectedComponents", new Solution0056_MergeIntervals().new ConnectedComponents()::merge),
                named("SweepLine", new Solution0056_MergeIntervals.SweepLine()::merge),
                named("BruteForce", new Solution0056_MergeIntervals.BruteForce()::merge)
        );
    }

    private static int[][] toArray(List<List<Integer>> intervals) {
        return intervals.stream().map(interval -> new int[]{interval.get(0), interval.get(1)}).toArray(int[][]::new);
    }

    private record MergeCase(String scenario, List<List<Integer>> intervals, List<List<Integer>> expected) {

        @Override
        public String toString() {
            return "%s [intervals=%s, expected=%s]".formatted(scenario, intervals, expected);
        }
    }
}
