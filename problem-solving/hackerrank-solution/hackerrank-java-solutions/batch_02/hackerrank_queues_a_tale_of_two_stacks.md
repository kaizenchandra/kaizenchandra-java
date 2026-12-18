# Problem 33: Queues: A Tale of Two Stacks

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 33 |
| Platform | HackerRank |
| Problem title | Queues: A Tale of Two Stacks |
| Difficulty | Medium |
| Category | Stacks |
| Primary pattern | Queue via two stacks |
| Secondary patterns | Amortized analysis |
| Data structures | Two ArrayDeque stacks |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(q) amortized total |
| Auxiliary space complexity | O(q) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-queue-using-two-stacks/problem) |
| Verification status | Verified |

## 2. Problem statement

Implement FIFO queue operations using two stacks. Type 1 pushes a value to the back, type 2 removes the front, and type 3 prints the front without removing it.

## 3. Constraints

- 1 ≤ q ≤ 100,000.
- Operation types are 1, 2, or 3. Enqueued x satisfies 1 ≤ abs(x) ≤ 1,000,000,000.
- Type 2 and 3 always have a front element.

Moving all queue elements after every operation can take quadratic time. Lazy transfer makes each value cross between stacks only once.

## 4. Input and output format

### Input format

Read q, then one operation per line. Only type 1 includes a second integer x.

### Output format

Print one line for each type-3 operation.

### Function signature


```java
public static void main(String[] args)
```

The first official example is shown below.

### Sample input


```text
10
1 42
2
1 14
3
1 28
3
1 60
1 78
2
2
```

### Sample output


```text
14
14
```

### Sample explanation

Both peeks return 14. Removing 42 leaves 14 at the front, and later enqueues do not displace it.

## 5. Interview explanation

I use one stack for incoming values and another for outgoing values. An enqueue pushes onto the incoming stack. On a peek or dequeue, I use the outgoing stack if it has any elements. If it is empty, I move all incoming elements to it. That reverses their order and exposes the oldest value on top. The key is that I wait until outgoing is empty, since transferring sooner could put newer items ahead of older ones. An operation may transfer many elements, but each enqueued element moves at most once before being removed. Therefore the whole input takes O(q) time with O(q) worst-case live storage. For example, a new arrival can sit in incoming while repeated peeks continue to see the same old front from outgoing.

## 6. Algorithmic intuition and pattern recognition

A reversal converts LIFO ordering into FIFO ordering. Lazy transfer bounds the number of times each value is moved.

## 7. Approach 1 — Brute-force solution

### Intuition

Maintain one stack in queue order by using a second stack for every enqueue.

### Algorithm

1. Move all existing values to the helper stack.
2. Push the new value, then move the old ones back.
3. Serve the front from the top.

### Pseudocode


```text
enqueue(x):
    move all primary entries to helper
    push x on primary
    move helper back to primary
```

### Complexity

- Time O(q²).
- Auxiliary space O(q).

### Limitations

Many enqueues can repeatedly move every stored value.

## 8. Approach 2 — Improved solution

Keeping recent arrivals on a separate stack and transferring only when the front stack is exhausted supplies the amortized improvement.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The outgoing stack contains the oldest batch in FIFO order from top to bottom. The incoming stack contains newer values.

### 9.2 Algorithm

1. Push enqueued values onto incoming.
2. Before a peek or dequeue, transfer incoming to outgoing when outgoing is empty.
3. For a dequeue pop outgoing. For a peek print its top.

### 9.3 Data structure selection

Use ArrayDeque through push, pop and peek stack operations. Buffered input and output avoid repeated console flushes.

### 9.4 Pseudocode


```text
enqueue: incoming.push(value)
front operation:
    if outgoing empty: while incoming nonempty: outgoing.push(incoming.pop())
    remove or read outgoing top
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Use the complete program below as Solution.java. 


```java
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayDeque;
import java.util.StringTokenizer;

public class Solution {
    private static final class MyQueue<T> {
        private final ArrayDeque<T> incoming = new ArrayDeque<>();
        private final ArrayDeque<T> outgoing = new ArrayDeque<>();

        void enqueue(T value) {
            incoming.push(value);
        }

        T dequeue() {
            prepareFront();
            return outgoing.pop();
        }

        T peek() {
            prepareFront();
            return outgoing.peek();
        }

        private void prepareFront() {
            if (outgoing.isEmpty()) {
                while (!incoming.isEmpty()) {
                    outgoing.push(incoming.pop());
                }
            }
        }
    }

    public static void main(String[] args) {
        try {
            runQueries();
        } catch (IOException error) {
            throw new java.io.UncheckedIOException(error);
        }
    }

    private static void runQueries() throws IOException {
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter output = new BufferedWriter(new OutputStreamWriter(System.out));
        MyQueue<Integer> queue = new MyQueue<>();
        int queries = Integer.parseInt(input.readLine().trim());
        for (int i = 0; i < queries; i++) {
            StringTokenizer fields = new StringTokenizer(input.readLine());
            int type = Integer.parseInt(fields.nextToken());
            if (type == 1) {
                queue.enqueue(Integer.parseInt(fields.nextToken()));
            } else if (type == 2) {
                queue.dequeue();
            } else {
                output.write(Integer.toString(queue.peek()));
                output.newLine();
            }
        }
        output.flush();
    }
}
```

## 11. Code walkthrough

MyQueue encapsulates the transfer rule. The program reads the operation first and reads an operand only for enqueue. It writes answers as they arise through a buffer.

## 12. Detailed dry run

### Input


```text
9
1 3
1 7
3
1 9
2
3
2
3
2
```

### Initial state

Both stacks are empty. The first element in each bracketed list is on top.

### Step-by-step execution

| Operation | Incoming | Outgoing | Printed |
|---|---|---|---|
| 1 3 | [3] | [] | — |
| 1 7 | [7,3] | [] | — |
| 3 | [] | [3,7] | 3 |
| 1 9 | [9] | [3,7] | — |
| 2 | [9] | [7] | — |
| 3 | [9] | [7] | 7 |
| 2 | [9] | [] | — |
| 3 | [] | [9] | 9 |
| 2 | [] | [] | — |

### Final output


```text
3
7
9
```

## 13. Proof of correctness

The logical queue is outgoing read from top to bottom followed by incoming read from bottom to top. Enqueue appends to this logical order. When outgoing is empty, transferring incoming reverses its stack order into the same logical FIFO order. With outgoing nonempty, its top is exactly the front; peeking and popping have the required effects. Induction over the operations gives all printed values.

## 14. Time and space complexity analysis

Let q be the number of queries.

### Time complexity

Each element is pushed onto incoming once, moved once, and popped at most once. Total stack operations are O(q), even though one transfer may be linear in queue size.

### Space complexity

The stacks store O(q) values at peak. The I/O buffers are bounded, and output lines are emitted without collecting them all.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(q²) | O(q) | Cheap front access | Many enqueues can repeatedly move every stored value. |
| Recommended | O(q) amortized total | O(q) | Amortized constant queue operations | A single transfer can be linear |

## 15. Edge cases and boundary conditions

- Consecutive peeks leave the same value at the front.
- Enqueuing while outgoing is nonempty preserves older elements first.
- Valid input may have no output-producing query.
- Negative values are stored normally.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the complete Java submission program. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `10 / 1 42 / 2 / 1 14 / 3 / 1 28 / 3 / 1 60 / 1 78 / 2 / 2` | `14 / 14` | Official sample 1 | TESTED |
| TC02 | `1 / 1 5` | No output | Single enqueue, no output | TESTED |
| TC03 | `3 / 1 -7 / 3 / 3` | `-7 / -7` | Repeat peek | TESTED |
| TC04 | `6 / 1 3 / 2 / 1 5 / 3 / 2 / 1 6` | `5` | Reuse after draining | TESTED |
| TC05 | `6 / 1 1 / 3 / 1 2 / 3 / 2 / 3` | `1 / 1 / 2` | Old batch before new batch | TESTED |

## 17. Common mistakes and interview pitfalls

- Transferring while outgoing still contains values breaks FIFO order.
- A peek must not pop any element.
- Only enqueue lines carry a second token.

## 18. Interview follow-up questions and answers

- Why not use a deque directly? A deque is natural in production, while this challenge requires implementing queue behavior from two stack interfaces.
- Is each dequeue worst-case O(1)? It can trigger a full transfer; the O(1) bound is amortized.
- Can this support front and back peeks? The back is the top of incoming when it is nonempty; otherwise track the bottom of outgoing separately.

## 19. Key takeaways and revision notes

One batch reversal exposes the oldest arrival first. Time O(q) amortized total, auxiliary space O(q).

## 20. References and validation status

- Specification **VERIFIED**. Java 8 exposes a full Solution driver using a generic MyQueue. The listed solution provides both classes and preserves the stdin/stdout entry point. [HackerRank challenge](https://www.hackerrank.com/challenges/ctci-queue-using-two-stacks/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Replay operations with a list using direct front removals.
- HackerRank submission **UNVERIFIED**. No submission was made.
