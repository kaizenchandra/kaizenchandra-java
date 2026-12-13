package com.leetcode.solution;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution2291_MaxProfitFromTradingStocksTest {

    private static Stream<Implementation> implementations() {
        return Stream.of(
                new Implementation("Solution", new Solution2291_MaxProfitFromTradingStocks.Solution()::maximumProfit, false),
                new Implementation("Tabulation",
                        new Solution2291_MaxProfitFromTradingStocks.Tabulation()::maximumProfit, false),
                new Implementation("SparseDynamicProgramming",
                        new Solution2291_MaxProfitFromTradingStocks.SparseDynamicProgramming()::maximumProfit, true),
                new Implementation("BruteForce",
                        new Solution2291_MaxProfitFromTradingStocks.BruteForce()::maximumProfit, true)
        );
    }

    private static Stream<Arguments> resultInvocations() {
        return implementations().flatMap(implementation ->
                profitCases().map(testCase -> arguments(implementation.namedSolver(), testCase)));
    }

    private static Stream<Arguments> invalidInputInvocations() {
        return implementations().flatMap(implementation ->
                invalidInputCases().map(testCase -> arguments(implementation.namedSolver(), testCase)));
    }

    private static Stream<ProfitCase> profitCases() {
        return Stream.of(
                new ProfitCase("no stocks", List.of(), List.of(), 5, 0),
                new ProfitCase("zero budget with a paid stock", List.of(1), List.of(2), 0, 0),
                new ProfitCase("profitable stock costs exactly the budget", List.of(4), List.of(9), 4, 5),
                new ProfitCase("profitable stock costs one more than the budget", List.of(4), List.of(9), 3, 0),
                new ProfitCase("only a loss and a break-even offer", List.of(2, 3), List.of(1, 3), 5, 0),
                new ProfitCase("single stock can be purchased only once", List.of(2), List.of(7), 5, 5),
                new ProfitCase("identical offers are separate stocks", List.of(2, 2), List.of(5, 5), 4, 6),
                new ProfitCase("two smaller gains beat the largest individual gain",
                        List.of(5, 4, 4), List.of(14, 10, 11), 8, 13),
                new ProfitCase("best combination skips some offers",
                        List.of(5, 4, 6, 2, 3), List.of(8, 5, 4, 3, 5), 10, 6),
                new ProfitCase("zero budget allows both free stocks",
                        List.of(0, 1, 0), List.of(2, 100, 3), 0, 5),
                new ProfitCase("combined profit reaches the largest int",
                        List.of(1, 1), List.of(Integer.MAX_VALUE - 1, 3), 2, Integer.MAX_VALUE)
        );
    }

    private static Stream<InvalidInputCase> invalidInputCases() {
        return Stream.of(
                new InvalidInputCase("null present prices",
                        null, List.of(2), 1, NullPointerException.class),
                new InvalidInputCase("null future prices with a stock present",
                        List.of(1), null, 1, NullPointerException.class),
                new InvalidInputCase("missing future price for a stock",
                        List.of(1, 2), List.of(3), 3, ArrayIndexOutOfBoundsException.class),
                new InvalidInputCase("profit exceeds the int limit",
                        List.of(1, 1), List.of(Integer.MAX_VALUE, 3), 2, ArithmeticException.class)
        );
    }

    private static int[] toPrices(List<Integer> prices) {
        return prices == null ? null : prices.stream().mapToInt(Integer::intValue).toArray();
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("resultInvocations")
    void maximumProfit_validPortfolio_returnsBestProfitWithinBudget(
            ProfitSolver implementation, ProfitCase testCase) {
        int actual = implementation.maximumProfit(
                toPrices(testCase.present()), toPrices(testCase.future()), testCase.budget());

        assertEquals(testCase.expectedProfit(), actual);
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("invalidInputInvocations")
    void maximumProfit_invalidInputOrUnrepresentableProfit_throwsExpectedException(
            ProfitSolver implementation, InvalidInputCase testCase) {
        int[] present = toPrices(testCase.present());
        int[] future = toPrices(testCase.future());

        assertThrowsExactly(testCase.expectedException(),
                () -> implementation.maximumProfit(present, future, testCase.budget()));
    }

    private static Stream<Arguments> negativeBudgetInvocations() {
        return implementations().flatMap(implementation -> {
            var solver = implementation.namedSolver();
            if (implementation.validatesBudget()) {
                return Stream.of(
                        arguments(solver, -1, IllegalArgumentException.class),
                        arguments(solver, -2, IllegalArgumentException.class)
                );
            }
            return Stream.of(
                    arguments(solver, -1, ArrayIndexOutOfBoundsException.class),
                    arguments(solver, -2, NegativeArraySizeException.class)
            );
        });
    }

    @ParameterizedTest(name = "[{index}] {0} - budget={1}, throws {2}")
    @MethodSource("negativeBudgetInvocations")
    void maximumProfit_negativeBudget_throwsImplementationSpecificException(
            ProfitSolver implementation, int budget, Class<? extends RuntimeException> exceptionType) {
        var exception = assertThrowsExactly(exceptionType,
                () -> implementation.maximumProfit(new int[]{1}, new int[]{2}, budget));
        if (exceptionType == IllegalArgumentException.class) {
            assertEquals("Budget must be nonnegative", exception.getMessage());
        }
    }

    private record Implementation(String name, ProfitSolver solver, boolean validatesBudget) {

        Named<ProfitSolver> namedSolver() {
            return named(name, solver);
        }
    }

    @FunctionalInterface
    private interface ProfitSolver {
        int maximumProfit(int[] present, int[] future, int budget);
    }

    private record ProfitCase(
            String scenario, List<Integer> present, List<Integer> future, int budget, int expectedProfit) {

        @Override
        public String toString() {
            return "%s [present=%s, future=%s, budget=%d, expected profit=%d]"
                    .formatted(scenario, present, future, budget, expectedProfit);
        }
    }

    private record InvalidInputCase(
            String scenario, List<Integer> present, List<Integer> future, int budget,
            Class<? extends RuntimeException> expectedException) {

        @Override
        public String toString() {
            return "%s [present=%s, future=%s, budget=%d, expected exception=%s]"
                    .formatted(scenario, present, future, budget, expectedException.getSimpleName());
        }
    }
}
