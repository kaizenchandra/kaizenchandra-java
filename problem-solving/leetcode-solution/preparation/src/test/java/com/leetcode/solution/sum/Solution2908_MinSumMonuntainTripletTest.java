package com.leetcode.solution.sum;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.List;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution2908_MinSumMonuntainTripletTest {

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("minimumInvocations")
    void minimumSum_givenValues_returnsLeastMountainSumOrMinusOne(
            ToIntFunction<int[]> implementation, MountainCase testCase) {
        int[] nums = testCase.nums().stream().mapToInt(Integer::intValue).toArray();
        assertEquals(testCase.expected(), implementation.applyAsInt(nums));
    }

    @ParameterizedTest(name = "[{index}] {0} - 50 values")
    @MethodSource("implementations")
    void minimumSum_maximumInputLength_findsMountainAtEnd(ToIntFunction<int[]> implementation) {
        int[] nums = new int[50];
        Arrays.fill(nums, 1);
        nums[48] = 50;

        assertEquals(52, implementation.applyAsInt(nums));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("implementations")
    void minimumSum_nullInput_throwsNullPointerException(ToIntFunction<int[]> implementation) {
        assertThrowsExactly(NullPointerException.class, () -> implementation.applyAsInt(null));
    }

    private static Stream<Arguments> minimumInvocations() {
        return implementations().flatMap(implementation ->
                mountainCases().map(testCase -> arguments(implementation, testCase)));
    }

    static Stream<MountainCase> mountainCases() {
        return Stream.of(
                new MountainCase("exactly three values form a mountain", List.of(1, 5, 2), 8),
                new MountainCase("equal shoulders are allowed", List.of(2, 3, 2), 7),
                new MountainCase("left shoulder cannot equal the peak", List.of(4, 4, 1), -1),
                new MountainCase("right shoulder cannot equal the peak", List.of(1, 4, 4), -1),
                new MountainCase("decreasing values never form a peak", List.of(6, 4, 2, 1), -1),
                new MountainCase("valley without an interior peak", List.of(6, 5, 4, 3, 4, 5), -1),
                new MountainCase("cheapest mountain skips adjacent values", List.of(5, 4, 8, 7, 10, 2), 13),
                new MountainCase("minimum value is left of the cheapest peak", List.of(9, 1, 5, 6, 2, 8), 8),
                new MountainCase("a global minimum may be used on either side", List.of(1, 5, 1, 3, 2), 6)
        );
    }

    private static Stream<Named<ToIntFunction<int[]>>> implementations() {
        return Stream.of(
                named("BruteForce", new Solution2908_MinSumMonuntainTriplet.BruteForce()::minimumSum),
                named("MiddleElementEnumeration",
                        new Solution2908_MinSumMonuntainTriplet.MiddleElementEnumeration()::minimumSum),
                named("PrefixSuffixSum", new Solution2908_MinSumMonuntainTriplet.PrefixSuffixSum()::minimumSum),
                named("RunningPrefixMinSuffixMin",
                        new Solution2908_MinSumMonuntainTriplet.RunningPrefixMinSuffixMin()::minimumSum)
        );
    }

    record MountainCase(String scenario, List<Integer> nums, int expected) {

        @Override
        public String toString() {
            return "%s [nums=%s, expected=%d]".formatted(scenario, nums, expected);
        }
    }
}
