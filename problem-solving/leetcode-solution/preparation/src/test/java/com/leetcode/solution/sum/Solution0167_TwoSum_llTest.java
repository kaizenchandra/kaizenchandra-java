package com.leetcode.solution.sum;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0167_TwoSum_llTest {

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("pairInvocations")
    void twoSum_sortedValues_returnsOneBasedMatchingIndicesOrEmptyArray(
            BiFunction<int[], Integer, int[]> implementation, PairCase testCase) {
        assertArrayEquals(toArray(testCase.expected()), implementation.apply(toArray(testCase.values()), testCase.target()));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("implementations")
    void twoSum_nullInput_throwsNullPointerException(BiFunction<int[], Integer, int[]> implementation) {
        assertThrowsExactly(NullPointerException.class, () -> implementation.apply(null, 0));
    }

    private static Stream<Arguments> pairInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                new PairCase("empty input", List.of(), 0, List.of()),
                new PairCase("one value cannot be reused", List.of(3), 6, List.of()),
                new PairCase("equal values at distinct indices", List.of(0, 0), 0, List.of(1, 2)),
                new PairCase("outer positions yield a negative target", List.of(-6, -3, 0, 4), -2, List.of(1, 4)),
                new PairCase("the match excludes both endpoints", List.of(-5, 0, 4, 7, 11), 7, List.of(2, 4)),
                new PairCase("two negative values form the target", List.of(-9, -5, -2, 1), -7, List.of(2, 3)),
                new PairCase("no two distinct positions match", List.of(-2, 0, 3), 0, List.of())
        ).map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Named<BiFunction<int[], Integer, int[]>>> implementations() {
        return Stream.of(
                named("BruteForceSolution", new Solution0167_TwoSum_ll.BruteForceSolution()::twoSum),
                named("BinarySearchSolution", new Solution0167_TwoSum_ll.BinarySearchSolution()::twoSum),
                named("TwoPointerSolution", new Solution0167_TwoSum_ll.TwoPointerSolution()::twoSum)
        );
    }

    private static int[] toArray(List<Integer> values) {
        return values.stream().mapToInt(Integer::intValue).toArray();
    }

    private record PairCase(String scenario, List<Integer> values, int target, List<Integer> expected) {

        @Override
        public String toString() {
            return "%s [numbers=%s, target=%d, expected=%s]".formatted(scenario, values, target, expected);
        }
    }
}
