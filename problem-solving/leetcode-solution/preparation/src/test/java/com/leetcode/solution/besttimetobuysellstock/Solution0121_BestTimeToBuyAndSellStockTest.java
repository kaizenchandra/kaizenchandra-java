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

class Solution0121_BestTimeToBuyAndSellStockTest {

    private static Stream<Named<ToIntFunction<int[]>>> implementations() {
        return Stream.of(
                named("Solution0121_BestTimeToBuyAndSellStock", new Solution0121_BestTimeToBuyAndSellStock()::maxProfit),
                named("BruteForce", new Solution0121_BestTimeToBuyAndSellStock.BruteForce()::maxProfit),
                named("SuffixMaximum", new Solution0121_BestTimeToBuyAndSellStock.SuffixMaximum()::maxProfit),
                named("DailyChanges", new Solution0121_BestTimeToBuyAndSellStock.DailyChanges()::maxProfit)
        );
    }

    private static Stream<Arguments> profitInvocations() {
        return implementations().flatMap(implementation ->
                profitCases().map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Arguments> invalidInputInvocations() {
        var overflowPrices = List.of(-1, Integer.MAX_VALUE);
        return implementations().flatMap(implementation -> Stream.of(
                arguments(implementation, new InvalidInputCase(null, NullPointerException.class)),
                arguments(implementation, new InvalidInputCase(overflowPrices, ArithmeticException.class))
        ));
    }

    private static Stream<ProfitCase> profitCases() {
        return Stream.of(
                new ProfitCase("no trading days", List.of(), 0),
                new ProfitCase("one day cannot complete a trade", List.of(5), 0),
                new ProfitCase("falling prices offer no profit", List.of(7, 5, 3, 1), 0),
                new ProfitCase("flat prices offer no profit", List.of(4, 4, 4), 0),
                new ProfitCase("best single trade among several opportunities", List.of(7, 1, 5, 3, 6, 4), 5),
                new ProfitCase("lowest price occurs after the profitable sale", List.of(2, 5, 0), 3),
                new ProfitCase("holding through a dip gives the best gain", List.of(1, 4, 2, 9), 8),
                new ProfitCase("single trade profit reaches the upper int limit",
                        List.of(0, Integer.MAX_VALUE), Integer.MAX_VALUE)
        );
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("profitInvocations")
    void maxProfit_nonNegativePrices_returnsBestSingleTradeProfit(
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
