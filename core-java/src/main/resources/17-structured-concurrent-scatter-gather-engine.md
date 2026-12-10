## Implement a structured concurrent scatter-gather engine
Problem statement
An enterprise service must execute multiple independent downstream operations concurrently and aggregate their results.

Unlike unstructured asynchronous programming, the parent operation must explicitly own the lifetimes of all child tasks.

Implement a structured scatter-gather engine supporting two execution policies:
Policy	Behavior
All-success	Every subtask must succeed; failure cancels unfinished siblings
First-success	Return a successful subtask result and cancel unnecessary siblings

Functional requirements
- Execute subtasks concurrently using virtual threads.
- Enforce a configurable maximum fan-out.
- Preserve input ordering for all-success aggregation.
- Propagate child failures to the parent operation.
- Support operation deadlines.
- Cancel unnecessary sibling computations.
- Ensure child tasks do not outlive their structured scope.
- Provide separate Java 21 and Java 25 implementations.
- Expose a common public exception contract.

```mermaid
sequenceDiagram
    participant P as Parent operation
    participant S as StructuredTaskScope
    participant A as Subtask A
    participant B as Subtask B
    participant C as Subtask C

    P->>S: Open task scope

    par Fork children
        S->>A: Execute
    and
        S->>B: Execute
    and
        S->>C: Execute
    end

    P->>S: Join with deadline

    A-->>S: Success
    B-->>S: Failure

    S->>C: Request interruption
    S-->>P: Propagate failure

    P->>S: Close scope
    Note over P,S: Wait for child termination

    P->>P: Handle terminal outcome
```

```mermaid
sequenceDiagram
    participant P as Parent
    participant S as Task scope
    participant C as Unresponsive child

    P->>S: Join with deadline
    S->>C: Execute operation

    Note over P,C: Deadline expires

    S->>C: Request interruption
    S-->>P: Join reports timeout

    P->>S: Close scope

    Note over S,C: Child ignores interruption
    Note over P,S: Scope closure waits

    C-->>S: Eventually terminates
    S-->>P: Scope closed

    P->>P: Propagate timeout
```