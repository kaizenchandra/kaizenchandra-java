## Implement a thread-safe circuit breaker using CAS and immutable state
Problem statement
A Java service invokes an unreliable downstream dependency. Repeated failures consume threads, connections, memory and request deadlines.

Implement a thread-safe circuit breaker that detects consecutive failures, temporarily rejects requests and allows a controlled recovery probe.
Functional requirements
- Support CLOSED, OPEN and HALF_OPEN states.
- Open after a configurable number of consecutive failures.
- Reject requests immediately while open.
- Support a configurable open-state cooldown.
- Allow exactly one recovery probe in the half-open state.
- Close after a successful recovery probe.
- Reopen after a failed recovery probe.
- Prevent stale results from earlier circuit generations from modifying newer states.
- Use atomic state transitions rather than explicit locks.
- Support deterministic clock-based testing.
```mermaid
stateDiagram-v2
    [*] --> CLOSED

    CLOSED --> CLOSED: Success resets failure counter
    CLOSED --> CLOSED: Failure below threshold
    CLOSED --> OPEN: Failure threshold reached

    OPEN --> OPEN: Reject during cooldown
    OPEN --> HALF_OPEN: Cooldown elapsed and CAS succeeds

    HALF_OPEN --> HALF_OPEN: Reject additional requests
    HALF_OPEN --> CLOSED: Recovery probe succeeds
    HALF_OPEN --> OPEN: Recovery probe fails
```

```mermaid
sequenceDiagram
    participant A as Slow request A
    participant B as Concurrent requests
    participant C as Circuit breaker
    participant P as Recovery probe

    A->>C: Acquire generation 1
    C-->>A: Accepted

    B->>C: Report threshold failures
    C->>C: OPEN generation 2

    Note over C: Cooldown elapses

    P->>C: Request admission
    C->>C: HALF_OPEN generation 3
    P-->>C: Success
    C->>C: CLOSED generation 4

    A-->>C: Late failure from generation 1
    C->>C: Ignore stale outcome
```