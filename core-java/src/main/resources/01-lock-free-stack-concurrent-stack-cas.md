## implement a lock-free concurrent stack using CAS
Problem statement
Implement a thread-safe LIFO stack without using synchronized, ReentrantLock or an existing concurrent collection.

Requirements:
- Support concurrent push, pop and peek operations.
- Use AtomicReference and Compare-And-Set.
- Preserve linearizable operation semantics.
- Prevent lost updates and duplicate removals.
- Avoid node reuse that could introduce the ABA problem.

```mermaid
sequenceDiagram
    participant T1 as Thread 1
    participant H as Atomic Head
    participant T2 as Thread 2

    T1->>H: Read head = A
    T2->>H: Read head = A

    T1->>H: CAS(A, B)
    H-->>T1: Success

    T2->>H: CAS(A, C)
    H-->>T2: Failure

    T2->>H: Read head = B
    T2->>T2: Rebuild candidate node
    T2->>H: CAS(B, C)
    H-->>T2: Success
```