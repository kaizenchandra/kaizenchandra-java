package com.leetcode.solution.besttimetobuysellstock;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.function.ToLongBiFunction;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution3573_BestTimeBuySellStockStock_VTest {

    private static Stream<Named<ToLongBiFunction<int[], Integer>>> implementations() {
        return Stream.of(
                named("Solution3573_BestTimeBuySellStockStock_V", new Solution3573_BestTimeBuySellStockStock_V()::maximumProfit),
                named("Tabulation", new Solution3573_BestTimeBuySellStockStock_V.Tabulation()::maximumProfit),
                named("EnumerateOpeningDays", new Solution3573_BestTimeBuySellStockStock_V.EnumerateOpeningDays()::maximumProfit)
        );
    }

    private static Stream<Arguments> resultInvocations() {
        return implementations().flatMap(implementation ->
                profitCases().map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Arguments> invalidInputInvocations() {
        return implementations().flatMap(implementation ->
                invalidInputCases().map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<ProfitCase> profitCases() {
        List<Integer> riseThenFall = List.of(1, 7, 9, 8, 2);

        return Stream.of(
                new ProfitCase("one day cannot close a position", List.of(7), 1, 0L),
                new ProfitCase("zero limit forbids all trades", riseThenFall, 0, 0L),
                new ProfitCase("flat prices offer no profit", List.of(4, 4, 4, 4), 2, 0L),
                new ProfitCase("one long trade is optimal with two trades allowed", List.of(1, 3, 6, 9), 2, 8L),
                new ProfitCase("a short sale profits from falling prices", List.of(8, 4, 1), 1, 7L),
                new ProfitCase("one trade limit selects the largest gain", riseThenFall, 1, 8L),
                new ProfitCase("a short sale can follow a long trade", riseThenFall, 2, 14L),
                new ProfitCase("a long trade can follow a short sale", List.of(9, 2, 1, 7), 2, 13L),
                new ProfitCase("closing day cannot also open another trade", List.of(1, 9, 1, 1), 2, 8L),
                new ProfitCase("combined profit exceeds the int limit",
                        List.of(1, 1_000_000_000, 1, 1_000_000_000, 1, 1_000_000_000), 3, 2_999_999_997L)
        );
    }

    private static Stream<InvalidInputCase> invalidInputCases() {
        return Stream.of(
                new InvalidInputCase("null prices", null, 1, NullPointerException.class),
                new InvalidInputCase("no trading days", List.of(), 1, ArrayIndexOutOfBoundsException.class),
                new InvalidInputCase("limit of minus one", List.of(1, 2), -1, ArrayIndexOutOfBoundsException.class),
                new InvalidInputCase("limit below minus one", List.of(1, 2), -2, NegativeArraySizeException.class)
        );
    }

    private static int[] toPrices(List<Integer> prices) {
        return prices == null ? null : prices.stream().mapToInt(Integer::intValue).toArray();
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("resultInvocations")
    void maximumProfit_nonEmptyPricesAndNonNegativeLimit_returnsBestLongOrShortTradeProfit(
            ToLongBiFunction<int[], Integer> implementation, ProfitCase testCase) {
        long actual = implementation.applyAsLong(toPrices(testCase.prices()), testCase.limit());

        assertEquals(testCase.expectedProfit(), actual);
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("invalidInputInvocations")
    void maximumProfit_nullOrEmptyPricesOrNegativeLimit_throwsObservedException(
            ToLongBiFunction<int[], Integer> implementation, InvalidInputCase testCase) {
        int[] prices = toPrices(testCase.prices());

        assertThrowsExactly(testCase.expectedException(), () -> implementation.applyAsLong(prices, testCase.limit()));
    }

    private record ProfitCase(String scenario, List<Integer> prices, int limit, long expectedProfit) {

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
