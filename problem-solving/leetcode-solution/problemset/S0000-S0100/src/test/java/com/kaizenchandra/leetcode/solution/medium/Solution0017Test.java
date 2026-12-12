package com.kaizenchandra.leetcode.solution.medium;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Solution0017Test {

    private static Stream<Named<Function<String, List<String>>>> implementations() {
        return Stream.of(
                Named.of("Solution", new Solution0017.Solution()::letterCombinations),
                Named.of("BreadthFirst", new Solution0017.BreadthFirst()::letterCombinations),
                Named.of("MixedRadix", new Solution0017.MixedRadix()::letterCombinations));
    }

    private static Stream<Arguments> combinationCases() {
        List<CombinationCase> cases = List.of(
                new CombinationCase("empty input", "", List.of()),
                new CombinationCase("one digit", "2", List.of("a", "b", "c")),
                new CombinationCase("one digit", "3", List.of("d", "e", "f")),
                new CombinationCase("one digit", "4", List.of("g", "h", "i")),
                new CombinationCase("one digit", "5", List.of("j", "k", "l")),
                new CombinationCase("one digit", "6", List.of("m", "n", "o")),
                new CombinationCase("one digit with four letters", "7", List.of("p", "q", "r", "s")),
                new CombinationCase("one digit", "8", List.of("t", "u", "v")),
                new CombinationCase("one digit with four letters", "9", List.of("w", "x", "y", "z")),
                new CombinationCase("repeated digits can choose letters independently", "22",
                        List.of("aa", "ab", "ac", "ba", "bb", "bc", "ca", "cb", "cc")),
                new CombinationCase("descending digits keep their positions", "92",
                        List.of("wa", "wb", "wc", "xa", "xb", "xc", "ya", "yb", "yc", "za", "zb", "zc")),
                new CombinationCase("three digits with three- and four-letter mappings", "279", List.of(
                        "apw", "apx", "apy", "apz", "aqw", "aqx", "aqy", "aqz",
                        "arw", "arx", "ary", "arz", "asw", "asx", "asy", "asz",
                        "bpw", "bpx", "bpy", "bpz", "bqw", "bqx", "bqy", "bqz",
                        "brw", "brx", "bry", "brz", "bsw", "bsx", "bsy", "bsz",
                        "cpw", "cpx", "cpy", "cpz", "cqw", "cqx", "cqy", "cqz",
                        "crw", "crx", "cry", "crz", "csw", "csx", "csy", "csz")));

        return implementations().flatMap(implementation ->
                cases.stream().map(testCase -> arguments(implementation, testCase)));
    }

    private static Stream<Arguments> unmappedDigitCases() {
        return implementations().flatMap(implementation ->
                Stream.of("0", "1", "20", "12", "203").map(digits -> arguments(implementation, digits)));
    }

    private static Stream<Arguments> nonDigitCases() {
        return implementations().flatMap(implementation ->
                Stream.of("/", "2:", " 2", "٢").map(digits -> arguments(implementation, digits)));
    }

    @ParameterizedTest(name = "[{index}] {0} - {1}")
    @MethodSource("combinationCases")
    void letterCombinations_emptyOrMappedDigits_returnsAllCombinations(
            Function<String, List<String>> implementation, CombinationCase testCase) {
        List<String> actual = implementation.apply(testCase.digits());

        assertIterableEquals(testCase.expected(), actual.stream().sorted().toList());
    }

    @ParameterizedTest(name = "[{index}] {0} - input \"{1}\" contains a digit without letters")
    @MethodSource("unmappedDigitCases")
    void letterCombinations_digitWithoutLetters_returnsEmptyList(
            Function<String, List<String>> implementation, String digits) {
        assertIterableEquals(List.of(), implementation.apply(digits));
    }

    @ParameterizedTest(name = "[{index}] {0} - input \"{1}\" contains a non-digit")
    @MethodSource("nonDigitCases")
    void letterCombinations_nonDigit_throwsArrayIndexOutOfBoundsException(
            Function<String, List<String>> implementation, String digits) {
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> implementation.apply(digits));
    }

    @ParameterizedTest(name = "[{index}] {0} - null input throws NullPointerException")
    @MethodSource("implementations")
    void letterCombinations_nullInput_throwsNullPointerException(Function<String, List<String>> implementation) {
        assertThrows(NullPointerException.class, () -> implementation.apply(null));
    }

    private record CombinationCase(String scenario, String digits, List<String> expected) {

        @Override
        public String toString() {
            return "%s [digits=\"%s\", expected combinations=%d]".formatted(scenario, digits, expected.size());
        }
    }
}
