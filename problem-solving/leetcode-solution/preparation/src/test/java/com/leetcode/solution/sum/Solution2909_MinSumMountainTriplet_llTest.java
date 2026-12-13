package com.leetcode.solution.sum;

import com.leetcode.solution.sum.Solution2908_MinSumMonuntainTripletTest.MountainCase;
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

class Solution2909_MinSumMountainTriplet_llTest {

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("minimumInvocations")
    void minimumSum_givenValues_returnsLeastMountainSumOrMinusOne(
            ToIntFunction<int[]> implementation, MountainCase testCase) {
        int[] nums = testCase.nums().stream().mapToInt(Integer::intValue).toArray();
        assertEquals(testCase.expected(), implementation.applyAsInt(nums));
    }

    @ParameterizedTest(name = "[{index}] {0} - 100000 values")
    @MethodSource("implementations")
    void minimumSum_maximumInputLength_findsNonAdjacentShoulders(ToIntFunction<int[]> implementation) {
        int[] nums = new int[100_000];
        Arrays.fill(nums, 2);
        nums[0] = 1;
        nums[50_000] = 3;
        nums[99_999] = 1;

        assertEquals(4, implementation.applyAsInt(nums));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("implementations")
    void minimumSum_nullInput_throwsNullPointerException(ToIntFunction<int[]> implementation) {
        assertThrowsExactly(NullPointerException.class, () -> implementation.applyAsInt(null));
    }

    private static Stream<Arguments> minimumInvocations() {
        return implementations().flatMap(implementation -> Stream.concat(
                Solution2908_MinSumMonuntainTripletTest.mountainCases(),
                Stream.of(new MountainCase("largest possible valid mountain sum",
                        List.of(99_999_999, 100_000_000, 99_999_999), 299_999_998))
        ).map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Named<ToIntFunction<int[]>>> implementations() {
        return Stream.of(
                named("RunningPrefixMinSuffixMinArray",
                        new Solution2909_MinSumMountainTriplet_ll.RunningPrefixMinSuffixMinArray()::minimumSum),
                named("GlobalMinPartitioning",
                        new Solution2909_MinSumMountainTriplet_ll.GlobalMinPartitioning()::minimumSum)
        );
    }
}
