package com.kaizenchandra.leetcode.solution.easy;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0014Test {

    private static Stream<Named<Function<String[], String>>> implementations() {
        return Stream.of(
                Named.of("HorizontalScanning", new Solution0014.HorizontalScanning()::longestCommonPrefix),
                Named.of("VerticalScanning", new Solution0014.VerticalScanning()::longestCommonPrefix),
                Named.of("DivideAndConquer", new Solution0014.DivideAndConquer()::longestCommonPrefix),
                Named.of("BinarySearch", new Solution0014.BinarySearch()::longestCommonPrefix),
                Named.of("Sorting", new Solution0014.Sorting()::longestCommonPrefix),
                Named.of("Trie", new Solution0014.Trie()::longestCommonPrefix));
    }

    private static Stream<Arguments> prefixCases() {
        List<PrefixCase> cases = List.of(
                new PrefixCase("empty array", List.of(), ""),
                new PrefixCase("one nonempty string", List.of("solo"), "solo"),
                new PrefixCase("empty first string", List.of("", "flower"), ""),
                new PrefixCase("empty later string", List.of("flower", ""), ""),
                new PrefixCase("no matching first character", List.of("a", "b"), ""),
                new PrefixCase("shared prefix of different lengths", List.of("flower", "flow", "flight"), "fl"),
                new PrefixCase("first string is the full prefix", List.of("app", "apple", "apply"), "app"),
                new PrefixCase("later string is the full prefix", List.of("alphabet", "alpine", "al"), "al"),
                new PrefixCase("duplicate strings", List.of("same", "same"), "same"),
                new PrefixCase("case-sensitive comparison", List.of("Car", "car"), ""),
                new PrefixCase("digits and punctuation", List.of("v2.1", "v2.2"), "v2."),
                new PrefixCase("leading spaces", List.of("  alpha", "  beta"), "  "),
                new PrefixCase("BMP characters", List.of("é中a", "é中b", "é中字"), "é中"));

        return implementations().flatMap(implementation -> cases.stream()
                .map(testCase -> arguments(implementation, testCase)));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("prefixCases")
    void longestCommonPrefix_stringArray_returnsLongestPrefixWithoutReorderingInput(
            Function<String[], String> implementation, PrefixCase testCase) {
        String[] input = testCase.words().toArray(String[]::new);

        assertEquals(testCase.expected(), implementation.apply(input));
        assertIterableEquals(testCase.words(), Arrays.asList(input));
    }

    @ParameterizedTest(name = "[{index}] {0} - null array")
    @MethodSource("implementations")
    void longestCommonPrefix_nullArray_throwsNullPointerException(Function<String[], String> implementation) {
        assertThrows(NullPointerException.class, () -> implementation.apply(null));
    }

    private record PrefixCase(String scenario, List<String> words, String expected) {

        @Override
        public String toString() {
            List<String> quotedWords = words.stream().map(word -> "\"" + word + "\"").toList();
            return "%s [words=%s, expected=\"%s\"]".formatted(scenario, quotedWords, expected);
        }
    }
}
