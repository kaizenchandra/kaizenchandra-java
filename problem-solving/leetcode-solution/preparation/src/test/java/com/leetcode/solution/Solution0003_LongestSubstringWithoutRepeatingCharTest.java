package com.leetcode.solution;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0003;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0003_LongestSubstringWithoutRepeatingCharTest {

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("substringInvocations")
    void lengthOfLongestSubstring_nonNullInput_returnsLongestContiguousDistinctLength(
            LeetcodeProblem0003 implementation, SubstringCase testCase) {
        assertEquals(testCase.expected(), implementation.lengthOfLongestSubstring(testCase.input()));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("implementations")
    void lengthOfLongestSubstring_nullInput_throwsNullPointerException(LeetcodeProblem0003 implementation) {
        assertThrowsExactly(NullPointerException.class, () -> implementation.lengthOfLongestSubstring(null));
    }

    private static Stream<Arguments> substringInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                new SubstringCase("empty input", "", 0),
                new SubstringCase("single character", "a", 1),
                new SubstringCase("all characters repeat", "bbbbb", 1),
                new SubstringCase("latest repeated character is before the window", "abba", 2),
                new SubstringCase("longest window ends at the last character", "pwwkew", 3),
                new SubstringCase("longest window is at the start", "abcdaaa", 4),
                new SubstringCase("case, digit, whitespace and punctuation are distinct", "aA1 !a", 5),
                new SubstringCase("BMP characters and high char values", "é中Ω\uFFFFé", 4),
                new SubstringCase("maximum length with a repeating alphabet", "abc".repeat(16_666) + "ab", 3)
        ).map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Named<LeetcodeProblem0003>> implementations() {
        return Stream.of(
                named("BooleanArray", new Solution0003_LongestSubstringWithoutRepeatingChar.BooleanArray()),
                named("IntegerArray", new Solution0003_LongestSubstringWithoutRepeatingChar.IntegerArray()),
                named("SetSolution", new Solution0003_LongestSubstringWithoutRepeatingChar.SetSolution()),
                named("MapSolution", new Solution0003_LongestSubstringWithoutRepeatingChar.MapSolution()),
                named("BruteForce", new Solution0003_LongestSubstringWithoutRepeatingChar.BruteForce())
        );
    }

    private record SubstringCase(String scenario, String input, int expected) {

        @Override
        public String toString() {
            String displayInput = input.length() > 20 ? "length " + input.length() : "\"" + input + "\"";
            return "%s [input=%s, expected=%d]".formatted(scenario, displayInput, expected);
        }
    }
}
