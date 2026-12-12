package com.leetcode.solution;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

class Solution2291_MaxProfitFromTradingStocksTest {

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
                new InvalidInputCase("budget of minus one",
                        List.of(1), List.of(2), -1, ArrayIndexOutOfBoundsException.class),
                new InvalidInputCase("budget below minus one",
                        List.of(1), List.of(2), -2, NegativeArraySizeException.class)
        );
    }

    private static int[] toPrices(List<Integer> prices) {
        return prices == null ? null : prices.stream().mapToInt(Integer::intValue).toArray();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("profitCases")
    void maximumProfit_validPortfolio_returnsBestProfitWithinBudget(ProfitCase testCase) {
        int actual = new Solution2291_MaxProfitFromTradingStocks.Solution().maximumProfit(
                toPrices(testCase.present()), toPrices(testCase.future()), testCase.budget());

        assertEquals(testCase.expectedProfit(), actual);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidInputCases")
    void maximumProfit_invalidInput_throwsObservedException(InvalidInputCase testCase) {
        var solution = new Solution2291_MaxProfitFromTradingStocks.Solution();
        int[] present = toPrices(testCase.present());
        int[] future = toPrices(testCase.future());

        assertThrowsExactly(testCase.expectedException(),
                () -> solution.maximumProfit(present, future, testCase.budget()));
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
