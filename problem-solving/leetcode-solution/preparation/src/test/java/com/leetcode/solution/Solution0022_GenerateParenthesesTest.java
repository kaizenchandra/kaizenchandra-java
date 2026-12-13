package com.leetcode.solution;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0022_GenerateParenthesesTest {

    @ParameterizedTest(name = "[{index}] {0} - n={1}, expected={2}")
    @MethodSource("generationInvocations")
    void generateParenthesis_pairCount_returnsEveryCombinationOnce(
            IntFunction<List<String>> implementation, int pairs, List<String> expected) {
        assertIterableEquals(expected, implementation.apply(pairs).stream().sorted().toList());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("implementations")
    void generateParenthesis_maximumPairCount_returnsAll1430UniqueBalancedCombinations(
            IntFunction<List<String>> implementation) {
        List<String> actual = implementation.apply(8);

        assertEquals(1_430, actual.size());
        assertEquals(1_430, actual.stream().distinct().count());
        assertTrue(actual.stream().allMatch(value -> value.length() == 16 && isBalanced(value)));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("implementations")
    void generateParenthesis_negativePairCount_returnsEmptyList(IntFunction<List<String>> implementation) {
        assertTrue(implementation.apply(-1).isEmpty());
    }

    @ParameterizedTest(name = "[{index}] prefix=\"{0}\", left={1}, right={2}, expected={3}")
    @MethodSource("partialPrefixes")
    void backtracking_partialPrefix_appendsCompletionsAndRestoresPrefix(
            String original, int left, int right, List<String> expected) {
        var prefix = new StringBuilder(original);
        var combinations = new ArrayList<String>();

        new Solution0022_GenerateParentheses.Solution().backtracking(combinations, prefix, left, right);

        assertIterableEquals(expected, combinations.stream().sorted().toList());
        assertEquals(original, prefix.toString());
    }

    private static Stream<Arguments> generationInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                arguments(implementation, 0, List.of("")),
                arguments(implementation, 1, List.of("()")),
                arguments(implementation, 3, List.of("((()))", "(()())", "(())()", "()(())", "()()()"))
        ));
    }

    private static Stream<Arguments> partialPrefixes() {
        return Stream.of(
                arguments("()", 0, 0, List.of("()")),
                arguments("(", 1, 2, List.of("(())", "()()")),
                arguments("((", 0, 2, List.of("(())"))
        );
    }

    private static Stream<Named<IntFunction<List<String>>>> implementations() {
        return Stream.of(
                named("Solution", new Solution0022_GenerateParentheses.Solution()::generateParenthesis),
                named("BruteForce", new Solution0022_GenerateParentheses.BruteForce()::generateParenthesis),
                named("BreadthFirst", new Solution0022_GenerateParentheses.BreadthFirst()::generateParenthesis),
                named("CatalanDynamicProgramming",
                        new Solution0022_GenerateParentheses.CatalanDynamicProgramming()::generateParenthesis)
        );
    }

    private static boolean isBalanced(String value) {
        int balance = 0;
        for (int index = 0; index < value.length(); index++) {
            char bracket = value.charAt(index);
            switch (bracket) {
                case '(' -> balance++;
                case ')' -> balance--;
                default -> {
                    return false;
                }
            }
            if (balance < 0) {
                return false;
            }
        }
        return balance == 0;
    }
}
