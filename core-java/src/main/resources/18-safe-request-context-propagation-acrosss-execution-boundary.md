## Implement safe request-context propagation across execution boundaries
Problem statement
A multi-tenant enterprise application carries request-specific context containing correlation identifiers and tenant information.

Ordinary ThreadLocal state is not automatically transferred to existing executor workers. Improper cleanup can also leak one request's context into another.

Implement a context-propagation abstraction supporting synchronous execution, platform-thread executors, virtual-thread executors, nested operations and structured concurrency.
Functional requirements
- Represent request context using immutable values.
- Capture context at task submission.
- Install captured context during task execution.
- Restore the worker's previous context after completion.
- Preserve restoration when an exception occurs.
- Support nested contextual operations.
- Prevent stale context propagation when the submitting thread has no context.
- Provide a stable ThreadLocal implementation.
- Provide a ScopedValue implementation compatible with Java 21 preview and Java 25 final APIs.

```mermaid
sequenceDiagram
    participant R as Request thread
    participant D as Context decorator
    participant E as Executor
    participant W as Worker thread

    R->>R: Bind immutable request context
    R->>D: execute(task)
    D->>D: Capture current context
    D->>E: Submit decorated task

    E->>W: Execute decorated task
    W->>W: Preserve previous context
    W->>W: Install captured context
    W->>W: Execute application task

    alt Successful completion
        W->>W: Restore previous context
    else Exceptional completion
        W->>W: Restore previous context
    end

    W-->>E: Worker available for next task
```