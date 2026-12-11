package com.kaizenchandra.leetcode.solution.medium;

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

class Solution0008Test {

    private static Stream<Named<ToIntFunction<String>>> implementations() {
        return Stream.of(
                Named.of("Optimize", new Solution0008.Optimize()::myAtoi),
                Named.of("LongAccumulator", new Solution0008.LongAccumulator()::myAtoi),
                Named.of("RegexParsing", new Solution0008.RegexParsing()::myAtoi));
    }

    private static Stream<Arguments> parsingCases() {
        List<ParseCase> cases = List.of(
                new ParseCase("unsigned number", "42", 42),
                new ParseCase("spaces, plus sign and leading zeros", "   +00042", 42),
                new ParseCase("negative number with suffix", "-42 words", -42),
                new ParseCase("stops at decimal point", "3.14", 3),
                new ParseCase("stops at a non-ASCII digit", "7٢", 7),
                new ParseCase("negative zero", "-000", 0),
                new ParseCase("empty string", "", 0),
                new ParseCase("spaces only", "   ", 0),
                new ParseCase("sign only", "+", 0),
                new ParseCase("multiple signs", "+-12", 0),
                new ParseCase("space after sign", "- 12", 0),
                new ParseCase("leading tab", "\t42", 0),
                new ParseCase("leading non-ASCII digit", "٢7", 0),
                new ParseCase("leading word", "words 987", 0),
                new ParseCase("maximum int", "2147483647", Integer.MAX_VALUE),
                new ParseCase("minimum int", "-2147483648", Integer.MIN_VALUE),
                new ParseCase("one above maximum", "2147483648", Integer.MAX_VALUE),
                new ParseCase("one below minimum", "-2147483649", Integer.MIN_VALUE),
                new ParseCase("magnitude beyond long range", "-999999999999999999999999", Integer.MIN_VALUE));

        return implementations().flatMap(implementation -> cases.stream()
                .map(testCase -> arguments(implementation, testCase)));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("parsingCases")
    void myAtoi_nonNullInput_returnsParsedOrClampedValue(ToIntFunction<String> implementation, ParseCase testCase) {
        assertEquals(testCase.expected(), implementation.applyAsInt(testCase.input()));
    }

    @ParameterizedTest(name = "[{index}] {0} - null input")
    @MethodSource("implementations")
    void myAtoi_nullInput_throwsNullPointerException(ToIntFunction<String> implementation) {
        assertThrows(NullPointerException.class, () -> implementation.applyAsInt(null));
    }

    private record ParseCase(String scenario, String input, int expected) {

        @Override
        public String toString() {
            return "%s [input=\"%s\", expected=%d]".formatted(scenario, input.replace("\t", "\\t"), expected);
        }
    }
}
