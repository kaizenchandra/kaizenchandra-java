package com.kaizenchandra.leetcode.solution.medium;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Collections;
import java.util.List;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0011Test {

    private static Stream<Named<ToIntFunction<int[]>>> implementations() {
        return Stream.of(
                Named.of("BruteForce", new Solution0011.BruteForce()::maxArea),
                Named.of("TwoPointers", new Solution0011.TwoPointers()::maxArea),
                Named.of("Solution", new Solution0011.Solution()::maxArea),
                Named.of("SortByHeight", new Solution0011.SortByHeight()::maxArea));
    }

    private static Stream<Arguments> areaCases() {
        List<AreaCase> cases = List.of(
                new AreaCase("empty array", List.of(), 0),
                new AreaCase("single wall", List.of(8), 0),
                new AreaCase("two unequal walls", List.of(2, 5), 2),
                new AreaCase("zero limiting height", List.of(0, 5), 0),
                new AreaCase("equal heights", List.of(4, 4, 4, 4), 12),
                new AreaCase("increasing heights", List.of(1, 2, 3, 4, 5), 6),
                new AreaCase("decreasing heights", List.of(5, 4, 3, 2, 1), 6),
                new AreaCase("both outer walls limit the area", List.of(1, 3, 2, 5, 1), 6),
                new AreaCase("wide optimum in mixed heights", List.of(1, 8, 6, 2, 5, 4, 8, 3, 7), 49),
                new AreaCase("large area with high walls", Collections.nCopies(1_000, 10_000), 9_990_000));

        return implementations().flatMap(implementation -> cases.stream()
                .map(testCase -> arguments(implementation, testCase)));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("areaCases")
    void maxArea_nonNegativeHeights_returnsLargestAreaWithoutReorderingInput(
            ToIntFunction<int[]> implementation, AreaCase testCase) {
        int[] original = testCase.heights().stream().mapToInt(Integer::intValue).toArray();
        int[] input = original.clone();

        assertEquals(testCase.expected(), implementation.applyAsInt(input));
        assertArrayEquals(original, input);
    }

    @ParameterizedTest(name = "[{index}] {0} - null heights")
    @MethodSource("implementations")
    void maxArea_nullHeights_throwsNullPointerException(ToIntFunction<int[]> implementation) {
        assertThrows(NullPointerException.class, () -> implementation.applyAsInt(null));
    }

    private record AreaCase(String scenario, List<Integer> heights, int expected) {

        @Override
        public String toString() {
            List<Integer> sample = heights.subList(0, Math.min(heights.size(), 10));
            return "%s [walls=%d, first heights=%s, expected=%d]".formatted(scenario, heights.size(), sample, expected);
        }
    }
}
