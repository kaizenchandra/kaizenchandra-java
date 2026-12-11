package com.kaizenchandra.leetcode.solution.hard;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.function.BiPredicate;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0010Test {

    private static Stream<Named<BiPredicate<String, String>>> implementations() {
        return Stream.of(
                Named.of("BruteForce", new Solution0010.BruteForce()::isMatch),
                Named.of("Backtracking", new Solution0010.Backtracking()::isMatch),
                Named.of("DynamicProg", new Solution0010.DynamicProg()::isMatch),
                Named.of("BottomUpDynamicProgramming", new Solution0010.BottomUpDynamicProgramming()::isMatch),
                Named.of("OptimizeSolution", new Solution0010.OptimizeSolution()::isMatch));
    }

    private static Stream<Arguments> matchingCases() {
        List<MatchCase> cases = List.of(
                new MatchCase("identical literals", "abc", "abc", true),
                new MatchCase("literal mismatch", "abc", "abd", false),
                new MatchCase("pattern matches only a prefix", "aa", "a", false),
                new MatchCase("text ends before a required atom", "ab", "abc", false),
                new MatchCase("empty text and pattern", "", "", true),
                new MatchCase("empty pattern with text remaining", "a", "", false),
                new MatchCase("empty text with a required atom", "", "a*b", false),
                new MatchCase("empty text with optional atoms", "", "a*b*.*", true),
                new MatchCase("dot matches one BMP character", "é", ".", true),
                new MatchCase("dot cannot consume two characters", "ab", ".", false),
                new MatchCase("skip or repeat starred atoms", "aab", "c*a*b", true),
                new MatchCase("star leaves a character for a required literal", "aaa", "a*a", true),
                new MatchCase("wildcard star before a matching suffix", "abcd", ".*d", true),
                new MatchCase("wildcard star before a missing suffix", "ab", ".*c", false),
                new MatchCase("literal star cannot consume a different character", "ab", "a*", false));

        return implementations().flatMap(implementation -> cases.stream()
                .map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Arguments> nullArgumentCases() {
        return implementations().flatMap(implementation -> Stream.of(
                arguments(implementation, "null text", null, "a"),
                arguments(implementation, "null pattern", "a", null)));
    }

    private static Stream<SuffixCase> suffixCases() {
        return Stream.of(
                new SuffixCase("ignore earlier text and pattern", "xaab", "zc*a*b", 1, 1, true),
                new SuffixCase("suffixes differ", "xab", "zac", 1, 1, false),
                new SuffixCase("empty text suffix with optional atom", "a", "ab*", 1, 1, true),
                new SuffixCase("empty pattern suffix with text remaining", "ab", "a", 1, 1, false));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("matchingCases")
    void isMatch_supportedPattern_reportsFullStringMatch(BiPredicate<String, String> implementation,
                                                         MatchCase testCase) {
        assertEquals(testCase.expected(), implementation.test(testCase.text(), testCase.pattern()));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("nullArgumentCases")
    void isMatch_nullArgument_throwsNullPointerException(BiPredicate<String, String> implementation,
                                                         String scenario, String text, String pattern) {
        assertThrows(NullPointerException.class, () -> implementation.test(text, pattern));
    }

    @Test
    void isMatch_javaRegexWithDanglingStar_throwsPatternSyntaxException() {
        assertThrows(PatternSyntaxException.class, () -> new Solution0010.BruteForce().isMatch("a", "*a"));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("suffixCases")
    void backtrack_validOffsets_matchesSuffixes(SuffixCase testCase) {
        Boolean[][] memo = new Boolean[testCase.text().length() + 1][testCase.pattern().length() + 1];
        assertEquals(testCase.expected(), new Solution0010.DynamicProg().backtrack(
                testCase.text(), testCase.pattern(), testCase.textIndex(), testCase.patternIndex(), memo));
    }

    private record MatchCase(String scenario, String text, String pattern, boolean expected) {

        @Override
        public String toString() {
            return "%s [text=\"%s\", pattern=\"%s\", expected=%s]".formatted(scenario, text, pattern, expected);
        }
    }

    private record SuffixCase(String scenario, String text, String pattern,
                              int textIndex, int patternIndex, boolean expected) {

        @Override
        public String toString() {
            return "%s [text=\"%s\" at %d, pattern=\"%s\" at %d, expected=%s]"
                    .formatted(scenario, text, textIndex, pattern, patternIndex, expected);
        }
    }
}
