package com.leetcode.solution.jumpgame;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0055_JumpGameTest {

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("jumpInvocations")
    void canJump_nonNegativeJumpLengths_reportsWhetherLastIndexIsReachable(
            Implementation implementation, JumpCase testCase) {
        int[] nums = testCase.nums().stream().mapToInt(Integer::intValue).toArray();

        assertEquals(testCase.expected(), implementation.canJump().test(nums));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("implementations")
    void canJump_longInputWithSingleZeroBarrier_cannotReachPastBarrier(Implementation implementation) {
        int[] nums = new int[10_000];
        Arrays.fill(nums, 1);
        nums[9_998] = 0;

        assertFalse(implementation.canJump().test(nums));
    }

    @ParameterizedTest(name = "[{index}] {0} - empty input returns {1}")
    @MethodSource("emptyInputInvocations")
    void canJump_emptyInput_returnsImplementationSpecificResult(
            Implementation implementation, boolean expected) {
        assertEquals(expected, implementation.canJump().test(new int[0]));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("implementations")
    void canJump_nullInput_throwsNullPointerException(Implementation implementation) {
        assertThrowsExactly(NullPointerException.class, () -> implementation.canJump().test(null));
    }

    private static Stream<Arguments> emptyInputInvocations() {
        return implementations().map(implementation -> arguments(implementation, implementation.emptyResult()));
    }

    private static Stream<Arguments> jumpInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                new JumpCase("single zero starts on the last index", List.of(0), true),
                new JumpCase("starting zero blocks the first jump", List.of(0, 1), false),
                new JumpCase("initial jump lands exactly on the last index", List.of(2, 0, 0), true),
                new JumpCase("a shorter first jump reaches a better position", List.of(2, 3, 0, 0, 1), true),
                new JumpCase("a zero blocks every path", List.of(3, 2, 1, 0, 4), false),
                new JumpCase("successive jumps extend reach one step at a time", List.of(1, 1, 1, 0), true),
                new JumpCase("a jump can overshoot the end", List.of(10, 0, 0), true)
        ).map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Implementation> implementations() {
        return Stream.of(
                new Implementation("Solution", new Solution0055_JumpGame.Solution()::canJump, true),
                new Implementation("Solution2", new Solution0055_JumpGame.Solution2()::canJump, false)
        );
    }

    private record Implementation(String name, Predicate<int[]> canJump, boolean emptyResult) {

        @Override
        public String toString() {
            return name;
        }
    }

    private record JumpCase(String scenario, List<Integer> nums, boolean expected) {

        @Override
        public String toString() {
            return "%s [nums=%s, expected=%s]".formatted(scenario, nums, expected);
        }
    }
}
