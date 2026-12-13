package com.leetcode.solution;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0020_ValidParanthesisTest {

    @ParameterizedTest(name = "[{index}] {0} - {1}, expected={3}")
    @MethodSource("bracketInvocations")
    void isValid_nonNullInput_reportsWhetherBracketsAreBalanced(
            Predicate<String> implementation, String scenario, String input, boolean expected) {
        assertEquals(expected, implementation.test(input));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("implementations")
    void isValid_nullInput_throwsNullPointerException(Predicate<String> implementation) {
        assertThrowsExactly(NullPointerException.class, () -> implementation.test(null));
    }

    @ParameterizedTest(name = "[{index}] {0} - bracket={1}, expected={2}")
    @MethodSource("openingInvocations")
    void isOpenTerm_givenBracket_identifiesOpeners(
            BracketOperations implementation, char bracket, boolean expected) {
        assertEquals(expected, implementation.opens().test(bracket));
    }

    @ParameterizedTest(name = "[{index}] {0} - opening={1}, closing={2}, expected={3}")
    @MethodSource("matchingInvocations")
    void matches_givenTwoCharacters_identifiesMatchingPairs(
            BracketOperations implementation, char opening, char closing, boolean expected) {
        assertEquals(expected, implementation.matches().test(opening, closing));
    }

    private static Stream<Arguments> bracketInvocations() {
        return implementations().flatMap(implementation -> Stream.of(
                arguments(implementation, "empty string", "", true),
                arguments(implementation, "adjacent pairs of each type", "()[]{}", true),
                arguments(implementation, "all three types nested", "({[]})", true),
                arguments(implementation, "mismatched pair", "(]", false),
                arguments(implementation, "crossed pairs", "([)]", false),
                arguments(implementation, "single unclosed opening", "(", false),
                arguments(implementation, "unmatched closer precedes a valid pair", ")()", false),
                arguments(implementation, "trailing extra closer", "())", false),
                arguments(implementation, "whitespace is not a bracket", "( )", false),
                arguments(implementation, "NUL cannot close a bracket", "(\u0000", false),
                arguments(implementation, "balanced nesting at length 512", "(".repeat(256) + ")".repeat(256), true),
                arguments(implementation, "unmatched opener at length 513", "(".repeat(257) + ")".repeat(256), false)
        ));
    }

    private static Stream<Named<Predicate<String>>> implementations() {
        return Stream.concat(
                bracketOperations().map(implementation -> named(implementation.getName(),
                        implementation.getPayload().valid())),
                Stream.of(
                        named("ArrayStack", new Solution0020_ValidParanthesis.ArrayStack()::isValid),
                        named("Recursive", new Solution0020_ValidParanthesis.Recursive()::isValid),
                        named("Reduction", new Solution0020_ValidParanthesis.Reduction()::isValid)
                )
        );
    }

    private static Stream<Arguments> openingInvocations() {
        return bracketOperations().flatMap(implementation -> Stream.of(
                arguments(implementation, '(', true),
                arguments(implementation, '[', true),
                arguments(implementation, '{', true),
                arguments(implementation, ')', false),
                arguments(implementation, 'x', false)
        ));
    }

    private static Stream<Arguments> matchingInvocations() {
        return bracketOperations().flatMap(implementation -> Stream.of(
                arguments(implementation, '(', ')', true),
                arguments(implementation, '[', ']', true),
                arguments(implementation, '{', '}', true),
                arguments(implementation, '(', ']', false),
                arguments(implementation, ')', '(', false),
                arguments(implementation, 'x', ')', false)
        ));
    }

    private static Stream<Named<BracketOperations>> bracketOperations() {
        var stack = new Solution0020_ValidParanthesis.Solution();
        var bucketPair = new Solution0020_ValidParanthesis().new DequeBucketPair();
        return Stream.of(
                named("Solution", new BracketOperations(stack::isValid, stack::isOpenTerm, stack::matches)),
                named("DequeBucketPair",
                        new BracketOperations(bucketPair::isValid, bucketPair::isOpenTerm, bucketPair::matches))
        );
    }

    private record BracketOperations(
            Predicate<String> valid, Predicate<Character> opens, BiPredicate<Character, Character> matches) {
    }
}
