## Implement a first-success parallel task executor with a global deadline
Problem statement
An enterprise service retrieves equivalent information from multiple backend providers. The service must return the first successful result without waiting for slower providers.

Implement a generic concurrent task orchestrator using ExecutorCompletionService.

Requirements:
- Submit multiple independent tasks concurrently.
- Process tasks in completion order rather than submission order.
- Return the first successful result.
- Continue processing when individual tasks fail.
- Enforce one global timeout budget.
- Cancel unfinished tasks after success, timeout or interruption.
- Preserve failure information when every task fails.
- Do not shut down the externally managed executor.

```mermaid
sequenceDiagram
    participant C as Caller
    participant O as Orchestrator
    participant E as ExecutorCompletionService
    participant A as Provider A
    participant B as Provider B
    participant D as Provider C

    C->>O: execute(tasks, deadline)
    O->>E: Submit tasks

    par Parallel execution
        E->>A: Execute task A
    and
        E->>B: Execute task B
    and
        E->>D: Execute task C
    end

    A-->>E: Failure
    E-->>O: Failed future
    O->>O: Record failure and continue

    B-->>E: Success
    E-->>O: Successful future

    O->>D: Request cancellation
    O-->>C: First successful result
```