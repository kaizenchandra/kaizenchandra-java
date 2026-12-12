package com.kaizenchandra.leetcode.solution.medium;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toSet;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0015Test {

    private static Stream<Implementation> implementations() {
        Solution0015 solution = new Solution0015();
        return Stream.of(
                new Implementation("Solution", solution.new Solution()::threeSum, true),
                new Implementation("Optimize", new Solution0015.Optimize()::threeSum, true),
                new Implementation("BruteForce", new Solution0015.BruteForce()::threeSum, false),
                new Implementation("Hashing", new Solution0015.Hashing()::threeSum, false),
                new Implementation("BinarySearch", new Solution0015.BinarySearch()::threeSum, true),
                new Implementation("FrequencyCounting", new Solution0015.FrequencyCounting()::threeSum, false));
    }

    private static Stream<Implementation> sortingImplementations() {
        return implementations().filter(Implementation::sortsInput);
    }

    private static Stream<Arguments> tripletCases() {
        List<TripletCase> cases = List.of(
                new TripletCase("empty input", List.of(), Set.of()),
                new TripletCase("one zero", List.of(0), Set.of()),
                new TripletCase("two zeros", List.of(0, 0), Set.of()),
                new TripletCase("exactly three values sum to zero", List.of(3, -1, -2),
                        Set.of(List.of(-2, -1, 3))),
                new TripletCase("a value cannot be reused from the same index", List.of(-2, 0, 1), Set.of()),
                new TripletCase("sorted positive values", List.of(1, 2, 3, 4), Set.of()),
                new TripletCase("negative values", List.of(-1, -2, -3), Set.of()),
                new TripletCase("reverse-sorted values with several solutions", List.of(3, 2, 1, 0, -1, -2),
                        Set.of(List.of(-2, -1, 3), List.of(-2, 0, 2), List.of(-1, 0, 1))),
                new TripletCase("duplicates yield each valid triplet once",
                        List.of(2, 0, -2, 2, -2, 0, 0, -1, -1, 1, 1),
                        Set.of(List.of(-2, 0, 2), List.of(-2, 1, 1), List.of(-1, -1, 2),
                                List.of(-1, 0, 1), List.of(0, 0, 0))),
                new TripletCase("integer bounds form a valid triplet",
                        List.of(Integer.MAX_VALUE, 1, Integer.MIN_VALUE),
                        Set.of(List.of(Integer.MIN_VALUE, 1, Integer.MAX_VALUE))),
                new TripletCase("positive sum would wrap to zero",
                        List.of(2, Integer.MAX_VALUE, Integer.MAX_VALUE), Set.of()),
                new TripletCase("negative sum would wrap to zero",
                        List.of(0, Integer.MIN_VALUE, Integer.MIN_VALUE), Set.of()));

        return implementations().flatMap(implementation ->
                cases.stream().map(testCase -> arguments(implementation, testCase)));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("tripletCases")
    void threeSum_intArray_returnsUniqueZeroSumTriplets(Implementation implementation, TripletCase testCase) {
        int[] input = testCase.values().stream().mapToInt(Integer::intValue).toArray();
        List<List<Integer>> actual = implementation.operation().apply(input);

        Set<List<Integer>> normalized = actual.stream()
                .map(triplet -> triplet.stream().sorted().toList())
                .collect(toSet());

        assertEquals(testCase.expected(), normalized);
        assertEquals(normalized.size(), actual.size(), () -> "Duplicate triplets in " + actual);
    }

    @ParameterizedTest(name = "[{index}] {0} - sorts unsorted input in place")
    @MethodSource("sortingImplementations")
    void threeSum_unsortedInput_sortsInPlace(Implementation implementation) {
        int[] input = {3, -1, 2, -2};

        implementation.operation().apply(input);

        assertArrayEquals(new int[]{-2, -1, 2, 3}, input);
    }

    @ParameterizedTest(name = "[{index}] {0} - null input throws NullPointerException")
    @MethodSource("implementations")
    void threeSum_nullInput_throwsNullPointerException(Implementation implementation) {
        assertThrows(NullPointerException.class, () -> implementation.operation().apply(null));
    }

    private record Implementation(
            String name, Function<int[], List<List<Integer>>> operation, boolean sortsInput) {

        @Override
        public String toString() {
            return name;
        }
    }

    private record TripletCase(String scenario, List<Integer> values, Set<List<Integer>> expected) {

        @Override
        public String toString() {
            return "%s [input=%s, expected triplets=%d]".formatted(scenario, values, expected.size());
        }
    }
}
