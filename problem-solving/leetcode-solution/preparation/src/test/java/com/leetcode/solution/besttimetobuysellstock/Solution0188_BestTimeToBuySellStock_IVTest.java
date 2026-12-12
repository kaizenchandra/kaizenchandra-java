package com.leetcode.solution.besttimetobuysellstock;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

class Solution0188_BestTimeToBuySellStock_IVTest {

    private static Stream<ProfitCase> profitCases() {
        List<Integer> threeRises = List.of(1, 4, 2, 8, 3, 7);

        return Stream.of(
                new ProfitCase("no trading days", List.of(), 2, 0),
                new ProfitCase("one day cannot complete a trade", List.of(7), 1, 0),
                new ProfitCase("falling prices offer no profit", List.of(7, 5, 3, 1), 1, 0),
                new ProfitCase("zero limit forbids all trades", threeRises, 0, 0),
                new ProfitCase("one trade spans a dip to capture the largest gain", threeRises, 1, 7),
                new ProfitCase("two trades still require choosing among three rises", threeRises, 2, 11),
                new ProfitCase("three trades capture all rises in six days", threeRises, 3, 13),
                new ProfitCase("a larger limit cannot improve the attainable profit",
                        threeRises, Integer.MAX_VALUE, 13),
                new ProfitCase("combined profit reaches the upper int limit with a binding limit",
                        List.of(0, Integer.MAX_VALUE - 3, 0, 2, 0, 3), 2, Integer.MAX_VALUE)
        );
    }

    private static Stream<InvalidInputCase> invalidInputCases() {
        return Stream.of(
                new InvalidInputCase("null prices", null, 1, NullPointerException.class),
                new InvalidInputCase("limit of minus one", List.of(1, 2), -1, ArrayIndexOutOfBoundsException.class),
                new InvalidInputCase("limit below minus one", List.of(1, 2), -2, NegativeArraySizeException.class)
        );
    }

    private static int[] toPrices(List<Integer> prices) {
        return prices == null ? null : prices.stream().mapToInt(Integer::intValue).toArray();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("profitCases")
    void maxProfit_nonNegativePricesAndLimit_returnsBestProfitWithinLimit(ProfitCase testCase) {
        int actual = new Solution0188_BestTimeToBuySellStock_IV.Solution().maxProfit(
                testCase.limit(), toPrices(testCase.prices()));

        assertEquals(testCase.expectedProfit(), actual);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidInputCases")
    void maxProfit_nullPricesOrNegativeLimit_throwsObservedException(InvalidInputCase testCase) {
        var solution = new Solution0188_BestTimeToBuySellStock_IV.Solution();
        int[] prices = toPrices(testCase.prices());

        assertThrowsExactly(testCase.expectedException(), () -> solution.maxProfit(testCase.limit(), prices));
    }

    private record ProfitCase(String scenario, List<Integer> prices, int limit, int expectedProfit) {

        @Override
        public String toString() {
            return "%s [prices=%s, k=%d, expected profit=%d]".formatted(scenario, prices, limit, expectedProfit);
        }
    }

    private record InvalidInputCase(
            String scenario, List<Integer> prices, int limit, Class<? extends RuntimeException> expectedException) {

        @Override
        public String toString() {
            return "%s [prices=%s, k=%d, expected exception=%s]"
                    .formatted(scenario, prices, limit, expectedException.getSimpleName());
        }
    }
}
