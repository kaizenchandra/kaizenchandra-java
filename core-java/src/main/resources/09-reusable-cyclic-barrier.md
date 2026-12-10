## Implement a reusable generation-based cyclic barrier

Problem statement
Implement a reusable synchronization barrier that coordinates a fixed number of threads across multiple computation phases.

Do not use CyclicBarrier, CountDownLatch or Phaser internally.
Functional requirements
- Wait until all registered parties arrive.
- Release all participants when the last party arrives.
- Automatically reuse the barrier for subsequent generations.
- Support interruptible and timed waiting.
- Break the current generation when a waiting participant times out or is interrupted.
- Notify all remaining participants of barrier failure.
- Support explicit barrier reset.
- Prevent participants from different generations from being incorrectly mixed.

```mermaid
sequenceDiagram
    participant T1 as Thread 1
    participant T2 as Thread 2
    participant T3 as Thread 3
    participant B as Cyclic Barrier

    Note over T1,B: Generation 0

    T1->>B: await()
    Note over T1,B: Remaining parties = 2

    T2->>B: await()
    Note over T2,B: Remaining parties = 1

    T3->>B: await()
    Note over T3,B: Remaining parties = 0

    B->>B: Create generation 1

    B-->>T1: Released
    B-->>T2: Released
    B-->>T3: Released

    Note over T1,B: Generation 1 begins
```
```mermaid
sequenceDiagram
    participant T1 as Thread 1
    participant T2 as Thread 2
    participant T3 as Thread 3
    participant B as GenerationBarrier
    participant C as Condition

    T1->>B: await()
    Note over B: Remaining = 2
    B->>C: await and release lock

    T2->>B: await()
    Note over B: Remaining = 1
    B->>C: await and release lock

    T3->>B: await()
    Note over B: Remaining = 0

    B->>B: advanceGeneration()
    Note over B: Remaining = 3, New generation

    B->>C: signalAll()
    B-->>T3: Return 0

    C-->>T1: Wake and reacquire lock
    B-->>T1: Return 2

    C-->>T2: Wake and reacquire lock
    B-->>T2: Return 1
```

