package com.leetcode.solution;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0014_LongestCommonPrefixTest {

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("prefixInvocations")
    void longestCommonPrefix_nonNullWords_returnsSharedPrefix(
            Function<String[], String> implementation, PrefixCase testCase) {
        assertEquals(testCase.expected(), implementation.apply(testCase.words().toArray(String[]::new)));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("invalidInputInvocations")
    void longestCommonPrefix_nullArrayOrOnlyWord_throwsNullPointerException(
            Function<String[], String> implementation, String scenario, String[] words) {
        assertThrowsExactly(NullPointerException.class, () -> implementation.apply(words));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("implementations")
    void longestCommonPrefix_unsortedWords_preservesCallerOrder(Function<String[], String> implementation) {
        String[] words = {"flow", "flight", "flower"};
        String[] originalOrder = words.clone();

        implementation.apply(words);

        assertArrayEquals(originalOrder, words);
    }

    private static Stream<Arguments> prefixInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                new PrefixCase("no words", List.of(), ""),
                new PrefixCase("one word", List.of("solo"), "solo"),
                new PrefixCase("identical words", List.of("same", "same"), "same"),
                new PrefixCase("shortest word is first and fully shared", List.of("fl", "flower", "flight"), "fl"),
                new PrefixCase("shortest word is in the middle", List.of("flower", "flow", "flowing"), "flow"),
                new PrefixCase("shortest word is last and fully shared", List.of("flower", "flowing", "flo"), "flo"),
                new PrefixCase("empty word ends the prefix", List.of("abc", "", "ab"), ""),
                new PrefixCase("later word shortens an existing prefix", List.of("flower", "flow", "flight"), "fl"),
                new PrefixCase("equal length differs at last character", List.of("cabin", "cable"), "cab"),
                new PrefixCase("upper and lower case diverge", List.of("Ab", "ab"), ""),
                new PrefixCase("common substring begins after the first character", List.of("xab", "yab"), ""),
                new PrefixCase("BMP characters, punctuation and whitespace match", List.of("é中! 1", "é中! 2"), "é中! ")
        ).map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Arguments> invalidInputInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                arguments(implementation, "null array", null),
                arguments(implementation, "null only word", new String[]{null})
        ));
    }

    private static Stream<Named<Function<String[], String>>> implementations() {
        return Stream.of(
                named("HorizontalScanning", new Solution0014_LongestCommonPrefix.HorizontalScanning()::longestCommonPrefix),
                named("VerticalScanning", new Solution0014_LongestCommonPrefix.VerticalScanning()::longestCommonPrefix),
                named("DivideAndConquer", new Solution0014_LongestCommonPrefix.DivideAndConquer()::longestCommonPrefix),
                named("DivideAndConquer.BinarySearch",
                        new Solution0014_LongestCommonPrefix.DivideAndConquer.BinarySearch()::longestCommonPrefix),
                named("BinarySearch", new Solution0014_LongestCommonPrefix.BinarySearch()::longestCommonPrefix),
                named("Sorting", new Solution0014_LongestCommonPrefix.Sorting()::longestCommonPrefix),
                named("Trie", new Solution0014_LongestCommonPrefix.Trie()::longestCommonPrefix)
        );
    }

    private record PrefixCase(String scenario, List<String> words, String expected) {

        @Override
        public String toString() {
            return "%s [words=%s, expected=\"%s\"]".formatted(scenario, words, expected);
        }
    }
}
