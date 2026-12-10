## Implement a bounded virtual-thread-per-task processing engine
 Problem statement
An enterprise Java service processes large batches of independent I/O-intensive operations, such as retrieving customer records, fetching documents or calling downstream APIs.

Using virtual threads improves the scalability of blocking I/O, but submitting millions of tasks simultaneously can still exhaust heap memory, database connections and downstream service capacity.

Implement a virtual-thread processing engine that bounds outstanding work and independently limits downstream concurrency.
Functional requirements
- Execute tasks using virtual threads.
- Maintain a configurable submission window.
- Limit concurrent downstream operations using a semaphore.
- Collect completed results without submission-order blocking.
- Preserve original input ordering in the final result.
- Enforce a global execution deadline.
- Cancel unfinished tasks after failure, interruption or timeout.
- Retain downstream permits until the actual operation exits.
- Support multiple independent batch invocations.
```mermaid
flowchart TD
    A[Input task collection] --> B[Batch coordinator]
    B --> C[Bounded submission window]

    C --> E[Virtual thread per task executor]

    E --> V1[Virtual thread 1]
    E --> V2[Virtual thread 2]
    E --> VN[Virtual thread N]

    V1 --> S[Shared semaphore]
    V2 --> S
    VN --> S

    S --> P{Resource permit available?}
    P -->|No| W[Interruptible permit wait]
    P -->|Yes| D[Execute downstream operation]

    D --> R[Release permit]
    R --> Q[Completion queue]

    Q --> B
    B --> O[Ordered result aggregation]

    T[Global deadline] --> B
    B --> X[Cancel unfinished tasks]
```