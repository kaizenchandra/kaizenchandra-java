package com.leetcode.solution.besttimetobuysellstock;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.function.ToIntFunction;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0032_LongestValidParenthesesTest {

    @ParameterizedTest(name = "[{index}] {0} - {1} [input=\"{2}\", expected={3}]")
    @MethodSource("substringInvocations")
    void longestValidParentheses_givenInput_returnsLengthOfLongestBalancedRun(
            ToIntFunction<String> implementation, String scenario, String input, int expected) {
        assertEquals(expected, implementation.applyAsInt(input));
    }

    private static Stream<Arguments> substringInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                arguments(implementation, "null input", null, 0),
                arguments(implementation, "empty input", "", 0),
                arguments(implementation, "single closing bracket", ")", 0),
                arguments(implementation, "no balanced substring", "))((", 0),
                arguments(implementation, "extra opening precedes the longest run", "(()", 2),
                arguments(implementation, "unmatched closers bound the longest run", ")()())", 4),
                arguments(implementation, "nested groups join adjacent groups", "()(())", 6),
                arguments(implementation, "balanced runs cannot cross a non-parenthesis", "()x(())", 4),
                arguments(implementation, "whitespace cannot separate a matching pair", "( )", 0)
        ));
    }

    private static Stream<Named<ToIntFunction<String>>> implementations() {
        return Stream.of(
                named("ScanSolution", new Solution0032_LongestValidParentheses.ScanSolution()::longestValidParentheses),
                named("StackBased", new Solution0032_LongestValidParentheses.StackBased()::longestValidParentheses),
                named("DynamicProgramming",
                        new Solution0032_LongestValidParentheses.DynamicProgramming()::longestValidParentheses),
                named("BruteForce", new Solution0032_LongestValidParentheses.BruteForce()::longestValidParentheses)
        );
    }
}
