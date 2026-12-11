package com.kaizenchandra.leetcode.solution.medium;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.function.IntFunction;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0012Test {

    private static Stream<Arguments> romanCases() {
        List<RomanCase> cases = List.of(
                new RomanCase("minimum value", 1, "I"),
                new RomanCase("repeated ones", 3, "III"),
                new RomanCase("subtractive four", 4, "IV"),
                new RomanCase("subtractive nine", 9, "IX"),
                new RomanCase("subtractive forty", 40, "XL"),
                new RomanCase("subtractive ninety", 90, "XC"),
                new RomanCase("subtractive four hundred", 400, "CD"),
                new RomanCase("subtractive nine hundred", 900, "CM"),
                new RomanCase("five symbols and repeated ones", 58, "LVIII"),
                new RomanCase("empty hundreds and ones places", 2040, "MMXL"),
                new RomanCase("repeated symbols across places", 3888, "MMMDCCCLXXXVIII"),
                new RomanCase("maximum value", 3999, "MMMCMXCIX"));

        return Stream.<Named<IntFunction<String>>>of(
                        Named.of("Solution", new Solution0012.Solution()::intToRoman),
                        Named.of("PlaceValueLookup", new Solution0012.PlaceValueLookup()::intToRoman),
                        Named.of("DigitByDigit", new Solution0012.DigitByDigit()::intToRoman))
                .flatMap(implementation -> cases.stream().map(testCase -> arguments(implementation, testCase)));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("romanCases")
    void intToRoman_valueInRange_returnsCanonicalNumeral(IntFunction<String> implementation, RomanCase testCase) {
        assertEquals(testCase.expected(), implementation.apply(testCase.input()));
    }

    private record RomanCase(String scenario, int input, String expected) {

        @Override
        public String toString() {
            return "%s [input=%d, expected=\"%s\"]".formatted(scenario, input, expected);
        }
    }
}
