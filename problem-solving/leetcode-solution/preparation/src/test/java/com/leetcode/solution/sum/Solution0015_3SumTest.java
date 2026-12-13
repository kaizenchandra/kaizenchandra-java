package com.leetcode.solution.sum;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0015_3SumTest {

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("tripletInvocations")
    void threeSum_givenValues_returnsDistinctZeroSumTriplets(
            Function<int[], List<List<Integer>>> implementation, TripletCase testCase) {
        int[] values = testCase.nums().stream().mapToInt(Integer::intValue).toArray();
        List<List<Integer>> actual = implementation.apply(values);

        assertEquals(testCase.expected().size(), actual.size());
        assertEquals(testCase.expected(), new HashSet<>(actual.stream()
                .map(triplet -> triplet.stream().sorted().toList()).toList()));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("implementations")
    void threeSum_nullInput_throwsNullPointerException(Function<int[], List<List<Integer>>> implementation) {
        assertThrowsExactly(NullPointerException.class, () -> implementation.apply(null));
    }

    private static Stream<Arguments> tripletInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                new TripletCase("empty array", List.of(), Set.of()),
                new TripletCase("requires three distinct positions", List.of(-2, 1), Set.of()),
                new TripletCase("only positive values", List.of(4, 3, 2, 1), Set.of()),
                new TripletCase("minimum length with a match", List.of(3, -3, 0), Set.of(List.of(-3, 0, 3))),
                new TripletCase("extra zeroes produce a single triplet", List.of(0, 0, 0, 0), Set.of(List.of(0, 0, 0))),
                new TripletCase("multiple distinct triplets with duplicate candidates",
                        List.of(-1, 0, 1, 2, -1, -4), Set.of(List.of(-1, -1, 2), List.of(-1, 0, 1))),
                new TripletCase("repeated value at the high end of the triplet",
                        List.of(-4, 1, 2, 2, 2), Set.of(List.of(-4, 2, 2))),
                new TripletCase("overflow cannot create a zero sum",
                        List.of(Integer.MIN_VALUE, -1, 1, Integer.MAX_VALUE, Integer.MIN_VALUE, 0),
                        Set.of(List.of(Integer.MIN_VALUE, 1, Integer.MAX_VALUE), List.of(-1, 0, 1)))
        ).map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Named<Function<int[], List<List<Integer>>>>> implementations() {
        return Stream.of(
                named("Solution", new Solution0015_3Sum.Solution()::threeSum),
                named("Solution1", new Solution0015_3Sum.Solution1()::threeSum),
                named("BruteForce", new Solution0015_3Sum.BruteForce()::threeSum),
                named("Hashing", new Solution0015_3Sum.Hashing()::threeSum),
                named("BinarySearch", new Solution0015_3Sum.BinarySearch()::threeSum),
                named("FrequencyCounting", new Solution0015_3Sum.FrequencyCounting()::threeSum)
        );
    }

    private record TripletCase(String scenario, List<Integer> nums, Set<List<Integer>> expected) {

        @Override
        public String toString() {
            return "%s [nums=%s, expected=%s]".formatted(scenario, nums, expected);
        }
    }
}
