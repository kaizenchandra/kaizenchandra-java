Write a complete JUnit 5 parameterized test class for the Java production code provided below.

The goal is to create production-grade unit tests using coding standards and testing practices commonly followed in
large enterprise Java codebases.

Requirements:

1. Use JUnit 5 idioms and modern Java best practices.
2. Keep the tests simple, deterministic, readable, maintainable, and refactor-friendly.
3. Analyze the production code first and derive the test cases from its actual behavior, inputs, validations, branches,
   and edge conditions.
4. Prefer behavior-oriented test names using the pattern:

   `methodName_condition_expectedBehavior`

5. Use `@ParameterizedTest` whenever multiple inputs exercise the same behavior.
6. Use `@Test` only when parameterization does not improve the test.
7. Use `@Nested` only when it provides meaningful behavioral grouping, such as:
    - normal behavior
    - validation behavior
    - exceptional behavior
    - distinct public methods

8. Follow this `@MethodSource` convention strictly:

    - Local source method → use the short method name:

      `@MethodSource("testCases")`

    - Shared/external source method → use:

      `@MethodSource("fully.qualified.ClassName#methodName")`

9. Do not use fully qualified `@MethodSource` references for providers that can reasonably remain local to the consuming
   test class.

10. Prefer dedicated immutable test-case records over long parameter lists when doing so improves readability.

Example:

```java
private record MergeCase(
        String scenario,
        String wordX,
        String wordY,
        String expected
) {

}
```

11. Each parameterized invocation must represent one independently reported JUnit test case.

12. If the production class contains multiple implementations of the same contract, test every implementation against
    the same behavioral cases.

13. When multiple implementations must satisfy the same contract, generate the Cartesian product of:

- implementation under test
- behavioral test case

so that every `(implementation, test case)` pair is reported as an independent JUnit invocation.

14. Do not execute multiple implementations using a loop such as:

```java
solutions().

forEach(...)
```

inside one JUnit test invocation if they can be parameterized independently.

15. Keep the implementation registry in one authoritative location.

16. Avoid duplicated providers such as:

```java
solutions()

solutionProviders()

implementations()
```

when a single provider can serve the same purpose.

17. Avoid unnecessary abstraction, test inheritance, custom frameworks, mocks, builders, fixtures, setup methods, or
    utility classes unless the production code genuinely requires them.

18. Prefer records for immutable test fixtures such as:

```java
TestCase
        SolutionUnderTest
ValidationCase
```

19. Make parameterized test display names useful in CI output.

They should identify, where useful:

- implementation
- behavioral scenario
- relevant input
- expected behavior

For example:

```text
[3] OptimizeSolution - first input shorter [wordX="ab", wordY="pqrs"]
```

20. Add assertion failure messages only when they provide useful diagnostic context beyond JUnit's normal
    expected/actual output.

21. Use lazy assertion messages where an additional message is genuinely useful.

22. For validation failures, verify:

- exception type
- contractually meaningful exception message, when the production code intentionally defines one

23. Keep invalid-input and exception tests logically separate from normal functional behavior.

24. Derive meaningful behavioral partitions from the actual production code instead of blindly generating many arbitrary
    examples.

25. Cover applicable categories such as:

- happy path
- minimum valid input
- maximum or practical boundary input
- empty input
- single-element or single-character input
- equal-sized inputs
- first input shorter
- second input shorter
- duplicate values
- already-sorted / reverse-sorted data
- zero
- positive values
- negative values
- uppercase/lowercase characters
- numeric characters
- punctuation/special characters
- whitespace
- Unicode/BMP characters
- null arguments
- invalid arguments
- branch boundaries
- off-by-one boundaries
- no-result cases
- one-result cases
- multiple-result cases

Only include categories that actually make sense for the supplied production code.

26. Do not add meaningless test cases simply to increase test count.

27. Do not invent requirements that are not supported by the production code or stated contract.

28. Preserve the production behavior exactly.

29. If the production code contains explicit validation such as:

```java
Objects.requireNonNull(input, "input must not be null");
```

write tests for that validation.

30. If validation order is observable and intentional, such as:

```java
validate(first, second);
```

where `first` is validated before `second`, test the order only when it forms part of the observable contract.

31. Pay close attention to Java type semantics.

Examples:

- `charAt()` operates on UTF-16 `char` values, not Unicode code points.
- integer overflow must not be silently ignored if relevant.
- arrays are mutable.
- `String` is immutable.
- floating-point comparisons may require a delta.
- object equality should use appropriate equality assertions.

32. For Unicode tests involving `char`-based algorithms, prefer BMP characters such as:

```text
é
中
ß
Ω
```

unless the implementation explicitly supports Unicode code points.

Do not incorrectly assume supplementary characters represented by surrogate pairs behave as single Java `char` values.

33. Use the most appropriate JUnit assertion for the contract, such as:

```java
assertEquals
        assertArrayEquals
assertIterableEquals
        assertTrue
assertFalse
        assertNull
assertNotNull
        assertThrows
assertDoesNotThrow
```

Do not force every assertion through `assertEquals`.

34. Use descriptive constants only for reusable contractual values, such as:

```java
private static final String INPUT_NULL_MESSAGE =
        "input must not be null";
```

Do not create constants for ordinary one-off test inputs.

35. Do not test private methods directly.

Test behavior through the public/package-visible API unless there is a compelling architectural reason otherwise.

36. Do not test implementation details such as:

- whether `StringBuilder` was used
- internal temporary variables
- loop counts
- private helper invocation
- array allocation strategy

Test observable behavior instead.

37. Do not mock pure algorithmic code.

38. Use mocks only when the production code actually depends on external collaborators and isolation is necessary.

39. Do not add Mockito or other libraries unless required by the supplied production code.

40. Avoid unnecessary `@BeforeEach` / `@BeforeAll`.

Instantiate simple stateless classes directly when that is clearer.

41. Avoid unnecessary comments.

The test names, test-case scenarios, and structure should make the intent clear without comments such as:

```java
// Arrange
// Act
// Assert
```

42. Preserve the production package name exactly.

43. Name the test class using the production class name followed by `Test`.

Example:

```java
MySolution
```

becomes:

```java
MySolutionTest
```

44. Do not modify the production code unless explicitly requested.

45. If you discover a likely bug in the production code while deriving the tests:

- do not silently modify the expected result to accommodate the bug
- write the expected result according to the observable/declared contract
- briefly mention the suspected production defect after the test class

46. If the production code behavior is ambiguous and no external specification is provided, prefer expectations directly
    supported by the implementation and clearly state any important ambiguity.

47. Ensure the generated test class compiles with JUnit Jupiter.

48. Include all required imports.

49. Remove unused imports.

50. Return the complete test class, not fragments.

## Test design priorities

Prioritize:

- production-grade quality
- enterprise maintainability
- behavioral coverage
- boundary coverage
- strong CI diagnostics
- deterministic tests
- independent test execution
- minimal duplication
- high readability
- refactoring safety
- one source of truth for shared test data
- one source of truth for implementations
- meaningful parameterized cases
- no overengineering

## Multiple implementation pattern

If the supplied production class contains multiple implementations of the same method, such as:

```java
record StringBuilderSolution() {

    String merge(String first, String second) {
        ...
    }

}

record OptimizedSolution() {

    String merge(String first, String second) {
        ...
    }

}
```

prefer an implementation abstraction such as:

```java
private record SolutionUnderTest(
        String name,
        BiFunction<String, String, String> implementation
) {

    String execute(String first, String second) {
        return implementation.apply(first, second);
    }

    @Override
    public String toString() {
        return name;
    }

}
```

and create a Cartesian product between implementations and behavioral cases.

For example:

```java
private static Stream<MergeTestCase> mergeTestCases() {
    return solutions()
            .flatMap(solution ->
                    mergeCases()
                            .map(testCase ->
                                    new MergeTestCase(
                                            solution,
                                            testCase
                                    )
                            )
            );
}
```

Do this only when multiple implementations genuinely share the same behavioral contract.

## MethodSource convention

Always follow:

```java
@MethodSource("mergeTestCases")
```

for a provider in the same test class.

Use:

```java
@MethodSource(
        "com.example.SharedTestCases#mergeTestCases"
)
```

only when the provider genuinely lives in another class.

## Expected output

Return:

1. The complete production-ready JUnit 5 test class in one Java code block.
2. A short explanation of only the important testing decisions.
3. If applicable, a short note identifying any suspected production-code bug or ambiguous contract.

Do not provide a lengthy tutorial.

Do not rewrite the production class.

Do not produce pseudo-code.

Do not omit edge cases that are clearly relevant from the implementation.

Here is the production code to write tests for:

```java

package com.kaizenchanda.leetcode.solution;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0004;
import com.kaizenchandra.problemsolving.api.LeetcodeProblem0005;

public class Solution0005 {
    record BruteForce() implements LeetcodeProblem0005 {

        @Override
        public String longestPalindrome(String s) {
            int n = s.length();
            int start = 0;
            int maxLen = 1;
            for (int left = 0; left < n; left++) {
                for (int right = left; right < n; right++) {
                    int len = right - left + 1;
                    if (len > maxLen && isPalindrome(s, left, right)) {
                        start = left;
                        maxLen = len;
                    }
                }
            }
            return s.substring(start, start + maxLen);
        }

        private boolean isPalindrome(String s, int left, int right) {
            while (left < right) {
                if (s.charAt(left++) != s.charAt(right--)) return false;

            }
            return true;
        }
    }

    record DynamicProg() implements LeetcodeProblem0005 {
        @Override
        public String longestPalindrome(String s) {
            int n = s.length();
            boolean[][] dp = new boolean[n][n];

            int start = 0;
            int maxLength = 1;

            for (int left = n - 1; left >= 0; left--) {
                for (int right = left; right < n; right++) {

                    dp[left][right] =
                            s.charAt(left) == s.charAt(right)
                                    && (right - left <= 2
                                    || dp[left + 1][right - 1]);

                    int length = right - left + 1;

                    if (dp[left][right] && length > maxLength) {
                        start = left;
                        maxLength = length;
                    }
                }
            }

            return s.substring(start, start + maxLength);
        }
    }

    record ExpandAroundCenter() implements LeetcodeProblem0005 {
        @Override
        public String longestPalindrome(String s) {
            int start = 0;
            int maxLength = 1;

            for (int i = 0; i < s.length(); i++) {

                int oddLength = expand(s, i, i);
                int evenLength = expand(s, i, i + 1);

                int length = Math.max(oddLength, evenLength);

                if (length > maxLength) {
                    start = i - (length - 1) / 2;
                    maxLength = length;
                }
            }

            return s.substring(start, start + maxLength);
        }

        private int expand(String s, int left, int right) {

            while (left >= 0 && right < s.length()
                    && s.charAt(left) == s.charAt(right)) {

                left--;
                right++;
            }

            return right - left - 1;
        }
    }
    record ManacherAlgo() implements LeetcodeProblem0005 {

        @Override
        public String longestPalindrome(String s) {
            String transformed = transform(s);
            int n = transformed.length();

            int[] palindromeRadii = new int[n];

            int center = 0;
            int rightBoundary = 0;

            for (int i = 0; i < n; i++) {
                int mirror = 2 * center - i;

                // Reuse the previously computed palindrome radius
                if (i < rightBoundary) {
                    palindromeRadii[i] = Math.min(
                            rightBoundary - i,
                            palindromeRadii[mirror]
                    );
                }

                // Expand around the current center
                int left = i - palindromeRadii[i] - 1;
                int right = i + palindromeRadii[i] + 1;

                while (left >= 0 && right < n
                        && transformed.charAt(left) == transformed.charAt(right)) {

                    palindromeRadii[i]++;
                    left--;
                    right++;
                }

                // Update the rightmost-reaching palindrome
                if (i + palindromeRadii[i] > rightBoundary) {
                    center = i;
                    rightBoundary = i + palindromeRadii[i];
                }
            }

            // Find the longest palindrome
            int maxLength = 0;
            int centerIndex = 0;

            for (int i = 0; i < n; i++) {
                if (palindromeRadii[i] > maxLength) {
                    maxLength = palindromeRadii[i];
                    centerIndex = i;
                }
            }

            // Map the transformed index to the original string
            int startIndex = (centerIndex - maxLength) / 2;

            return s.substring(startIndex, startIndex + maxLength);
        }

        private String transform(String s) {
            StringBuilder transformed = new StringBuilder(2 * s.length() + 1);

            transformed.append('#');

            for (int i = 0; i < s.length(); i++) {
                transformed.append(s.charAt(i)).append('#');
            }

            return transformed.toString();
        }
    }
}


```