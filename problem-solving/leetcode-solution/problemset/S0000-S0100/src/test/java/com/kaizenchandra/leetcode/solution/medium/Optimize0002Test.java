package com.kaizenchandra.leetcode.solution.medium;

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

class Optimize0002Test {

    private final Solution0002.Solution solution = new Solution0002.Solution();

    private static Stream<AdditionCase> additionCases() {
        List<Integer> nines = Collections.nCopies(100, 9);
        List<Integer> carryResult = Stream.concat(Collections.nCopies(100, 0).stream(), Stream.of(1))
                .toList();

        return Stream.of(
                new AdditionCase("zero plus zero",
                        List.of(0), List.of(0), List.of(0)),
                new AdditionCase("column sum of nine produces no carry",
                        List.of(4), List.of(5), List.of(9)),
                new AdditionCase("column sum of ten produces a final carry",
                        List.of(4), List.of(6), List.of(0, 1)),
                new AdditionCase("equal-length lists with a carry absorbed by the next column",
                        List.of(2, 4, 3), List.of(5, 6, 4), List.of(7, 0, 8)),
                new AdditionCase("a column sums to nineteen with the incoming carry",
                        List.of(9, 9), List.of(9, 9), List.of(8, 9, 1)),
                new AdditionCase("first list ends while a carry is pending",
                        List.of(9), List.of(1, 9, 2, 4), List.of(0, 0, 3, 4)),
                new AdditionCase("second list ends while a carry is pending",
                        List.of(1, 9, 2, 4), List.of(9), List.of(0, 0, 3, 4)),
                new AdditionCase("carry propagates through one hundred nines",
                        nines, List.of(1), carryResult),
                new AdditionCase("first list is absent",
                        List.of(), List.of(0, 5), List.of(0, 5)),
                new AdditionCase("second list is absent",
                        List.of(0, 5), List.of(), List.of(0, 5))
        );
    }

    private static ListNode toListNode(List<Integer> digits) {
        ListNode head = null;
        for (int index = digits.size() - 1; index >= 0; index--) {
            ListNode node = new ListNode(digits.get(index));
            node.next = head;
            head = node;
        }
        return head;
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionCases")
    void addTwoNumbers_atLeastOneListIsPresent_returnsSumDigitsInReverseOrder(AdditionCase testCase) {
        ListNode first = toListNode(testCase.first());
        ListNode second = toListNode(testCase.second());

        ListNode sum = solution.addTwoNumbers(first, second);

        List<Integer> expected = testCase.expected();
        List<Integer> actual = new ArrayList<>();
        for (ListNode node = sum; node != null && actual.size() <= expected.size(); node = node.next) {
            actual.add(node.val);
        }
        assertIterableEquals(expected, actual);
    }

    @Test
    void addTwoNumbers_bothListsAreNull_returnsNull() {
        assertNull(solution.addTwoNumbers(null, null));
    }

    private record AdditionCase(
            String scenario,
            List<Integer> first,
            List<Integer> second,
            List<Integer> expected
    ) {

        private static String describe(List<Integer> digits) {
            if (digits.isEmpty()) {
                return "null";
            }
            return digits.size() > 10 ? digits.size() + " digits" : digits.toString();
        }

        @Override
        public String toString() {
            return "%s [first=%s, second=%s, expected=%s]"
                    .formatted(scenario, describe(first), describe(second), describe(expected));
        }
    }
}