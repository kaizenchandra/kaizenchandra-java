package com.leetcode.solution.sum;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.function.ToIntBiFunction;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0016_3SumClosestTest {

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("closestInvocations")
    void threeSumClosest_atLeastThreeValues_returnsClosestSum(
            ToIntBiFunction<int[], Integer> implementation, ClosestCase testCase) {
        assertEquals(testCase.expected(), implementation.applyAsInt(toArray(testCase.values()), testCase.target()));
    }

    @ParameterizedTest(name = "[{index}] {0} - values={1}")
    @MethodSource("tooFewValues")
    void threeSumClosest_fewerThanThreeValues_throwsIllegalArgumentExceptionWithMessage(
            ToIntBiFunction<int[], Integer> implementation, List<Integer> values) {
        var exception = assertThrowsExactly(IllegalArgumentException.class,
                () -> implementation.applyAsInt(toArray(values), 0));

        assertEquals("At least three values are required", exception.getMessage());
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("exceptionInvocations")
    void threeSumClosest_nullInputOrUnrepresentableSum_throwsExpectedException(
            ToIntBiFunction<int[], Integer> implementation, String scenario, int[] nums,
            Class<? extends RuntimeException> exceptionType) {
        assertThrowsExactly(exceptionType, () -> implementation.applyAsInt(nums, 0));
    }

    private static Stream<Arguments> closestInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                new ClosestCase("exact match", List.of(4, 0, -2, 1, 3), 2, 2),
                new ClosestCase("closest sum above target", List.of(-1, 2, 1, -4), 1, 2),
                new ClosestCase("target above every sum", List.of(1, 2, 3, 4), 20, 9),
                new ClosestCase("target below every sum", List.of(4, 3, 2, 1), -20, 6),
                new ClosestCase("all values are equal", List.of(0, 0, 0), 1, 0),
                new ClosestCase("equal distances select the smaller sum", List.of(2, -2, 0, 0), 1, 0),
                new ClosestCase("distance from signed int limit needs long arithmetic",
                        List.of(1, 2, 3, Integer.MAX_VALUE), Integer.MIN_VALUE, 6),
                new ClosestCase("extreme values cancel to an exact sum",
                        List.of(Integer.MIN_VALUE, Integer.MAX_VALUE, 2), 1, 1)
        ).map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Arguments> tooFewValues() {
        return implementations().flatMap(implementation -> Stream.of(
                arguments(implementation, List.of()),
                arguments(implementation, List.of(1, 2))
        ));
    }

    private static Stream<Arguments> exceptionInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                arguments(implementation, "null array", null, NullPointerException.class),
                arguments(implementation, "sum above int range",
                        new int[]{Integer.MAX_VALUE, 1, 2}, ArithmeticException.class),
                arguments(implementation, "sum below int range",
                        new int[]{Integer.MIN_VALUE, -1, -2}, ArithmeticException.class)
        ));
    }

    private static Stream<Named<ToIntBiFunction<int[], Integer>>> implementations() {
        return Stream.of(
                named("Solution0016_3SumClosest", new Solution0016_3SumClosest()::threeSumClosest),
                named("Solution", new Solution0016_3SumClosest.Solution()::threeSumClosest),
                named("OptimizeSolution", new Solution0016_3SumClosest.OptimizeSolution()::threeSumClosest),
                named("BruteForce", new Solution0016_3SumClosest.BruteForce()::threeSumClosest),
                named("BinarySearch", new Solution0016_3SumClosest.BinarySearch()::threeSumClosest),
                named("FrequencyCounting", new Solution0016_3SumClosest.FrequencyCounting()::threeSumClosest),
                named("OrderedPairSums", new Solution0016_3SumClosest.OrderedPairSums()::threeSumClosest)
        );
    }

    private static int[] toArray(List<Integer> values) {
        return values.stream().mapToInt(Integer::intValue).toArray();
    }

    private record ClosestCase(String scenario, List<Integer> values, int target, int expected) {

        @Override
        public String toString() {
            return "%s [nums=%s, target=%d, expected=%d]".formatted(scenario, values, target, expected);
        }
    }
}
