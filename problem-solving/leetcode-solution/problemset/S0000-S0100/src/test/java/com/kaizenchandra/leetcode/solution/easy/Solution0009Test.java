package com.kaizenchandra.leetcode.solution.easy;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.function.IntPredicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0009Test {

    private static Stream<Arguments> palindromeCases() {
        List<PalindromeCase> cases = List.of(
                new PalindromeCase("zero", 0, true),
                new PalindromeCase("single digit", 7, true),
                new PalindromeCase("odd length", 12321, true),
                new PalindromeCase("even length with inner zeros", 1001, true),
                new PalindromeCase("largest int palindrome", 2_147_447_412, true),
                new PalindromeCase("negative with mirrored digits", -121, false),
                new PalindromeCase("positive with a trailing zero", 10, false),
                new PalindromeCase("equal ends with mismatched inner digits", 12341, false),
                new PalindromeCase("maximum int with an out-of-range reversal", Integer.MAX_VALUE, false),
                new PalindromeCase("minimum int", Integer.MIN_VALUE, false));

        return Stream.<Named<IntPredicate>>of(
                        Named.of("Solution", new Solution0009.Solution()::isPalindrome),
                        Named.of("StringComparison", new Solution0009.StringComparison()::isPalindrome),
                        Named.of("DigitComparison", new Solution0009.DigitComparison()::isPalindrome),
                        Named.of("HalfReversal", new Solution0009.HalfReversal()::isPalindrome))
                .flatMap(implementation -> cases.stream().map(testCase -> arguments(implementation, testCase)));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("palindromeCases")
    void isPalindrome_signedInteger_reportsPalindromeStatus(IntPredicate implementation, PalindromeCase testCase) {
        assertEquals(testCase.expected(), implementation.test(testCase.input()));
    }

    @ParameterizedTest(name = "[{index}] {0} [input={1}, expected={2}]")
    @CsvSource(textBlock = """
            zero,                              0,           0
            positive with trailing zeros,      1200,        21
            negative,                         -123,        -321
            positive reversal exceeds int,     1534236469,  1056389759
            negative reversal exceeds int,    -1534236469, -1056389759
            """)
    void reverseNumber_signedInteger_returnsReversedDigitsNarrowedToInt(String scenario, int input, int expected) {
        assertEquals(expected, new Solution0009.Solution().reverseNumber(input));
    }

    private record PalindromeCase(String scenario, int input, boolean expected) {

        @Override
        public String toString() {
            return "%s [input=%d, expected=%s]".formatted(scenario, input, expected);
        }
    }
}
