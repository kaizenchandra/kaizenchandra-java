package com.leetcode.solution;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0004;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0004_MedianOfTwoSortedArraysTest {

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("medianInvocations")
    void findMedianSortedArrays_sortedInputsWithAtLeastOneElement_returnsMedian(
            LeetcodeProblem0004 implementation, MedianCase testCase) {
        assertEquals(testCase.expected(),
                implementation.findMedianSortedArrays(toArray(testCase.first()), toArray(testCase.second())));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("validationInvocations")
    void findMedianSortedArrays_missingInputs_throwsExpectedExceptionWithMessage(
            LeetcodeProblem0004 implementation, ValidationCase testCase) {
        Executable call = () -> implementation.findMedianSortedArrays(
                toArray(testCase.first()), toArray(testCase.second()));

        assertEquals(testCase.message(), assertThrowsExactly(testCase.exceptionType(), call).getMessage());
    }

    @Test
    void findMedian_firstArrayLonger_returnsMedian() {
        assertEquals(3.0, new Solution0004_MedianOfTwoSortedArrays.BinarySearch()
                .findMedian(new int[]{1, 3, 4, 5}, new int[]{2}));
    }

    private static Stream<Arguments> medianInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                new MedianCase("one combined value", List.of(), List.of(5), 5.0),
                new MedianCase("second array empty", List.of(-4, -1), List.of(), -2.5),
                new MedianCase("equal lengths and a fractional median", List.of(1, 3), List.of(2, 4), 2.5),
                new MedianCase("first array shorter with all values above the median", List.of(9), List.of(0, 1, 3, 4), 3.0),
                new MedianCase("second array shorter with all values below the median", List.of(3, 5, 7), List.of(0), 4.0),
                new MedianCase("duplicate values straddle the midpoint", List.of(0, 2, 2), List.of(2, 9), 2.0),
                new MedianCase("both extremes straddle zero", List.of(Integer.MIN_VALUE), List.of(Integer.MAX_VALUE), -0.5),
                new MedianCase("positive midpoint sum would overflow an int",
                        List.of(Integer.MAX_VALUE), List.of(Integer.MAX_VALUE), Integer.MAX_VALUE),
                new MedianCase("negative midpoint sum would underflow an int",
                        List.of(Integer.MIN_VALUE), List.of(Integer.MIN_VALUE), Integer.MIN_VALUE)
        ).map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Arguments> validationInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                new ValidationCase(null, List.of(1), NullPointerException.class, "nums1 must not be null"),
                new ValidationCase(List.of(1), null, NullPointerException.class, "nums2 must not be null"),
                new ValidationCase(List.of(), List.of(), IllegalArgumentException.class,
                        "At least one input array must be non-empty")
        ).map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Named<LeetcodeProblem0004>> implementations() {
        return Stream.of(
                named("ConcatenateAndSort", new Solution0004_MedianOfTwoSortedArrays.ConcatenateAndSort()),
                named("TwoPointerMerge", new Solution0004_MedianOfTwoSortedArrays.TwoPointerMerge()),
                named("OptimizedMergeSortWithoutExtraArray",
                        new Solution0004_MedianOfTwoSortedArrays.OptimizedMergeSortWithoutExtraArray()),
                named("BinarySearch", new Solution0004_MedianOfTwoSortedArrays.BinarySearch()),
                named("KthElement", new Solution0004_MedianOfTwoSortedArrays.KthElement()),
                named("ValueBinarySearch", new Solution0004_MedianOfTwoSortedArrays.ValueBinarySearch())
        );
    }

    private static int[] toArray(List<Integer> values) {
        return values == null ? null : values.stream().mapToInt(Integer::intValue).toArray();
    }

    private record MedianCase(String scenario, List<Integer> first, List<Integer> second, double expected) {

        @Override
        public String toString() {
            return "%s [nums1=%s, nums2=%s, expected=%s]".formatted(scenario, first, second, expected);
        }
    }

    private record ValidationCase(
            List<Integer> first, List<Integer> second, Class<? extends RuntimeException> exceptionType, String message) {

        @Override
        public String toString() {
            return "nums1=%s, nums2=%s, throws %s".formatted(first, second, exceptionType.getSimpleName());
        }
    }
}
