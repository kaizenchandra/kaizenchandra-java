## implement single flight request coalescer
Problem statement
A high-throughput Java service receives thousands of concurrent requests for the same resource. Without coordination, every request triggers an expensive backend operation, creating a thundering herd.

Implement a generic single-flight mechanism that consolidates overlapping requests for the same key into one backend execution.

Requirements:
- Execute at most one active load per key within the process.
- Allow different keys to execute concurrently.
- Share successful results and failures among waiting callers.
- Prevent one caller's cancellation from cancelling other callers' results.
- Remove completed and failed operations.
- Handle executor rejection without leaking in-flight entries.
- Permit subsequent retries after failures.
- 
```mermaid
sequenceDiagram
    participant A as Caller A
    participant B as Caller B
    participant S as SingleFlight
    participant M as ConcurrentHashMap
    participant E as Executor
    participant L as Backend Loader

    A->>S: load(key)
    S->>M: putIfAbsent(key, future)
    M-->>S: No existing operation
    S->>E: Submit backend load
    S-->>A: Independent future

    E->>L: Load resource

    B->>S: load(key)
    S->>M: putIfAbsent(key, future)
    M-->>S: Existing future
    S-->>B: Independent future

    L-->>E: Result
    E->>M: Remove completed operation
    E->>E: Complete shared future

    E-->>A: Result
    E-->>B: Result
```
