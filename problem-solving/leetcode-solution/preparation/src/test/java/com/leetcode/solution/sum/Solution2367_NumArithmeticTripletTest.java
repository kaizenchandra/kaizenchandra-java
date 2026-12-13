package com.leetcode.solution.sum;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.function.ToIntBiFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution2367_NumArithmeticTripletTest {

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("tripletInvocations")
    void arithmeticTriplets_increasingValues_countsTripletsWithExactGap(
            ToIntBiFunction<int[], Integer> implementation, TripletCase testCase) {
        int[] nums = testCase.nums().stream().mapToInt(Integer::intValue).toArray();
        assertEquals(testCase.expected(), implementation.applyAsInt(nums, testCase.diff()));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("implementations")
    void arithmeticTriplets_maximumInputLength_countsOverlappingTriplets(
            ToIntBiFunction<int[], Integer> implementation) {
        assertEquals(198, implementation.applyAsInt(IntStream.range(0, 200).toArray(), 1));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("implementations")
    void arithmeticTriplets_nullInput_throwsNullPointerException(ToIntBiFunction<int[], Integer> implementation) {
        assertThrowsExactly(NullPointerException.class, () -> implementation.applyAsInt(null, 1));
    }

    private static Stream<Arguments> tripletInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                new TripletCase("empty input", List.of(), 1, 0),
                new TripletCase("fewer than three potential indices", List.of(1, 3), 2, 0),
                new TripletCase("largest allowed gap reaches upper value bound", List.of(100, 150, 200), 50, 1),
                new TripletCase("only one of the two gaps matches", List.of(1, 3, 6), 2, 0),
                new TripletCase("matching indices can be nonadjacent", List.of(0, 1, 2, 3, 5, 6), 3, 1),
                new TripletCase("different triplets may share members", List.of(4, 7, 10, 13, 16), 3, 3),
                new TripletCase("both pointers must skip irrelevant values", List.of(0, 1, 4, 6, 7, 10), 3, 2)
        ).map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Named<ToIntBiFunction<int[], Integer>>> implementations() {
        return Stream.of(
                named("BruteForce", new Solution2367_NumArithmeticTriplet.BruteForce()::arithmeticTriplets),
                named("CompLookup", new Solution2367_NumArithmeticTriplet.CompLookup()::arithmeticTriplets),
                named("DirectAddressingBooleanArray",
                        new Solution2367_NumArithmeticTriplet.DirectAddressingBooleanArray()::arithmeticTriplets),
                named("TwoPointer", new Solution2367_NumArithmeticTriplet.TwoPointer()::arithmeticTriplets)
        );
    }

    private record TripletCase(String scenario, List<Integer> nums, int diff, int expected) {

        @Override
        public String toString() {
            return "%s [nums=%s, diff=%d, expected=%d]".formatted(scenario, nums, diff, expected);
        }
    }
}
