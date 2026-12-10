package com.kaizenchandra.leetcode.solution.medium;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0005;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0005Test {

    private static final Solution0005.ManacherAlgo MANACHER = new Solution0005.ManacherAlgo();

    private static Stream<Named<LeetcodeProblem0005>> implementations() {
        return Stream.<LeetcodeProblem0005>of(
                        new Solution0005.BruteForce(),
                        new Solution0005.DynamicProg(),
                        new Solution0005.ExpandAroundCenter(),
                        MANACHER)
                .map(implementation -> Named.of(implementation.getClass().getSimpleName(), implementation));
    }

    private static Stream<Named<LeetcodeProblem0005>> emptyInputRejectingImplementations() {
        return implementations().filter(implementation -> implementation.getPayload() != MANACHER);
    }

    private static Stream<Arguments> uniqueLongestCases() {
        String repeated = "a".repeat(1_000);
        List<PalindromeCase> cases = List.of(
                new PalindromeCase("single character", "x", "x"),
                new PalindromeCase("shortest even palindrome", "aa", "aa"),
                new PalindromeCase("shortest odd palindrome longer than one", "aba", "aba"),
                new PalindromeCase("odd palindrome at the start", "racecarxyz", "racecar"),
                new PalindromeCase("even palindrome at the end", "xyzabccba", "abccba"),
                new PalindromeCase("even palindrome inside the input", "cbbd", "bb"),
                new PalindromeCase("longer palindrome after a shorter one", "abacdcax", "acdca"),
                new PalindromeCase("digits and literal # characters", "x#11#y", "#11#"),
                new PalindromeCase("BMP characters and spaces", "xé 中 éy", "é 中 é"),
                new PalindromeCase("long repeated input", repeated, repeated));

        return implementations().flatMap(implementation ->
                cases.stream().map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Arguments> tiedLongestCases() {
        List<TiedPalindromeCase> cases = List.of(
                new TiedPalindromeCase("overlapping odd palindromes", "babad", List.of("bab", "aba")),
                new TiedPalindromeCase("separate even palindromes", "abbaXdeed", List.of("abba", "deed")),
                new TiedPalindromeCase("matching endpoints with mismatched inner pair",
                        "abca", List.of("a", "b", "c")),
                new TiedPalindromeCase("characters differ by case", "Aa", List.of("A", "a")));

        return implementations().flatMap(implementation ->
                cases.stream().map(testCase -> arguments(implementation, testCase)));
    }

    private static String displayValue(String value) {
        int previewLength = 24;
        return value.length() <= previewLength
                ? "\"%s\"".formatted(value)
                : "\"%s…\" (%d chars)".formatted(value.substring(0, previewLength), value.length());
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("uniqueLongestCases")
    void longestPalindrome_uniqueLongestPalindrome_returnsLongestSubstring(
            LeetcodeProblem0005 implementation, PalindromeCase testCase) {
        assertEquals(testCase.expected(), implementation.longestPalindrome(testCase.input()));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("tiedLongestCases")
    void longestPalindrome_tiedLongestPalindromes_returnsOneOfThem(
            LeetcodeProblem0005 implementation, TiedPalindromeCase testCase) {
        String actual = implementation.longestPalindrome(testCase.input());

        assertTrue(testCase.expected().contains(actual),
                () -> "Expected one of %s but was \"%s\"".formatted(testCase.expected(), actual));
    }

    @Test
    void longestPalindrome_emptyInput_returnsEmptyStringForManacher() {
        assertEquals("", MANACHER.longestPalindrome(""));
    }

    @ParameterizedTest(name = "[{index}] {0} - empty input throws IndexOutOfBoundsException")
    @MethodSource("emptyInputRejectingImplementations")
    void longestPalindrome_emptyInput_throwsIndexOutOfBoundsException(
            LeetcodeProblem0005 implementation) {
        assertThrows(IndexOutOfBoundsException.class, () -> implementation.longestPalindrome(""));
    }

    @ParameterizedTest(name = "[{index}] {0} - null input throws NullPointerException")
    @MethodSource("implementations")
    void longestPalindrome_nullInput_throwsNullPointerException(LeetcodeProblem0005 implementation) {
        assertThrows(NullPointerException.class, () -> implementation.longestPalindrome(null));
    }

    private record PalindromeCase(String scenario, String input, String expected) {

        @Override
        public String toString() {
            return "%s [input=%s, expected=%s]".formatted(
                    scenario, displayValue(input), displayValue(expected));
        }
    }

    private record TiedPalindromeCase(String scenario, String input, List<String> expected) {

        @Override
        public String toString() {
            return "%s [input=%s, expected one of %s]".formatted(scenario, displayValue(input), expected);
        }
    }
}