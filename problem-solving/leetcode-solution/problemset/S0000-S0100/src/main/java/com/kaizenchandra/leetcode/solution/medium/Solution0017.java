package com.kaizenchandra.leetcode.solution.medium;

import java.util.ArrayList;
import java.util.List;

/**
 * LeetCode 17. Letter Combinations of a Phone Number.
 * Enumerates one keypad letter per digit for digits 2 through 9.
 *
 * @see <a href="https://leetcode.com/problems/letter-combinations-of-a-phone-number/description/">LeetCode problem</a>
 */
public class Solution0017 {

    private static final String[] KEYPAD = {
            "", "", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"
    };

    private static String[] choicesFor(String digits) {
        String[] choices = new String[digits.length()];
        for (int index = 0; index < choices.length; index++) {
            String letters = KEYPAD[digits.charAt(index) - '0'];
            if (letters.isEmpty()) {
                return new String[0];
            }
            choices[index] = letters;
        }
        return choices;
    }

    /**
     * <h2>Approach: Depth-First Backtracking with a Reused Buffer</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I convert each digit to its keypad letters and treat each position as one choice in a product. I
     * recurse through the positions, writing each chosen letter into a shared char buffer. At the final
     * depth I copy the buffer into a string and add it to the result. On return the next choice overwrites
     * the same slot. This generates the required combinations directly, with linear working storage beyond
     * the output.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A partial combination is determined by the choices for the positions already assigned. Every legal
     * extension adds one letter at the next position.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Build {@code choices} with the keypad helper and create the output list.</li>
     *   <li>If there are choices, allocate one {@code combination} buffer and start at index zero.</li>
     *   <li>For each candidate letter, write the slot and recurse to the next index.</li>
     *   <li>At full depth, construct one string and return to the caller.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code index} is the next digit position to fill.</li>
     *   <li>A recursive return leaves a stale suffix, which is overwritten before another leaf.</li>
     *   <li>{@code new String(combination)} copies the completed characters.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: digits = "23", choices = ["abc", "def"]
     * Start: empty result and a two-slot buffer.
     * Choose a at index 0. Try d, e, f at index 1, emitting ad, ae, af.
     * Backtrack to index 0, try b and then c, each with d, e, f.
     * Output: ["ad", "ae", "af", "bd", "be", "bf", "cd", "ce", "cf"].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each root-to-leaf path picks exactly one permitted letter per digit. Every such path is visited once
     * and each leaf is copied before the buffer changes.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + nk) for n valid digits and k complete combinations, including copying their
     *       characters.</li>
     *   <li><b>Auxiliary space.</b> O(1 + n) for choices, buffer, and recursion. Output is O(1 + nk).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input and encountered digits 0 or 1 yield an empty list.</li>
     *   <li>A non-digit can cause an out-of-bounds keypad access if validation has not already returned.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Generates each output once without allocating strings for intermediate prefixes.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Recursion depth grows with digit count. Mixed-radix enumeration gives the same order using an
     *       iterative loop.</li>
     * </ul>
     */
    public record Solution() {
        private static void backtrack(String[] choices, int index, char[] combination, List<String> combinations) {
            if (index == choices.length) {
                combinations.add(new String(combination));
                return;
            }

            String letters = choices[index];
            for (int letter = 0; letter < letters.length(); letter++) {
                combination[index] = letters.charAt(letter);
                backtrack(choices, index + 1, combination, combinations);
            }
        }

        public List<String> letterCombinations(String digits) {
            String[] choices = choicesFor(digits);
            List<String> combinations = new ArrayList<>();
            if (choices.length > 0) {
                backtrack(choices, 0, new char[choices.length], combinations);
            }
            return combinations;
        }
    }

    /**
     * <h2>Approach: Breadth-First Expansion of Prefix Strings</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I work one digit at a time, starting with one empty prefix. For each digit I extend every current
     * prefix with each of its letters and collect those strings in a new list. That new layer becomes the
     * starting point for the following digit. The output layer contains exactly the full combinations. The
     * approach avoids recursion and is easy to trace by levels, but it allocates intermediate strings that
     * the depth-first version can avoid.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * One layer represents all combinations for the digits processed so far. The next layer is their
     * Cartesian product with the current digit's letters.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Resolve {@code choices} and return an empty list if there are none.</li>
     *   <li>Seed {@code combinations} with the empty string.</li>
     *   <li>For each letter group, append every prefix-plus-letter string to {@code next} .</li>
     *   <li>Replace the current list and return it after the final group.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code combinations} is consumed in insertion order, preserving deterministic keypad order.</li>
     *   <li>{@code next} grows alongside the current layer before their roles switch.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: digits = "23", choices = ["abc", "def"]
     * Seed: combinations = [""].
     * After digit 2: ["a", "b", "c"].
     * Extend a with d, e, f, then b and c in the same way.
     * Output: ["ad", "ae", "af", "bd", "be", "bf", "cd", "ce", "cf"].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The seed is the sole prefix of length zero. Extending all previous prefixes with all current letters
     * yields every next-length prefix exactly once.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + nk) for n valid digits and k full combinations. Each prefix layer grows by
     *       at least a factor of three and building a length-d string costs O(d).</li>
     *   <li><b>Auxiliary space.</b> O(1 + n + (n - 1)p) for nonempty valid input, where p is the number of
     *       prefixes at depth n - 1. Output is O(1 + nk) and the intermediate space can be of the same
     *       order.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Returns an empty list for empty input or encountered digits 0 or 1.</li>
     *   <li>A single digit directly expands the empty prefix into its letters. Non-digits can produce an
     *       invalid keypad index.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses an iterative layer rule and makes the combinations after each digit explicit.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Retains full intermediate layers and materializes strings for them. Backtracking only copies
     *       completed combinations.</li>
     * </ul>
     */
    public record BreadthFirst() {
        public List<String> letterCombinations(String digits) {
            String[] choices = choicesFor(digits);
            List<String> combinations = new ArrayList<>();
            if (choices.length == 0) {
                return combinations;
            }

            combinations.add("");
            for (String letters : choices) {
                List<String> next = new ArrayList<>();
                for (String prefix : combinations) {
                    for (int letter = 0; letter < letters.length(); letter++) {
                        next.add(prefix + letters.charAt(letter));
                    }
                }
                combinations = next;
            }
            return combinations;
        }
    }

    /**
     * <h2>Approach: Iterative Mixed-Radix Enumeration</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I treat the choice at each keypad position like a digit on an odometer. A position has three or four
     * possible values. I start with the first letter at every position and emit that string, then
     * increment the rightmost letter index. When a position wraps I reset it and carry left. Once the
     * carry leaves the first position, every combination has been emitted. This avoids both recursion and
     * intermediate prefixes, with linear working space outside the result.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A mixed-radix counter visits all tuples in keypad order when each position's radix is its number of
     * available letters.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Resolve {@code choices} and handle an empty set of choices.</li>
     *   <li>Initialize {@code letterIndices} to zero and fill {@code combination} with the first letters.</li>
     *   <li>Emit a string, then advance from the right until an index succeeds or the carry wraps the
     *       whole counter.</li>
     *   <li>Return on a carry past position zero.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code nextLetter < letters.length()} detects whether the current place can advance.</li>
     *   <li>On wrap, the implementation resets both the numeric index and the matching buffer character.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: digits = "27", choices = ["abc", "pqrs"]
     * Start: letterIndices = [0,0], combination = "ap".
     * Emit ap, aq, ar, as while the right digit advances.
     * After as, reset right to p and carry left to b. Emit bp through bs, then cp through cs.
     * Carry from cs resets both positions and leaves index = -1.
     * Output: ["ap","aq","ar","as","bp","bq","br","bs","cp","cq","cr","cs"].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The buffer and the counter represent the same tuple throughout. Incrementing with carry advances to
     * its unique successor, and wrapping every position occurs only after the final tuple.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + nk) for n valid digits and k combinations, including copies of the
     *       n-character buffer.</li>
     *   <li><b>Auxiliary space.</b> O(1 + n) for choices and the two arrays. Output is O(1 + nk).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input and encountered digits 0 or 1 yield no combinations.</li>
     *   <li>A four-letter digit simply uses a larger radix. Non-digits can fail during keypad lookup.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Produces the depth-first order without recursive calls or intermediate prefix allocations.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Maintains two parallel arrays and explicit carry logic. The recursive version expresses the
     *       same product more directly.</li>
     * </ul>
     */
    public record MixedRadix() {
        public List<String> letterCombinations(String digits) {
            String[] choices = choicesFor(digits);
            List<String> combinations = new ArrayList<>();
            if (choices.length == 0) {
                return combinations;
            }

            int[] letterIndices = new int[choices.length];
            char[] combination = new char[choices.length];
            for (int index = 0; index < choices.length; index++) {
                combination[index] = choices[index].charAt(0);
            }

            while (true) {
                combinations.add(new String(combination));
                // Advance the rightmost letter and carry left when a position wraps.
                int index = choices.length - 1;
                while (index >= 0) {
                    String letters = choices[index];
                    int nextLetter = letterIndices[index] + 1;
                    if (nextLetter < letters.length()) {
                        letterIndices[index] = nextLetter;
                        combination[index] = letters.charAt(nextLetter);
                        break;
                    }
                    letterIndices[index] = 0;
                    combination[index] = letters.charAt(0);
                    index--;
                }
                if (index < 0) {
                    return combinations;
                }
            }
        }
    }
}
