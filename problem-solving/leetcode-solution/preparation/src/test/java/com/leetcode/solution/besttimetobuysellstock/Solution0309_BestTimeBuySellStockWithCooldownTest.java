package com.leetcode.solution.besttimetobuysellstock;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0309_BestTimeBuySellStockWithCooldownTest {

    private static Stream<Named<ToIntFunction<int[]>>> implementations() {
        return Stream.of(
                named("Solution", new Solution0309_BestTimeBuySellStockWithCooldown.Solution()::maxProfit),
                named("Tabulation", new Solution0309_BestTimeBuySellStockWithCooldown.Tabulation()::maxProfit),
                named("EnumerateBuyDays", new Solution0309_BestTimeBuySellStockWithCooldown.EnumerateBuyDays()::maxProfit)
        );
    }

    private static Stream<Arguments> profitInvocations() {
        return implementations().flatMap(implementation ->
                profitCases().map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Arguments> invalidInputInvocations() {
        var overflowPrices = List.of(0, Integer.MAX_VALUE, 0, 0, 1);
        return implementations().flatMap(implementation -> Stream.of(
                arguments(implementation, new InvalidInputCase(null, NullPointerException.class)),
                arguments(implementation, new InvalidInputCase(overflowPrices, ArithmeticException.class))
        ));
    }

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

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("profitInvocations")
    void maxProfit_nonNegativePrices_returnsMaximumProfitWithCooldown(
            ToIntFunction<int[]> implementation, ProfitCase testCase) {
        int[] prices = testCase.prices().stream().mapToInt(Integer::intValue).toArray();
        assertEquals(testCase.expectedProfit(), implementation.applyAsInt(prices));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("invalidInputInvocations")
    void maxProfit_nullPricesOrUnrepresentableProfit_throwsExpectedException(
            ToIntFunction<int[]> implementation, InvalidInputCase testCase) {
        int[] prices = testCase.prices() == null
                ? null
                : testCase.prices().stream().mapToInt(Integer::intValue).toArray();

        assertThrowsExactly(testCase.exceptionType(), () -> implementation.applyAsInt(prices));
    }

    private record InvalidInputCase(List<Integer> prices, Class<? extends RuntimeException> exceptionType) {

        @Override
        public String toString() {
            return "prices=%s, throws %s".formatted(prices, exceptionType.getSimpleName());
        }
    }

    private record ProfitCase(String scenario, List<Integer> prices, int expectedProfit) {

        @Override
        public String toString() {
            return "%s [prices=%s, expected profit=%d]".formatted(scenario, prices, expectedProfit);
        }
    }
}
