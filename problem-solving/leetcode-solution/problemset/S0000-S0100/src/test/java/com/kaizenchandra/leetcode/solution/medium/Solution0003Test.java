package com.kaizenchandra.leetcode.solution.medium;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0003;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0003Test {

    private static Stream<Arguments> substringCases() {
        char[] allCodeUnits = new char[Character.MAX_VALUE + 1];
        for (int value = 0; value < allCodeUnits.length; value++) {
            allCodeUnits[value] = (char) value;
        }

        List<SubstringCase> cases = List.of(
                new SubstringCase("empty input", "", 0),
                new SubstringCase("single character", "x", 1),
                new SubstringCase("all distinct, mixed input", "aA1! ", 5),
                new SubstringCase("all characters identical", "aaaa", 1),
                new SubstringCase("maximum at start", "abcdeee", 5),
                new SubstringCase("maximum in middle", "abcbdeff", 5),
                new SubstringCase("maximum at end", "dvdf", 3),
                new SubstringCase("repeat before window", "abba", 2),
                new SubstringCase("repeated BMP character", "é中ßΩé", 4),
                new SubstringCase("full char range", new String(allCodeUnits), allCodeUnits.length)
        );

        return implementations()
                .flatMap(implementation -> cases.stream().map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Named<LeetcodeProblem0003>> implementations() {
        return Stream.<LeetcodeProblem0003>of(
                new Solution0003.BooleanArray(),
                new Solution0003.IntegerArray(),
                new Solution0003.SetSolution(),
                new Solution0003.MapSolution()
        ).map(implementation -> Named.of(implementation.getClass().getSimpleName(), implementation));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("substringCases")
    void lengthOfLongestSubstring_nonNullInput_returnsLongestDistinctSubstringLength(
            LeetcodeProblem0003 implementation, SubstringCase testCase) {
        assertEquals(testCase.expectedLength(), implementation.lengthOfLongestSubstring(testCase.input()));
    }

    @ParameterizedTest(name = "[{index}] {0} - input=null throws NullPointerException")
    @MethodSource("implementations")
    void lengthOfLongestSubstring_nullInput_throwsNullPointerException(LeetcodeProblem0003 implementation) {
        assertThrows(NullPointerException.class, () -> implementation.lengthOfLongestSubstring(null));
    }

    private record SubstringCase(String scenario, String input, int expectedLength) {

        @Override
        public String toString() {
            String displayedInput = input.length() <= 32
                    ? "\"%s\"".formatted(input)
                    : "%d UTF-16 code units".formatted(input.length());
            return "%s [input=%s, expected=%d]".formatted(scenario, displayedInput, expectedLength);
        }
    }
}


