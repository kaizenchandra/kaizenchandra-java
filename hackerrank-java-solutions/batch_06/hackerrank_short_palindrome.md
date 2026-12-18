# Problem 128: Short Palindrome

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 128 |
| Platform | HackerRank |
| Problem title | Short Palindrome |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Streaming subsequence counts by phase |
| Secondary patterns | Frequency counting, modular arithmetic |
| Data structures | Singles, ordered pairs and ready-triples tables |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(nU + U²) |
| Auxiliary space complexity | O(U²) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/short-palindrome/problem) |
| Verification status | Verified |

## 2. Problem statement

Count tuples i<j<k<l such that s[i]=s[l] and s[j]=s[k]. Count each index tuple separately, including those with all four letters equal, and reduce modulo 1,000,000,007.

## 3. Constraints

The string contains 1–1,000,000 characters from the 26 lowercase letters. The number of tuples can grow as C(n,4), so counts are reduced as they are updated.

## 4. Input and output format

### Input format

Read the single lowercase string.

### Output format

Return the number of length-four palindromic subsequences modulo 1,000,000,007.

### Function signature

```java
public static int shortPalindrome(String s)
```

### Sample input

Official sample.

```text
kkkkkkz
```

### Sample output

```text
15
```

### Sample explanation

Only k can furnish matching endpoints and matching middle characters in kkkkkkz. Choosing any four of the six k indices gives 15.

## 5. Interview explanation

I build subsequences left to right. For each outer letter a, I track single a characters, ordered pairs ab for each middle letter b, and triples abb aggregated across b. If the next letter is c, it first closes all ready triples whose outer letter is c. It can then extend existing pairs ac to triples acc, then extend single a characters to pairs ac. Finally I add it to the singles. Updating in that order matters because each chosen index must be strictly later than the others. Only the character of the new position changes, so each step loops over the possible outer letters. The alphabet is fixed, and modular addition keeps the state bounded. As a quick check, when every letter is the same the count must equal the number of ways to choose any four positions.

## 6. Algorithmic intuition and pattern recognition

The required equality pattern is a sequence of four stages. After the second middle character has matched, its identity no longer influences the final closure, so triples can be combined by outer letter.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all four-index tuples and check the palindrome conditions.

### Algorithm

1. Choose four strictly increasing indices.
2. Test both matching pairs.
3. Count successes modulo the required modulus.

### Pseudocode

```text
for i<j<k<l:
    if s[i]==s[l] and s[j]==s[k]: add 1 to answer
```

### Complexity

Time O(n⁴). Auxiliary space O(1).

### Limitations

Only feasible for tiny strings.

## 8. Approach 2 — Improved solution

Keep counts of abb separately for every pair (a,b) and sum matching triples across b when a letter closes them.

Time O(nU + U²). Auxiliary space O(U²). The third-letter identity is useful for breakdowns by middle letter, but the total only needs one triple counter per outer letter.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Apply the current letter to stages in descending length order so it contributes once to any given tuple.

### 9.2 Algorithm

1. For each current letter c, add ready[c] to the answer.
2. For every a extend old ac pairs to acc triples.
3. For every a extend older a singles to ac pairs.
4. Count the current c as a new singleton.

### 9.3 Data structure selection

single[a] counts seen a indices. pair[a][b] counts ab subsequences. ready[a] counts abb across all b.

### 9.4 Pseudocode

```text
for c in s:
    answer += ready[c] mod M
    for a in alphabet:
        ready[a] += pair[a][c] mod M
        pair[a][c] += single[a] mod M
    single[c]++
```

### 9.5 Algorithm visualization

Section 12 traces which completed subsequences are available at each index.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    private static final int MOD = 1_000_000_007;
    private static final int ALPHABET = 26;

    public static int shortPalindrome(String s) {
        int[] single = new int[ALPHABET];
        int[][] pair = new int[ALPHABET][ALPHABET];
        int[] ready = new int[ALPHABET];
        int answer = 0;
        for (int i = 0; i < s.length(); i++) {
            int letter = s.charAt(i) - 'a';
            answer = add(answer, ready[letter]);
            for (int outer = 0; outer < ALPHABET; outer++) {
                ready[outer] = add(ready[outer], pair[outer][letter]);
                pair[outer][letter] = add(pair[outer][letter], single[outer]);
            }
            single[letter]++;
        }
        return answer;
    }

    private static int add(int first, int second) {
        int sum = first + second;
        return sum >= MOD ? sum - MOD : sum;
    }
}
```

## 11. Code walkthrough

- A closure reads the triple count before any triple can include the current character.
- Within each row, updating ready before pair avoids reusing the current index for both middle characters.
- The int addition adds two values below the modulus and therefore fits signed int.

## 12. Detailed dry run

### Input

```text
abbaa
```

### Initial state

All counters start at zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | a at index 0 | Record singleton | single[a]=1 | 0 |
| 2 | b at index 1 | Extend old a | pair[a][b]=1 | 0 |
| 3 | b at index 2 | Complete abb first | ready[a]=1, pair[a][b]=2 | 0 |
| 4 | a at index 3 | Close abb with a | First abba, then record new pairs | 1 |
| 5 | a at index 4 | Close the earlier abb again | Second abba with another index | 2 |

### Final output

```text
2
```

## 13. Proof of correctness

After each prefix, singles, pairs, and ready triples count exactly the corresponding subsequences modulo M. Initially all counts are zero. Each new completed palindrome ends at the current index and extends precisely a ready triple with the same outer letter. Similarly every new triple extends exactly one old pair with the matching second middle letter, and every new pair extends a singleton. The update order ensures extensions use only earlier indices and gives each tuple exactly one closing event.

## 14. Time and space complexity analysis

### Time complexity

For n characters and alphabet size U=26, each character updates U entries. Initializing the tables costs O(U²). With fixed U, time is linear in n.

### Space complexity

Pairs take O(U²) space, singles and triples O(U), and the result is scalar.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n⁴) | O(1) | Direct index-domain oracle |
| Per-pair triple counts | O(nU + U²) | O(U²) | More state than the aggregate needs |
| Recommended | O(nU + U²) | O(U²) | Counts tuples without storing positions |

## 15. Edge cases and boundary conditions

- Strings shorter than four have zero answer.
- All-equal strings contribute C(n,4).
- Repeated characters at different indices form different tuples.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | kkkkkkz | 15 | Official sample | TESTED |
| TC02 | abbaab | 4 | Official sample | TESTED |
| TC03 | akakak | 2 | Official sample | TESTED |
| TC04 | ghhggh | 4 | Official sample | TESTED |
| TC05 | q | 0 | Minimum length | TESTED |
| TC06 | zzzz | 1 | Four equal characters | TESTED |
| TC07 | abxba | 1 | Gapped palindrome | TESTED |
| TC08 | abbaa | 2 | Detailed dry run | TESTED |
| TC09 | Million equal characters (generated) | 85121780 | Million equal characters | TESTED |

## 17. Common mistakes and interview pitfalls

- Updating singles or pairs too early can use the same position twice.
- Counting substrings instead of subsequences excludes valid gapped tuples.
- Deferring the modulus until the final answer can overflow.

## 18. Interview follow-up questions and answers

- **Can it work as a stream?** Yes, each new character only needs the accumulated state.
- **How can you count each outer-middle combination?** Keep triples indexed by both a and b and update a separate result per pair.
- **Why use int for modular addition?** Twice the largest residue remains below Integer.MAX_VALUE.

## 19. Key takeaways and revision notes

Build index-ordered subsequences from longest extension to shortest and aggregate state once a letter is no longer needed.

- Time O(nU + U²).
- Auxiliary space O(U²).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Short Palindrome](https://www.hackerrank.com/challenges/short-palindrome/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 4 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used four-index tuple enumeration.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
