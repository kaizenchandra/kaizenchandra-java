package com.kaizenchandra.leetcode.solution.easy;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0001;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Named.named;

class Optimize0001Test {

    private static Stream<Arguments> matchingCases() {
        return forEachImplementation(
                new TwoSumCase("two elements in descending order",
                        List.of(7, 2), 9, new IndexPair(0, 1)),
                new TwoSumCase("the first and last elements form the pair",
                        List.of(3, 10, -4, 8), 11, new IndexPair(0, 3)),
                new TwoSumCase("two zeros at distinct indices",
                        List.of(0, 4, 0), 0, new IndexPair(0, 2)),
                new TwoSumCase("two negative values form the pair",
                        List.of(-8, -3, -5, 4), -8, new IndexPair(1, 2)),
                new TwoSumCase("minimum and maximum int values form the pair",
                        List.of(Integer.MIN_VALUE, Integer.MAX_VALUE), -1, new IndexPair(0, 1)),
                new TwoSumCase("several index pairs are valid",
                        List.of(3, 1, 1, 4, 2), 5,
                        new IndexPair(0, 4), new IndexPair(1, 3), new IndexPair(2, 3)));

    }

    private static Stream<Arguments> noMatchCases() {
        return forEachImplementation(
                new TwoSumCase("reusing one index would be required", List.of(3, 8), 6),
                new TwoSumCase("target falls between attainable sums", List.of(1, 4, 7, 11), 10)
        );
    }

    private static Stream<Arguments> insufficientInputCases() {
        return forEachImplementation(
                new TwoSumCase("null input", null, 0),
                new TwoSumCase("empty input", List.of(), 0),
                new TwoSumCase("single element", List.of(3), 6)
        );
    }

    private static Stream<Arguments> forEachImplementation(TwoSumCase... testCases) {
        return Stream.of(
                named("BruteForce", new Solution0001.BruteForce()),
                named("HashTable", new Solution0001.HashTable()),
                named("TwoPointer", new Solution0001.TwoPointer())
        ).flatMap(solution -> Arrays.stream(testCases)
                .map(testCase -> Arguments.of(solution, testCase)));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("matchingCases")
    void twoSum_matchingPairExists_returnsOriginalIndices(
            LeetcodeProblem0001 solution, TwoSumCase testCase
    ) {
        int[] nums = testCase.newInput();
        int[] indices = solution.twoSum(nums, testCase.target());

        assertNotNull(indices);
        assertEquals(2, indices.length);
        var actual = new IndexPair(
                Math.min(indices[0], indices[1]),
                Math.max(indices[0], indices[1])
        );
        assertTrue(testCase.expectedPairs().contains(actual),
                () -> "Expected one of " + testCase.expectedPairs()
                        + " but got " + Arrays.toString(indices));
        assertArrayEquals(testCase.newInput(), nums);
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("noMatchCases")
    void twoSum_noMatchingPair_returnsEmptyArray(
            LeetcodeProblem0001 solution, TwoSumCase testCase
    ) {
        int[] nums = testCase.newInput();

        assertArrayEquals(new int[0], solution.twoSum(nums, testCase.target()));
        assertArrayEquals(testCase.newInput(), nums);
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("insufficientInputCases")
    void twoSum_nullOrTooShort_returnsEmptyArray(
            LeetcodeProblem0001 solution, TwoSumCase testCase
    ) {
        assertArrayEquals(new int[0], solution.twoSum(testCase.newInput(), testCase.target()));
    }

    private record TwoSumCase(
            String scenario,
            List<Integer> nums,
            int target,
            List<IndexPair> expectedPairs
    ) {

        private TwoSumCase(String scenario, List<Integer> nums, int target, IndexPair... expectedPairs) {
            this(scenario, nums, target, List.of(expectedPairs));
        }

        private int[] newInput() {
            return nums == null ? null : nums.stream().mapToInt(Integer::intValue).toArray();
        }

        @Override
        public String toString() {
            return "%s [nums=%s, target=%d, expected=%s]"
                    .formatted(scenario, nums, target, expectedPairs);
        }
    }

    private record IndexPair(int first, int second) {

        @Override
        public String toString() {
            return "[" + first + ", " + second + "]";
        }
    }
}