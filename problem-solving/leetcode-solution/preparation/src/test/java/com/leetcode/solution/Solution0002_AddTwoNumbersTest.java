package com.leetcode.solution;

import com.kaizenchandra.problemsolving.model.ListNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class Solution0002_AddTwoNumbersTest {

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionCases")
    void addTwoNumbers_reverseOrderDigits_returnsReverseOrderSum(AdditionCase testCase) {
        ListNode actual = new Solution0002_AddTwoNumbers().addTwoNumbers(
                nodes(testCase.first()), nodes(testCase.second()));

        assertIterableEquals(testCase.expected(), digits(actual));
    }

    @Test
    void addTwoNumbers_bothListsAbsent_returnsNull() {
        assertNull(new Solution0002_AddTwoNumbers().addTwoNumbers(null, null));
    }

    private static Stream<AdditionCase> additionCases() {
        return Stream.of(
                new AdditionCase("zero plus zero", List.of(0), List.of(0), List.of(0)),
                new AdditionCase("equal lengths with a carry", List.of(2, 4, 3), List.of(5, 6, 4), List.of(7, 0, 8)),
                new AdditionCase("carry extends the longer first list", List.of(9, 9, 9), List.of(1),
                        List.of(0, 0, 0, 1)),
                new AdditionCase("carry crosses into the longer second list", List.of(7), List.of(5, 1, 2),
                        List.of(2, 2, 2)),
                new AdditionCase("first list absent", List.of(), List.of(5, 0, 1), List.of(5, 0, 1)),
                new AdditionCase("second list absent", List.of(2, 3), List.of(), List.of(2, 3)),
                new AdditionCase("carry propagates past the range of a long",
                        Collections.nCopies(20, 9), List.of(1),
                        Stream.concat(Collections.nCopies(20, 0).stream(), Stream.of(1)).toList())
        );
    }

    private static ListNode nodes(List<Integer> digits) {
        ListNode head = null;
        for (int digit : digits.reversed()) {
            head = new ListNode(digit, head);
        }
        return head;
    }

    private static List<Integer> digits(ListNode head) {
        List<Integer> digits = new ArrayList<>();
        for (ListNode node = head; node != null; node = node.next) {
            digits.add(node.val);
        }
        return digits;
    }

    private record AdditionCase(String scenario, List<Integer> first, List<Integer> second, List<Integer> expected) {

        @Override
        public String toString() {
            return "%s [%s + %s -> %s]".formatted(scenario, first, second, expected);
        }
    }
}
