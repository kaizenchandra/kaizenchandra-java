package com.leetcode.solution.besttimetobuysellstock;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

class Solution0122_BestTimeToBuySellStock_llTest {

    private static Stream<ProfitCase> profitCases() {
        return Stream.of(
                new ProfitCase("no trading days", List.of(), 0),
                new ProfitCase("one day cannot complete a trade", List.of(5), 0),
                new ProfitCase("falling prices offer no profit", List.of(7, 5, 3, 1), 0),
                new ProfitCase("flat prices offer no profit", List.of(4, 4, 4), 0),
                new ProfitCase("continuous rise captures the full increase", List.of(1, 2, 4, 7), 6),
                new ProfitCase("three separate rises all contribute to profit", List.of(1, 4, 2, 5, 0, 6), 12),
                new ProfitCase("combined profit reaches the upper int limit",
                        List.of(0, Integer.MAX_VALUE - 1, 0, 1), Integer.MAX_VALUE)
        );
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("profitCases")
    void maxProfit_nonNegativePrices_returnsBestProfitAcrossAllTrades(ProfitCase testCase) {
        int[] prices = testCase.prices().stream().mapToInt(Integer::intValue).toArray();
        int actual = new Solution0122_BestTimeToBuySellStock_ll().maxProfit(prices);

        assertEquals(testCase.expectedProfit(), actual);
    }

    @Test
    void maxProfit_nullPrices_throwsNullPointerException() {
        var solution = new Solution0122_BestTimeToBuySellStock_ll();

        assertThrowsExactly(NullPointerException.class, () -> solution.maxProfit(null));
    }

    private record ProfitCase(String scenario, List<Integer> prices, int expectedProfit) {

        @Override
        public String toString() {
            return "%s [prices=%s, expected profit=%d]".formatted(scenario, prices, expectedProfit);
        }
    }
}
