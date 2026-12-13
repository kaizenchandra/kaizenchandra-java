package com.leetcode.solution;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0053_MaximumSubarrayTest {

    private static Stream<Named<ToIntFunction<int[]>>> implementations() {
        return Stream.of(
                named("Solution", new Solution0053_MaximumSubarray.Solution()::maxSubArray),
                named("BruteForce", new Solution0053_MaximumSubarray.BruteForce()::maxSubArray),
                named("PrefixMinimum", new Solution0053_MaximumSubarray.PrefixMinimum()::maxSubArray),
                named("DivideAndConquer", new Solution0053_MaximumSubarray.DivideAndConquer()::maxSubArray)
        );
    }

    private static Stream<Arguments> resultInvocations() {
        return implementations().flatMap(implementation ->
                subarrayCases().map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Arguments> invalidInputInvocations() {
        return implementations().flatMap(implementation ->
                invalidInputCases().map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<SubarrayCase> subarrayCases() {
        return Stream.of(
                new SubarrayCase("single element at the lower int limit",
                        List.of(Integer.MIN_VALUE), Integer.MIN_VALUE),
                new SubarrayCase("all negative values favor the least negative element", List.of(-8, -2, -5), -2),
                new SubarrayCase("zero beats its negative neighbors", List.of(-2, 0, -1), 0),
                new SubarrayCase("all positive duplicates contribute to the sum", List.of(2, 2, 2), 6),
                new SubarrayCase("best subarray is a prefix", List.of(5, 2, -10, -3), 7),
                new SubarrayCase("best subarray restarts after a loss", List.of(-8, 2, -4, 3, 4), 7),
                new SubarrayCase("best interior subarray includes a negative value",
                        List.of(-2, 1, -3, 4, -1, 2, 1, -5, 4), 6),
                new SubarrayCase("sum reaches the upper int limit",
                        List.of(Integer.MAX_VALUE - 1, 1), Integer.MAX_VALUE)
        );
    }

    private static Stream<InvalidInputCase> invalidInputCases() {
        return Stream.of(
                new InvalidInputCase("null array", null, NullPointerException.class),
                new InvalidInputCase("empty array", List.of(), ArrayIndexOutOfBoundsException.class),
                new InvalidInputCase("maximum sum exceeds the int limit",
                        List.of(Integer.MAX_VALUE, 1), ArithmeticException.class)
        );
    }

    private static int[] toArray(List<Integer> values) {
        return values == null ? null : values.stream().mapToInt(Integer::intValue).toArray();
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("resultInvocations")
    void maxSubArray_nonEmptyInput_returnsLargestContiguousSum(
            ToIntFunction<int[]> implementation, SubarrayCase testCase) {
        int actual = implementation.applyAsInt(toArray(testCase.values()));

        assertEquals(testCase.expectedSum(), actual);
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("invalidInputInvocations")
    void maxSubArray_missingValuesOrUnrepresentableSum_throwsExpectedException(
            ToIntFunction<int[]> implementation, InvalidInputCase testCase) {
        int[] values = toArray(testCase.values());

        assertThrowsExactly(testCase.expectedException(), () -> implementation.applyAsInt(values));
    }

    private record SubarrayCase(String scenario, List<Integer> values, int expectedSum) {

        @Override
        public String toString() {
            return "%s [nums=%s, expected sum=%d]".formatted(scenario, values, expectedSum);
        }
    }

    private record InvalidInputCase(
            String scenario, List<Integer> values, Class<? extends RuntimeException> expectedException) {

        @Override
        public String toString() {
            return "%s [nums=%s, expected exception=%s]"
                    .formatted(scenario, values, expectedException.getSimpleName());
        }
    }
}
