# Problem 67: Tree: Huffman Decoding

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 67 |
| Platform | HackerRank |
| Problem title | Tree: Huffman Decoding |
| Difficulty | Medium |
| Category | Trees |
| Primary pattern | Prefix-free tree traversal |
| Secondary patterns | Bitwise path decoding |
| Data structures | Current node and output buffer |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(B + M) |
| Auxiliary space complexity | O(M) for buffered output |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/tree-huffman-decoding/problem) |
| Verification status | Verified |

## 2. Problem statement

Given an encoded bit string and the root of its Huffman code tree, decode the characters. A 0 follows the left edge and a 1 follows the right edge. Emit a letter when a leaf is reached.

## 3. Constraints

- The published string length is 1 to 25.
- The tree has character data only at leaves.
- The starter reads a plain word and builds its matching tree and bit string.

A bit can be processed with one pointer movement. The starter’s one-symbol tree generates an empty code and carries the original count in root.frequency.

## 4. Input and output format

### Input format

The function receives bits and Node root. To exercise the official Java driver locally, supply the decoded plain word on one line.

### Output format

Print the decoded line. The supplied Java method is void despite prose calling the result a return value.

### Function signature

```java
void decode(String s, Node root)
```

### Sample input

The published sample shows encoded bits `1001011` and a tree. The stdin below is their plaintext reconstruction for the supplied Java driver.

```text
ABACA
```

### Sample output

```text
ABACA
```

### Sample explanation

The pictured codes decode 1,00,1,01,1 to ABACA. Feeding ABACA builds those codes in the verified starter.

## 5. Interview explanation

I use the tree directly as the decoding state. I start at its root, follow one edge for each input bit, and emit a character whenever I arrive at a leaf. Then I reset to the root for the next character. This works because Huffman codes are prefix-free: reaching a leaf tells me the codeword is complete. I do not need to extract a full code table or try substrings of the bit stream. The supplied Java driver has an edge case for a string with one unique character. Its one-leaf tree produces an empty bit string, so I recover the repetition count from that root’s frequency. A leaf reached after one bit can be followed by another codeword that is several bits long. Resetting to the root keeps those boundaries independent.

## 6. Algorithmic intuition and pattern recognition

The decoder is a deterministic walk with a reset at every accepting leaf. The tree already encodes the boundary information.

## 7. Approach 1 — Brute-force solution

### Intuition

Build codeword strings and match each pending prefix against them.

### Algorithm

1. Traverse leaves to collect their codes.
2. Grow a pending bit prefix.
3. Compare it to complete codewords until one matches.

### Pseudocode

```text
collect all leaf codewords
for bit: append to prefix and scan code list for equality
```

### Complexity

- Time O(KH + BKH) upper bound.
- Auxiliary space O(KH + M).

### Limitations

Reconstructs paths already represented by the tree.

## 8. Approach 2 — Improved solution

A hash map from complete code strings to characters speeds up codeword lookup but still allocates path keys and repeatedly hashes pending strings.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A leaf ends one complete codeword and its child links identify the leaf structurally.

### 9.2 Algorithm

1. For a one-leaf tree, output its character root.frequency times.
2. Otherwise start from root and consume one edge per bit.
3. At a leaf append the character and reset to root.
4. Print the decoded buffer.

### 9.3 Data structure selection

The supplied Node references represent tree states. A StringBuilder stores the characters to print.

### 9.4 Pseudocode

```text
if root is leaf: emit its repeated data
else:
    node = root
    for bit: follow edge; if leaf, emit and reset
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Paste the instance method into the supplied Decoding class. The driver supplies Node. 

```java
void decode(String s, Node root) {
    StringBuilder decoded = new StringBuilder();
    if (root.left == null && root.right == null) {
        for (int i = 0; i < root.frequency; i++) {
            decoded.append(root.data);
        }
    } else {
        Node current = root;
        for (int i = 0; i < s.length(); i++) {
            current = s.charAt(i) == '0' ? current.left : current.right;
            if (current.left == null && current.right == null) {
                decoded.append(current.data);
                current = root;
            }
        }
    }
    System.out.println(decoded);
}
```

## 11. Code walkthrough

The code checks child pointers rather than relying on a special data character at internal nodes. The one-leaf branch uses frequency because no bit boundaries exist.

## 12. Detailed dry run

### Input

```text
ABACA
```

### Initial state

At root, one edge right emits A. The left subtree branches to B or C.

### Step-by-step execution

| Bits consumed for token | Leaf | Output so far |
|---|---|---|
| 1 | A | A |
| 00 | B | AB |
| 1 | A | ABA |
| 01 | C | ABAC |
| 1 | A | ABACA |

### Final output

```text
ABACA
```

## 13. Proof of correctness

After a reset, the pointer represents the prefix of the next codeword seen since that reset. Appending one bit extends it along exactly the corresponding edge. A leaf has no continuation and identifies one decoded character. Prefix-freeness ensures no earlier internal prefix should have emitted a character. Induction over completed codewords proves the decoded line. For a single-symbol tree, the starter’s frequency is the original multiplicity and uniquely identifies the output despite the empty code.

## 14. Time and space complexity analysis

B is the number of input bits and M the output length. The baseline uses K leaves and maximum depth H.

### Time complexity

Each bit is inspected once. Building and printing the output costs O(M).

### Space complexity

The traversal holds one node pointer. The output buffer uses O(M), and the supplied tree is excluded.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(KH + BKH) upper bound | O(KH + M) | Direct correctness reference | Reconstructs paths already represented by the tree. |
| Map of stored codewords | O(KH + BH + M) expected | O(KH + M) | Direct symbolic lookup | Allocates path keys |
| Recommended | O(B + M) | O(M) for buffered output | A leaf ends one complete codeword and its child links identify the leaf structurally. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A single unique input letter may have an empty encoded form in the starter.
- Different letters can have different code lengths.
- Every emitted character resets the pointer.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `ABACA` | `ABACA` | Official sample 1 | TESTED |
| TC02 | `z` | `z` | One distinct character | TESTED |
| TC03 | `zzzz` | `zzzz` | Repeated singleton symbol | TESTED |
| TC04 | `ABBA` | `ABBA` | Two symbols | TESTED |
| TC05 | `ABRACADABRA` | `ABRACADABRA` | Unequal code lengths | TESTED |

## 17. Common mistakes and interview pitfalls

- Reset to the root after a leaf.
- Do not emit internal data.
- The local driver expects plaintext rather than the displayed bits.

## 18. Interview follow-up questions and answers

- How can malformed inputs be detected? Reject a missing child and a final non-root pointer.
- Can the decoder stream across chunks? Persist the current node.
- What additional data is required by a singleton empty code? A decoded length or frequency.

## 19. Key takeaways and revision notes

Walk bits to leaves and reset after every emitted character. Time O(B + M), extra space O(M) for buffered output.

## 20. References and validation status

- Specification **VERIFIED**. The published Java starter supplies void decode(String s, Node root) and rebuilds the tree from plaintext. It compiled and ran without replacing the Node type. [Official HackerRank challenge](https://www.hackerrank.com/challenges/tree-huffman-decoding/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample sets, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Round-trip the source word through the official Java encoder and decoder, including singleton alphabets.
- HackerRank submission **UNVERIFIED**. No submission was made.
