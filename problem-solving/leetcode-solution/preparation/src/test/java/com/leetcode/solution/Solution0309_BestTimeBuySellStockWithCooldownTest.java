package com.leetcode.solution;

import com.leetcode.solution.besttimetobuysellstock.Solution0309_BestTimeBuySellStockWithCooldown;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

class Solution0309_BestTimeBuySellStockWithCooldownTest {

    private static Stream<ProfitCase> profitCases() {
        return Stream.of(
                new ProfitCase("no trading days", List.of(), 0),
                new ProfitCase("one day cannot complete a trade", List.of(7), 0),
                new ProfitCase("two rising prices allow one trade", List.of(1, 4), 3),
                new ProfitCase("falling prices offer no profit", List.of(5, 4, 3, 2), 0),
                new ProfitCase("flat prices offer no profit", List.of(2, 2, 2), 0),
                new ProfitCase("holding through rising prices maximizes the gain", List.of(1, 2, 3, 4), 3),
                new ProfitCase("cooldown prevents buying the day after a sale", List.of(1, 2, 0, 3), 3),
                new ProfitCase("buying resumes after one full cooldown day", List.of(1, 4, 3, 0, 5), 8),
                new ProfitCase("selling before a local peak improves total profit", List.of(1, 2, 3, 0, 2), 3),
                new ProfitCase("combined profit reaches the upper int limit",
                        List.of(0, Integer.MAX_VALUE - 1, 0, 0, 1), Integer.MAX_VALUE)
        );
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("profitCases")
    void maxProfit_nonNegativePrices_returnsMaximumProfitWithCooldown(ProfitCase testCase) {
        int[] prices = testCase.prices().stream().mapToInt(Integer::intValue).toArray();
        int actual = new Solution0309_BestTimeBuySellStockWithCooldown.Solution().maxProfit(prices);

        assertEquals(testCase.expectedProfit(), actual);
    }

    @Test
    void maxProfit_nullPrices_throwsNullPointerException() {
        var solution = new Solution0309_BestTimeBuySellStockWithCooldown.Solution();

        assertThrowsExactly(NullPointerException.class, () -> solution.maxProfit(null));
    }

    private record ProfitCase(String scenario, List<Integer> prices, int expectedProfit) {

        @Override
        public String toString() {
            return "%s [prices=%s, expected profit=%d]".formatted(scenario, prices, expectedProfit);
        }
    }
}
