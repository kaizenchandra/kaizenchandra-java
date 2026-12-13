package com.leetcode.solution.sum;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0018_4SumTest {

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("quadrupletInvocations")
    void fourSum_givenValues_returnsDistinctQuadrupletsMatchingTarget(
            Supplier<BiFunction<int[], Integer, List<List<Integer>>>> implementation, QuadrupletCase testCase) {
        int[] nums = testCase.nums().stream().mapToInt(Integer::intValue).toArray();
        List<List<Integer>> actual = implementation.get().apply(nums, testCase.target());

        assertCombinations(testCase.expected(), actual);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("implementations")
    void fourSum_secondCallOnSameInstance_usesNewValuesAndTarget(
            Supplier<BiFunction<int[], Integer, List<List<Integer>>>> implementation) {
        var solve = implementation.get();
        var first = solve.apply(new int[]{0, 0, 0, 0}, 0);
        assertCombinations(Set.of(List.of(0, 0, 0, 0)), first);

        var second = solve.apply(new int[]{2, 2, 2, 2}, 8);

        assertCombinations(Set.of(List.of(2, 2, 2, 2)), second);
    }

    @Test
    void fourSum_nullInputToSolution2_returnsEmptyList() {
        assertTrue(new Solution0018_4Sum.Solution2().fourSum(null, 0).isEmpty());
    }

    @ParameterizedTest(name = "[{index}] nums={0}, target={1}, start={2}, k={3}, expected={4}")
    @MethodSource("kSumCases")
    void kSum_sortedSuffix_returnsDistinctMatchingCombinations(
            List<Integer> nums, long target, int start, int k, Set<List<Integer>> expected) {
        int[] values = nums.stream().mapToInt(Integer::intValue).toArray();
        var solution = new Solution0018_4Sum().new Solution3();

        assertCombinations(expected, solution.kSum(values, target, start, k));
    }

    @ParameterizedTest(name = "[{index}] nums={0}, target={1}, start={2}, expected={3}")
    @MethodSource("twoSumCases")
    void twoSum_sortedSuffix_usesLongArithmeticAndReturnsDistinctMatchingPairs(
            List<Integer> nums, long target, int start, Set<List<Integer>> expected) {
        int[] values = nums.stream().mapToInt(Integer::intValue).toArray();
        var solution = new Solution0018_4Sum().new Solution3();

        assertCombinations(expected, solution.twoSum(values, target, start));
    }

    private static Stream<Arguments> quadrupletInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                new QuadrupletCase("fewer than four values", List.of(0, 0, 0), 0, Set.of()),
                new QuadrupletCase("empty array", List.of(), 0, Set.of()),
                new QuadrupletCase("exactly four values", List.of(5, 3, -2, 0), 6, Set.of(List.of(-2, 0, 3, 5))),
                new QuadrupletCase("duplicate values produce one result", List.of(2, 2, 2, 2, 2), 8,
                        Set.of(List.of(2, 2, 2, 2))),
                new QuadrupletCase("several distinct zero-sum results", List.of(1, 0, -1, 0, -2, 2), 0,
                        Set.of(List.of(-2, -1, 1, 2), List.of(-2, 0, 0, 2), List.of(-1, 0, 0, 1))),
                new QuadrupletCase("negative target with a match", List.of(0, -1, -4, -3, -2), -8,
                        Set.of(List.of(-4, -3, -1, 0))),
                new QuadrupletCase("a wrapped int sum would falsely match",
                        List.of(1_000_000_000, 1_000_000_000, 1_000_000_000, 1_000_000_000), -294_967_296, Set.of()),
                new QuadrupletCase("large opposite values cancel to zero",
                        List.of(1_000_000_000, -1_000_000_000, 1_000_000_000, -1_000_000_000), 0,
                        Set.of(List.of(-1_000_000_000, -1_000_000_000, 1_000_000_000, 1_000_000_000)))
        ).map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Arguments> kSumCases() {
        return Stream.of(
                arguments(List.of(-4, -1, 0, 1, 2, 3), 2L, 1, 3, Set.of(List.of(-1, 0, 3), List.of(-1, 1, 2))),
                arguments(List.of(1, 2, 3), 3L, 3, 2, Set.of()),
                arguments(List.of(1, 2, 3), 10L, 0, 3, Set.of())
        );
    }

    private static Stream<Arguments> twoSumCases() {
        return Stream.of(
                arguments(List.of(-2, 0, 0, 1, 1, 2, 3), 2L, 1, Set.of(List.of(0, 2), List.of(1, 1))),
                arguments(List.of(1, 2, 3), 10L, 0, Set.of()),
                arguments(List.of(1_500_000_000, 1_500_000_000), 3_000_000_000L, 0,
                        Set.of(List.of(1_500_000_000, 1_500_000_000)))
        );
    }

    private static Stream<Named<Supplier<BiFunction<int[], Integer, List<List<Integer>>>>>> implementations() {
        return Stream.of(
                named("Solution", () -> new Solution0018_4Sum().new Solution()::fourSum),
                named("Solution2", () -> new Solution0018_4Sum.Solution2()::fourSum),
                named("Solution3", () -> new Solution0018_4Sum().new Solution3()::fourSum)
        );
    }

    private static void assertCombinations(Set<List<Integer>> expected, List<List<Integer>> actual) {
        assertEquals(expected.size(), actual.size());
        assertEquals(expected, new HashSet<>(actual.stream()
                .map(values -> values.stream().sorted().toList()).toList()));
    }

    private record QuadrupletCase(String scenario, List<Integer> nums, int target, Set<List<Integer>> expected) {

        @Override
        public String toString() {
            return "%s [nums=%s, target=%d, expected=%s]".formatted(scenario, nums, target, expected);
        }
    }
}
