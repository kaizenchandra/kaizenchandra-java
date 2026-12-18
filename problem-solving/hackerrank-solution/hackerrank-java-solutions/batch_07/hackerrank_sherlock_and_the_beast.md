# Problem 154: Sherlock and The Beast

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 154 |
| Platform | HackerRank |
| Problem title | Sherlock and The Beast |
| Difficulty | Easy |
| Category | Mathematics |
| Primary pattern | Digit-count congruences |
| Secondary patterns | Greedy lexicographic construction |
| Data structures | StringBuilder and scalar counts |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/sherlock-and-the-beast/problem) |
| Verification status | Verified |

## 2. Problem statement

Construct the largest n-digit number using only 5 and 3, with a count of 5s divisible by three and a count of 3s divisible by five. Print −1 if no arrangement exists.

## 3. Constraints

There are 1–20 cases with 1–100,000 digits. Output can far exceed numeric types, so construct it as text.

## 4. Input and output format

### Input format

Read t followed by one digit count n per case.

### Output format

Print the largest valid decimal string, or -1, on its own line. The method returns void.

### Function signature

```java
public static void decentNumber(int n)
```

### Sample input

Official sample.

```text
4
1
3
5
11
```

### Sample output

```text
-1
555
33333
55555533333
```

### Sample explanation

Length 1 is impossible. Length 3 uses three 5s, and length 5 uses five 3s. At length 11 the maximum uses six 5s followed by five 3s.

## 5. Interview explanation

For fixed digit counts, the largest decimal arrangement puts every 5 before every 3. Across valid counts, more fives always gives a larger result because the first position where two candidates differ would have a 5 in the candidate with more of them. So I want the smallest number of threes that makes the two divisibility conditions hold. If there are g groups of five threes, I require n minus five times g to be divisible by three. Modulo three, five is two and two is its own inverse, so g has residue two times n modulo three. The smallest group count in that residue is 0, 1 or 2. If even that consumes more digits than available the case is impossible. Otherwise building the output is the only linear work.

## 6. Algorithmic intuition and pattern recognition

The search is over counts, not permutations. Once a valid count of fives is chosen, ordering is forced by lexicographic maximization.

## 7. Approach 1 — Brute-force solution

### Intuition

Try every possible count of fives, record feasible counts and choose the greatest.

### Algorithm

1. Enumerate digit counts from zero to n.
2. Check each count and its complement for divisibility.
3. Build the string for the best feasible count.

### Pseudocode

```text
for count5 from n down to 0:
    if count5%3==0 and (n-count5)%5==0: print answer
```

### Complexity

Time O(n). Auxiliary space O(n) output buffering.

### Limitations

The count scan is cheap compared with writing large valid output, but still unnecessary.

## 8. Approach 2 — Improved solution

Try only feasible counts of threes: 0, 5 and 10 suffice before the congruence repeats.

Time O(n) including output. Auxiliary space O(n) output buffering. Testing these three options is equivalent. The formula directly identifies the first viable count without a loop.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Let 5g be the number of threes. The smallest nonnegative g with 5g≡n mod 3 gives the maximum number of fives.

### 9.2 Algorithm

1. Compute g=(2·(n mod 3)) mod 3.
2. Compute the threes count as 5g.
3. If the count exceeds n, print -1.
4. Otherwise append n−5g fives, followed by 5g threes.

### 9.3 Data structure selection

Counts fit in int. The StringBuilder is allocated at the final digit length.

### 9.4 Pseudocode

```text
threes = 5 * ((2*(n mod 3)) mod 3)
if threes > n: print -1
else print '5' repeated n-threes then '3' repeated threes
```

### 9.5 Algorithm visualization

Section 12 traces why small remainders can require all three possibilities for the threes count.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static void decentNumber(int n) {
        int groupsOfThreeDigits = n % 3 * 2 % 3;
        int threes = 5 * groupsOfThreeDigits;
        if (threes > n) {
            System.out.println("-1");
            return;
        }
        StringBuilder number = new StringBuilder(n);
        for (int i = 0; i < n - threes; i++) {
            number.append('5');
        }
        for (int i = 0; i < threes; i++) {
            number.append('3');
        }
        System.out.println(number);
    }
}
```

## 11. Code walkthrough

- Compute the remainder before multiplication for clear bounded arithmetic.
- Nonnegative remaining fives are automatically divisible by three.
- Appending larger digits first makes the result the greatest arrangement.

## 12. Detailed dry run

### Input

```text
1
13
```

### Initial state

The requested length is 13, so n modulo 3 is 1.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Solve group residue | g=(2×1) mod 3 | g=2 | Ten threes needed |
| 2 | Check availability | 10≤13 | Three fives remain | Feasible |
| 3 | Build output | Append 3 fives then 10 threes | 13 total digits | 5553333333333 |

### Final output

```text
5553333333333
```

## 13. Proof of correctness

Any arrangement with a 3 before a 5 can become larger by swapping them, so the maximal arrangement for any counts is sorted descending. With fives placed first, increasing their count increases the resulting decimal string. Feasibility requires threes=5g and n−5g divisible by three, equivalent to g≡2n modulo three. The implementation chooses the least nonnegative g in that class. If it exceeds the length budget no larger g can work; otherwise it gives the most fives and the maximal string.

## 14. Time and space complexity analysis

### Time complexity

Count calculation is O(1). For a feasible result building and writing n digits takes O(n), which is required by output size.

### Space complexity

The StringBuilder and output conversion hold O(n) characters; scalar working state is constant.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n) | O(n) output buffering | Simple count-based reference |
| Three residue candidates | O(n) including output | O(n) output buffering | Easy to derive without modular inverse terminology |
| Recommended | O(n) | O(n) | Direct feasibility and maximal digit counts |

## 15. Edge cases and boundary conditions

- n divisible by three gives only 5s.
- Length 5 gives only 3s.
- If the least valid group count does not fit, there is no solution.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 4<br>1<br>3<br>5<br>11 | -1<br>555<br>33333<br>55555533333 | Official sample | TESTED |
| TC02 | 1<br>2 | -1 | No feasible arrangement | TESTED |
| TC03 | 1<br>6 | 555555 | Only fives | TESTED |
| TC04 | 1<br>10 | 3333333333 | Only threes | TESTED |
| TC05 | 1<br>13 | 5553333333333 | Detailed dry run | TESTED |
| TC06 | Maximum output length (generated) | 555555555555555555555555… (100000 characters) | Maximum output length | TESTED |

## 17. Common mistakes and interview pitfalls

- Keeping a 3 before a 5 reduces the number for the same counts.
- Using integer arithmetic to store the decimal result overflows.
- The counts, rather than the resulting decimal number, are subject to the divisibility rules.

## 18. Interview follow-up questions and answers

- **How would you support different allowed group sizes?** Solve the corresponding linear congruence and check its least feasible solution.
- **Can you avoid a full string buffer?** Write repeated digits in chunks to a buffered output stream.
- **Why does the first feasible count of threes suffice?** Fewer threes means more leading fives, dominating all other valid arrangements.

## 19. Key takeaways and revision notes

Maximize the leading larger digit count by solving the smaller-digit count's congruence.

- Time O(n).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Sherlock and The Beast](https://www.hackerrank.com/challenges/sherlock-and-the-beast/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumeration of every divisible count of fives.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
