package com.kaizenchandra.leetcode.solution.hard;

/**
 * LeetCode 10. Regular Expression Matching.
 * Matches the entire input against a pattern with literal characters, dot, and star.
 *
 * @see <a href="https://leetcode.com/problems/regular-expression-matching/description/">LeetCode problem</a>
 */
public class Solution0010 {

    private static boolean hasStar(String pattern, int index) {
        return index + 1 < pattern.length() && pattern.charAt(index + 1) == '*';
    }

    private static boolean matchesCharacter(char textCharacter, char patternCharacter) {
        return patternCharacter == '.' || patternCharacter == textCharacter;
    }

    private static void matchEmptyText(String pattern, boolean[] row) {
        row[0] = true;
        for (int length = 2; length <= pattern.length(); length++) {
            row[length] = pattern.charAt(length - 1) == '*' && row[length - 2];
        }
    }

    private static void fillRow(String pattern, char textCharacter, boolean[] previous,
                                boolean[] current) {
        current[0] = false;
        for (int length = 1; length <= pattern.length(); length++) {
            char patternCharacter = pattern.charAt(length - 1);
            if (patternCharacter == '*') {
                // Skip the atom and star, or consume one character with the same pattern.
                current[length] = length >= 2 && (current[length - 2]
                        || (previous[length] && matchesCharacter(textCharacter, pattern.charAt(length - 2))));
            } else {
                current[length] = previous[length - 1] && matchesCharacter(textCharacter, patternCharacter);
            }
        }
    }

    /**
     * <h2>Approach: Full-String Matching with the Java Regex Engine</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I pass the input pattern to Java's regex engine and request a full match. For LeetCode's small
     * grammar, the engine already supports literals, dot, and greedy repetition, so the method is concise.
     * The engine compiles the pattern on this call and can backtrack when a greedy repeat consumes too
     * much or a later literal fails. That makes the code easy to use, but also gives up the predictable
     * polynomial bound of the dynamic programming approaches. Java regex semantics become part of this
     * implementation's contract.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * For valid problem patterns and lowercase input, Java's corresponding regex operators implement the
     * required full-match semantics.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Pass {@code pattern} to {@code text.matches(pattern)} .</li>
     *   <li>Let the engine compile, match the entire input, and return its boolean result.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code text.matches(pattern)} includes pattern compilation on each invocation.</li>
     *   <li>Internal backtracking and failure propagation belong to the library matcher.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: text = "aaa", pattern = "a*a"
     * The engine compiles a greedy a* followed by literal a.
     * a* can consume all three a characters. The final a then has no input.
     * Backtracking leaves one a for the literal, and the full text is consumed.
     * Output: true.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * For the problem's grammar and alphabet, matching a compiled pattern over the entire string accepts
     * exactly the strings described by that pattern.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> Depends on the engine and pattern. Even the problem's grammar permits
     *       combinatorially many allocations of m characters among repeated atoms in an n-unit pattern,
     *       for example adjacent {@code a*} atoms followed by a failing literal.</li>
     *   <li><b>Auxiliary space.</b> Includes compiled pattern storage and engine matching frames. For the
     *       basic grammar, O(m + n + 1) is a conservative live-space bound. Output is boolean.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An invalid Java pattern can throw {@code PatternSyntaxException} .</li>
     *   <li>Java's default dot excludes line terminators, which the problem's lowercase input excludes
     *       already.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses a compact standard-library implementation with familiar regular expression behavior.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Extended Java syntax can accept patterns outside the problem grammar. Deep backtracking may
     *       exhaust the Java stack. DP gives a direct bounded implementation.</li>
     * </ul>
     */
    public record BruteForce() {
        public boolean isMatch(String text, String pattern) {
            return text.matches(pattern);
        }
    }

    /**
     * <h2>Approach: Recursive Suffix Matching</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I represent the remaining work with an index into the text and another into the pattern. At a
     * starred atom I first try consuming zero characters and skip the atom and star. If that path fails
     * and the current character matches, I consume one character while keeping the same pattern position.
     * Ordinary atoms require a match and advance both indices. The recursion ends when the pattern is
     * exhausted and then checks that the text is exhausted too. The trade-off is that different paths can
     * recompute identical suffix states. I check whether the current text character matches before taking
     * the consuming branch, so an exhausted text can still skip any remaining starred atoms. Every branch
     * advances at least one index. The stack depth is therefore linear even though a failing input can
     * force exponentially many branches.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The choices for a starred atom are exactly zero occurrences or one valid occurrence followed by the
     * same repetition problem.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start {@code match()} at offsets zero.</li>
     *   <li>If the pattern is exhausted, return whether the text is exhausted too.</li>
     *   <li>Determine whether the heads match and test whether the current atom has a following star.</li>
     *   <li>Use the zero-occurrence branch first for a star. Otherwise advance both indices on a matching
     *       atom.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code hasStar()} looks ahead one pattern position.</li>
     *   <li>{@code firstMatches} checks the text bound before reading its character.</li>
     *   <li>The logical OR short-circuits when skipping a star already succeeds.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: text = "aa", pattern = "a*b*"
     * Start: state (textIndex, patternIndex) = (0,0).
     * Skip a*: (0,2). Skipping b* leaves unconsumed text, and b cannot consume a.
     * Consume a: (1,0). Its skip branch fails in the same way.
     * Consume a: (2,0). Skip a*, then b*, to reach (2,4).
     * Output: true.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The branches partition all ways of matching a valid leading atom. Every recursive transition
     * advances at least one index, so the suffix recursion ends and checks every needed choice.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(2^(m + n)) worst-case upper bound for text length m and pattern length n, from
     *       a binary recursion tree of depth O(m + n).</li>
     *   <li><b>Auxiliary space.</b> O(m + n + 1) stack frames. Output is boolean.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty text can match a chain of starred atoms.</li>
     *   <li>An empty pattern matches only empty text. Malformed patterns are outside the recurrence's
     *       contract.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Directly exposes both star choices and can short-circuit quickly on a successful early branch.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Repeated states can make a late failure costly. Memoization avoids recomputation, and
     *       bottom-up DP avoids recursion depth.</li>
     * </ul>
     */
    public record Backtracking() {
        private static boolean match(String text, String pattern, int textIndex, int patternIndex) {
            if (patternIndex == pattern.length()) {
                return textIndex == text.length();
            }

            boolean firstMatches = textIndex < text.length()
                    && matchesCharacter(text.charAt(textIndex), pattern.charAt(patternIndex));
            if (hasStar(pattern, patternIndex)) {
                return match(text, pattern, textIndex, patternIndex + 2)
                        || (firstMatches && match(text, pattern, textIndex + 1, patternIndex));
            }
            return firstMatches && match(text, pattern, textIndex + 1, patternIndex + 1);
        }

        public boolean isMatch(String text, String pattern) {
            return match(text, pattern, 0, 0);
        }
    }

    /**
     * <h2>Approach: Memoized Recursive Suffix Matching</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I use the same state definition as recursive matching, with the text and pattern indices identifying
     * a suffix pair. I store the decision in a Boolean matrix because null can mean the state is still
     * unknown. I return cached results before evaluating the suffix, and I cache false as well as true.
     * Each state either terminates or transitions to later indices, so there are only quadratically many
     * states in the two lengths. Memoization keeps the recursive reasoning but adds a table and keeps the
     * call stack. The pattern includes a valid position just after its last symbol, and the text has an
     * equivalent exhausted position. I include both in the table so those base cases can be cached too.
     * This is useful when adjacent starred atoms reach the same suffix by consuming different numbers of
     * characters.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Different allocations of characters across adjacent stars can lead to the same pair of suffix
     * indices.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate the nullable {@code memo} table including both exhausted positions.</li>
     *   <li>Check the cache at the start of {@code backtrack()} .</li>
     *   <li>Apply the pattern-end, star-skip, star-consume, or single-atom rule.</li>
     *   <li>Cache the decision and return it.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code memo[textIndex][patternIndex]} is null until first evaluation.</li>
     *   <li>The skip branch advances the pattern by two, while star consumption advances only the text
     *       index.</li>
     *   <li>Cached {@code false} results avoid retrying known failures.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: text = "aa", pattern = "a*a*b"
     * Start: memo is all null, state (0,0).
     * Skip the first a* to (0,2). The second a* tries skipping to (0,4), where b fails.
     * Its consume branches reach (1,2), then (2,2). All fail and the states are cached.
     * The first a* consumes one a to (1,0), then skips to (1,2) and reads cached false. Its remaining branches also fail.
     * Output: false.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * An evaluated state uses the same complete suffix recurrence as backtracking. Since neither index
     * ever decreases, memoization only replaces a repeated evaluation with its already-computed result.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O((m + 1)(n + 1)) for text length m and pattern length n, including rectangular
     *       allocation and at most one evaluation per state.</li>
     *   <li><b>Auxiliary space.</b> O((m + 1)(n + 1)) table references and O(m + n + 1) call stack. Output
     *       is boolean.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty text can skip starred atoms and still succeed.</li>
     *   <li>Public {@code backtrack()} assumes valid indices and a compatible memo table.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Can skip evaluating many reachable cells after short-circuiting and still caches both
     *       outcomes.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Allocates every table slot even when few states are visited. The rolling-row DP uses less live
     *       memory and avoids recursion.</li>
     * </ul>
     */
    public record DynamicProg() {
        public boolean isMatch(String text, String pattern) {
            Boolean[][] memo = new Boolean[text.length() + 1][pattern.length() + 1];
            return backtrack(text, pattern, 0, 0, memo);
        }

        public boolean backtrack(String text, String pattern, int textIndex, int patternIndex,
                                 Boolean[][] memo) {
            Boolean cached = memo[textIndex][patternIndex];
            if (cached != null) {
                return cached;
            }

            boolean matches;
            if (patternIndex == pattern.length()) {
                matches = textIndex == text.length();
            } else {
                boolean firstMatches = textIndex < text.length()
                        && matchesCharacter(text.charAt(textIndex), pattern.charAt(patternIndex));
                if (hasStar(pattern, patternIndex)) {
                    matches = backtrack(text, pattern, textIndex, patternIndex + 2, memo)
                            || (firstMatches && backtrack(text, pattern, textIndex + 1, patternIndex, memo));
                } else {
                    matches = firstMatches && backtrack(text, pattern, textIndex + 1, patternIndex + 1, memo);
                }
            }

            memo[textIndex][patternIndex] = matches;
            return matches;
        }
    }

    /**
     * <h2>Approach: Bottom-Up Prefix Match Table</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I let each cell represent whether a text prefix matches a pattern prefix. For empty text I mark the
     * empty pattern and any prefix formed completely from starred pairs. In each following row a literal
     * or dot extends a matching diagonal cell. A star either removes the last atom and star from the
     * current prefix or consumes one more matching character, using the previous row. Once every
     * dependency is in place, the bottom-right cell gives the full match. Time and space both scale with
     * the product of the two lengths. I fill columns from left to right because the skip branch reads a
     * cell two columns earlier in the same row. The consume branch reads the same column in the preceding
     * row, which captures having matched another repetition. This order also handles zero occurrences
     * without special work for each text character.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Prefix states turn recursive choices into lookups in the current row or the preceding row.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate {@code matches} , including empty prefixes.</li>
     *   <li>Initialize the empty text row with {@code matchEmptyText()} .</li>
     *   <li>Fill each subsequent row from left to right through {@code fillRow()} .</li>
     *   <li>Return the cell for both complete inputs.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code matches[length]} is the current text-prefix row.</li>
     *   <li>For a terminal star, {@code current[length - 2]} is the zero-use case, and
     *       {@code previous[length]} is reuse of that atom.</li>
     *   <li>For an ordinary atom, use {@code previous[length - 1]} plus a character match.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: text = "ab", pattern = "a*b"
     * Pattern prefixes: empty, a, a*, a*b.
     * Empty text row: [T, F, T, F].
     * Row for "a": [F, T, T, F]. Star consumes a from the previous row.
     * Row for "ab": [F, F, F, T]. Literal b extends the previous a* match.
     * Output: true.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The initial row covers exactly those valid pattern prefixes that can match empty text. Each
     * recurrence covers every way the final pattern atom can match, and the fill order supplies all
     * dependencies.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O((m + 1)(n + 1)) for text length m and pattern length n.</li>
     *   <li><b>Auxiliary space.</b> O((m + 1)(n + 1)) booleans plus row references. Output is boolean.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An empty pattern only matches empty text.</li>
     *   <li>Consecutive valid starred pairs can make several entries true in the empty row.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Has no recursion and retains the full table for inspecting individual prefix decisions.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Always fills the entire table. The two-row version discards old rows and preserves the same
     *       transitions.</li>
     * </ul>
     */
    public record BottomUpDynamicProgramming() {
        public boolean isMatch(String text, String pattern) {
            boolean[][] matches = new boolean[text.length() + 1][pattern.length() + 1];
            matchEmptyText(pattern, matches[0]);

            for (int length = 1; length <= text.length(); length++) {
                fillRow(pattern, text.charAt(length - 1), matches[length - 1], matches[length]);
            }
            return matches[text.length()][pattern.length()];
        }
    }

    /**
     * <h2>Approach: Rolling-Row Dynamic Programming</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I keep the prefix-match recurrence but only retain two rows. To compute a row I need the preceding
     * text prefix and the already-filled earlier columns in the current row. After processing each text
     * character I swap the buffers, so the newly completed row becomes the previous row for the next
     * character. The final answer is in that completed buffer. This keeps the full DP time bound while
     * reducing working space to the pattern length. I initialize the empty-text row once so a chain of
     * starred atoms can match before any characters are consumed. A star checks a column two places
     * earlier in the buffer for zero uses and reads the preceding row for another use. The row is
     * overwritten before it becomes the previous row, so I do not need a separate clearing pass.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * No transition reaches more than one text row back, so completed rows can be recycled immediately.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate {@code previous} and {@code current} for pattern prefixes.</li>
     *   <li>Initialize the empty-text row with {@code matchEmptyText()} .</li>
     *   <li>For each text unit, run {@code fillRow()} , then exchange the two references using
     *       {@code completed} .</li>
     *   <li>Return the final cell in {@code previous} .</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code fillRow()} resets column zero and overwrites every other cell, so stale values in the
     *       recycled buffer are safe.</li>
     *   <li>The star-skip dependency uses an earlier column in the current row.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: text = "ba", pattern = "b*a"
     * Columns: empty, b, b*, b*a.
     * Start: previous = [T,F,T,F], current = [F,F,F,F].
     * Read b: fill [F,T,T,F], then swap.
     * Read a: overwrite the recycled row with [F,F,F,T], using the preceding b* match, then swap.
     * Output: previous[3] = true.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * At the beginning of each iteration {@code previous} represents the preceding text prefix. The
     * recurrence builds the next row from that invariant and swaps it into place without losing a needed
     * cell.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O((m + 1)(n + 1)) for text length m and pattern length n.</li>
     *   <li><b>Auxiliary space.</b> O(n + 1), with scalar output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>When the text is empty, the initialized row is returned directly.</li>
     *   <li>A nonempty text forces the empty-pattern column to false on every iteration.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Bounds live storage by pattern length and avoids recursion and per-row allocation.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Keeps only the latest rows, so earlier prefix decisions cannot be inspected afterward. Pattern
     *       syntax is assumed valid.</li>
     * </ul>
     */
    public record OptimizeSolution() {
        public boolean isMatch(String text, String pattern) {
            boolean[] previous = new boolean[pattern.length() + 1];
            boolean[] current = new boolean[pattern.length() + 1];
            matchEmptyText(pattern, previous);

            for (int index = 0; index < text.length(); index++) {
                fillRow(pattern, text.charAt(index), previous, current);
                boolean[] completed = current;
                current = previous;
                previous = completed;
            }
            return previous[pattern.length()];
        }
    }
}
