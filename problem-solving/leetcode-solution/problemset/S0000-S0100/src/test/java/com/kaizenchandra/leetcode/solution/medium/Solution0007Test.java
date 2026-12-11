package com.kaizenchandra.leetcode.solution.medium;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Solution0007Test {

    private final Solution0007.OptimizeSolution solution = new Solution0007.OptimizeSolution();

    @ParameterizedTest(name = "[{index}] {0} [input={1}, expected={2}]")
    @CsvSource(textBlock = """
            zero,                         0,          0
            single negative digit,       -7,         -7
            positive digits,              123,        321
            negative with trailing zero, -120,       -21
            internal and trailing zeros,  12030,      3021
            near the upper bound,         1463847412, 2147483641
            near the lower bound,        -1463847412,-2147483641
            """)
    void reverse_reversedValueFits_returnsReversedDigits(String scenario, int input, int expected) {
        assertEquals(expected, solution.reverse(input));
    }

    @ParameterizedTest(name = "[{index}] {0} [input={1}, expected=0]")
    @CsvSource(textBlock = """
            above the upper bound,  1563847412
            below the lower bound, -1563847412
            maximum int input,      2147483647
            minimum int input,     -2147483648
            """)
    void reverse_reversedValueOverflows_returnsZero(String scenario, int input) {
        assertEquals(0, solution.reverse(input));
    }
}
