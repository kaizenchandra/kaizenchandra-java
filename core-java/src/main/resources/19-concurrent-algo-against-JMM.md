# Implement and validate a concurrent algorithm against Java Memory Model guarantees
## Problem statement
Implement a one-shot, concurrent message-publication primitive using VarHandle, then validate its memory-ordering behavior using JUnit 5 and JCStress.

This exercise addresses a fundamental limitation of ordinary unit tests: observing correct behavior in a particular execution does not establish correctness under every Java Memory Model-permitted execution.
Functional requirements
- Permit only one publisher to reserve and publish a value.
- Support concurrent readers.
- Prevent duplicate successful publication.
- Prevent readers from observing partially published payloads.
- Use acquire/release memory ordering rather than declaring every field volatile.
- Avoid explicit locks.
- Define acceptable and forbidden concurrent outcomes.
- Include an intentionally unsafe implementation as a JCStress negative control.

```mermaid
sequenceDiagram
    participant P as Publisher thread
    participant M as Shared memory
    participant R as Reader thread

    P->>M: CAS EMPTY to WRITING
    P->>M: Plain write payload = 42
    P->>M: setRelease state = READY

    R->>M: getAcquire state
    M-->>R: READY

    Note over P,R: Matching release and acquire establish publication ordering

    R->>M: Plain read payload
    M-->>R: 42
```