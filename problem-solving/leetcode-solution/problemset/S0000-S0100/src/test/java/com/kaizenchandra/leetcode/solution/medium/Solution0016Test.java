package com.kaizenchandra.leetcode.solution.medium;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.function.ToIntBiFunction;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0016Test {

    private static Stream<Implementation> implementations() {
        return Stream.of(
                new Implementation("Solution", new Solution0016.Solution()::threeSumClosest, true),
                new Implementation("BruteForce", new Solution0016.BruteForce()::threeSumClosest, false),
                new Implementation("BinarySearch", new Solution0016.BinarySearch()::threeSumClosest, true));
    }

    private static Stream<Implementation> sortingImplementations() {
        return implementations().filter(Implementation::sortsInput);
    }

    private static Stream<Arguments> closestSumCases() {
        List<ClosestSumCase> cases = List.of(
                new ClosestSumCase("only one triplet", List.of(4, -2, 1), -10, 3),
                new ClosestSumCase("nearest sum is above target", List.of(-1, 2, 1, -4), 1, 2),
                new ClosestSumCase("nearest sum is below target", List.of(0, 2, 4, 7), 7, 6),
                new ClosestSumCase("exact match at zero", List.of(9, -8, 7, 2, -1), 0, 0),
                new ClosestSumCase("duplicate values can fill two positions", List.of(-1, -1, -1, -1, 2), 1, 0),
                new ClosestSumCase("tied sums return the smaller one", List.of(6, 0, 0, 0), 3, 0),
                new ClosestSumCase("minimum int is a valid sum", List.of(1, -1, Integer.MIN_VALUE),
                        0, Integer.MIN_VALUE),
                new ClosestSumCase("maximum int is an exact match", List.of(Integer.MAX_VALUE, 1, -1, 0),
                        Integer.MAX_VALUE, Integer.MAX_VALUE),
                new ClosestSumCase("in-range sum is closer than an out-of-range sum",
                        List.of(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, 1),
                        Integer.MAX_VALUE, Integer.MAX_VALUE - 1),
                new ClosestSumCase("distance can exceed the int range", List.of(Integer.MIN_VALUE, 0, 1, 2),
                        Integer.MAX_VALUE, 3));

        return implementations().flatMap(implementation ->
                cases.stream().map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Arguments> shortInputCases() {
        List<List<Integer>> inputs = List.of(List.of(), List.of(4), List.of(-1, 1));
        return implementations().flatMap(implementation ->
                inputs.stream().map(input -> arguments(implementation, input)));
    }

    private static Stream<Arguments> overflowCases() {
        return implementations().flatMap(implementation -> Stream.of(
                arguments(implementation, List.of(Integer.MAX_VALUE, 0, 1, -4), Integer.MAX_VALUE),
                arguments(implementation, List.of(Integer.MIN_VALUE, 0, -1, 4), Integer.MIN_VALUE)));
    }

    private static int[] toArray(List<Integer> values) {
        return values.stream().mapToInt(Integer::intValue).toArray();
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("closestSumCases")
    void threeSumClosest_validInput_returnsClosestSum(Implementation implementation, ClosestSumCase testCase) {
        assertEquals(testCase.expected(),
                implementation.operation().applyAsInt(toArray(testCase.values()), testCase.target()));
    }

    @ParameterizedTest(name = "[{index}] {0} - sorts unsorted input in place")
    @MethodSource("sortingImplementations")
    void threeSumClosest_unsortedInput_sortsInPlace(Implementation implementation) {
        int[] input = {3, -1, 0, 2};

        implementation.operation().applyAsInt(input, 1);

        assertArrayEquals(new int[]{-1, 0, 2, 3}, input);
    }

    @ParameterizedTest(name = "[{index}] {0} - input {1} has fewer than three values")
    @MethodSource("shortInputCases")
    void threeSumClosest_fewerThanThreeValues_throwsWithMinimumLengthMessage(
            Implementation implementation, List<Integer> values) {
        int[] input = toArray(values);

        var exception = assertThrows(IllegalArgumentException.class,
                () -> implementation.operation().applyAsInt(input, 0));

        assertEquals("At least three values are required", exception.getMessage());
    }

    @ParameterizedTest(name = "[{index}] {0} - input {1} with target {2} has an out-of-range closest sum")
    @MethodSource("overflowCases")
    void threeSumClosest_closestSumOutsideIntRange_throwsArithmeticException(
            Implementation implementation, List<Integer> values, int target) {
        int[] input = toArray(values);

        assertThrows(ArithmeticException.class, () -> implementation.operation().applyAsInt(input, target));
    }

    @ParameterizedTest(name = "[{index}] {0} - null input throws NullPointerException")
    @MethodSource("implementations")
    void threeSumClosest_nullInput_throwsNullPointerException(Implementation implementation) {
        assertThrows(NullPointerException.class, () -> implementation.operation().applyAsInt(null, 0));
    }

    private record Implementation(String name, ToIntBiFunction<int[], Integer> operation, boolean sortsInput) {

        @Override
        public String toString() {
            return name;
        }
    }

    private record ClosestSumCase(String scenario, List<Integer> values, int target, int expected) {

        @Override
        public String toString() {
            return "%s [input=%s, target=%d, expected=%d]".formatted(scenario, values, target, expected);
        }
    }
}
