package com.kaizenchandra.leetcode.solution.hard;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0004;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Named.named;

class Solution0004Test {

    private static final Solution0004.BinarySearch BINARY_SEARCH =
            new Solution0004.BinarySearch();

    private static Stream<Arguments> medianTestCases() {
        return Stream.of(
                new Solution0004.TwoPointerMerge(),
                new Solution0004.OptimizedMergeSortWithoutExtraArray(),
                BINARY_SEARCH
        ).flatMap(implementation -> medianCases().map(testCase -> Arguments.of(
                named(implementation.getClass().getSimpleName(), implementation), testCase)));
    }

    private static Stream<MedianCase> medianCases() {
        return Stream.of(
                new MedianCase("first array empty, one value", List.of(), List.of(7), 7.0),
                new MedianCase("second array empty, one zero", List.of(0), List.of(), 0.0),
                new MedianCase("one empty array, even total length",
                        List.of(), List.of(-8, -4, -1, 2), -2.5),
                new MedianCase("shorter first array lies below the second",
                        List.of(1, 2), List.of(3, 4, 5, 6, 7), 4.0),
                new MedianCase("shorter second array lies below the first",
                        List.of(-2, 1, 4, 8), List.of(-6, -5), -0.5),
                new MedianCase("shorter second array lies above the first",
                        List.of(-6, -5, -2, 1), List.of(4, 8), -0.5),
                new MedianCase("equal-length interleaved arrays",
                        List.of(1, 3), List.of(2, 4), 2.5),
                new MedianCase("duplicate values span the middle",
                        List.of(-3, 2, 2), List.of(2, 2, 9), 2.0),
                new MedianCase("opposite integer limits",
                        List.of(Integer.MIN_VALUE), List.of(Integer.MAX_VALUE), -0.5));
    }

    private static Stream<Arguments> nullArgumentCases() {
        return Stream.of(
                Arguments.of("nums1 must not be null", null, new int[]{1}),
                Arguments.of("nums2 must not be null", new int[]{1}, null)
        );
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("medianTestCases")
    void findMedianSortedArrays_sortedInputs_returnsMedian(
            LeetcodeProblem0004 implementation, MedianCase testCase) {
        int[] nums1 = testCase.nums1().stream().mapToInt(Integer::intValue).toArray();
        int[] nums2 = testCase.nums2().stream().mapToInt(Integer::intValue).toArray();

        assertEquals(testCase.expectedMedian(), implementation.findMedianSortedArrays(nums1, nums2));
    }

    @ParameterizedTest(name = "[{index}] BinarySearch - {0}")
    @MethodSource("nullArgumentCases")
    void findMedianSortedArrays_nullArgument_throwsWithArgumentName(
            String expectedMessage, int[] nums1, int[] nums2) {
        var exception = assertThrows(NullPointerException.class,
                () -> BINARY_SEARCH.findMedianSortedArrays(nums1, nums2));

        assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void findMedianSortedArrays_bothArraysEmpty_throwsWithNonEmptyRequirement() {
        var exception = assertThrows(IllegalArgumentException.class,
                () -> BINARY_SEARCH.findMedianSortedArrays(new int[0], new int[0]));

        assertEquals("At least one input array must be non-empty", exception.getMessage());
    }

    private record MedianCase(
            String scenario, List<Integer> nums1, List<Integer> nums2, double expectedMedian) {

        private MedianCase {
            nums1 = List.copyOf(nums1);
            nums2 = List.copyOf(nums2);
        }

        @Override
        public String toString() {
            return "%s [nums1=%s, nums2=%s, expected median=%s]"
                    .formatted(scenario, nums1, nums2, expectedMedian);
        }
    }
}