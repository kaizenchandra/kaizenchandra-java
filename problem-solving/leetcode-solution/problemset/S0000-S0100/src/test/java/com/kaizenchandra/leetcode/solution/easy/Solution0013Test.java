package com.kaizenchandra.leetcode.solution.easy;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0013Test {

    private static Stream<Named<ToIntFunction<String>>> implementations() {
        return Stream.of(
                Named.of("Solution", new Solution0013.Solution()::romanToInt),
                Named.of("RightToLeft", new Solution0013.RightToLeft()::romanToInt),
                Named.of("TokenParsing", new Solution0013.TokenParsing()::romanToInt));
    }

    private static Stream<Arguments> numeralCases() {
        List<NumeralCase> cases = List.of(
                new NumeralCase("single symbol", "I", 1),
                new NumeralCase("repeated additive symbols", "III", 3),
                new NumeralCase("additive symbols of different values", "MDCCLXXVI", 1776),
                new NumeralCase("all four-style subtractive pairs", "CDXLIV", 444),
                new NumeralCase("all nine-style subtractive pairs", "CMXCIX", 999),
                new NumeralCase("mixed additive and subtractive symbols", "MCMXCIV", 1994),
                new NumeralCase("maximum canonical numeral", "MMMCMXCIX", 3999));

        return implementations().flatMap(implementation -> cases.stream()
                .map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Arguments> unknownSymbolCases() {
        return implementations().flatMap(implementation -> Stream.of(
                arguments(implementation, "lowercase symbol", "Vi", 'i'),
                arguments(implementation, "punctuation within a numeral", "X?V", '?'),
                arguments(implementation, "non-Roman BMP character", "IΩ", 'Ω')));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("numeralCases")
    void romanToInt_canonicalNumeral_returnsValue(ToIntFunction<String> implementation, NumeralCase testCase) {
        assertEquals(testCase.expected(), implementation.applyAsInt(testCase.input()));
    }

    @ParameterizedTest(name = "[{index}] {0} - empty string")
    @MethodSource("implementations")
    void romanToInt_emptyInput_returnsZero(ToIntFunction<String> implementation) {
        assertEquals(0, implementation.applyAsInt(""));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1} [input=\"{2}\", symbol={3}]")
    @MethodSource("unknownSymbolCases")
    void romanToInt_unknownSymbol_throwsWithSymbolInMessage(ToIntFunction<String> implementation,
                                                            String scenario, String input, char symbol) {
        var exception = assertThrows(IllegalArgumentException.class, () -> implementation.applyAsInt(input));
        assertEquals("Unknown Roman numeral symbol " + symbol, exception.getMessage());
    }

    @ParameterizedTest(name = "[{index}] {0} - null numeral")
    @MethodSource("implementations")
    void romanToInt_nullInput_throwsNullPointerException(ToIntFunction<String> implementation) {
        assertThrows(NullPointerException.class, () -> implementation.applyAsInt(null));
    }

    private record NumeralCase(String scenario, String input, int expected) {

        @Override
        public String toString() {
            return "%s [input=\"%s\", expected=%d]".formatted(scenario, input, expected);
        }
    }
}
