## Implement a bounded asynchronous task executor with admission control and backpressure
Problem statement
A Java service asynchronously submits work to an executor. During traffic spikes, an unbounded number of submissions can exhaust memory, overload downstream dependencies and cause unacceptable queueing latency.

Implement an asynchronous execution component that bounds the total number of admitted tasks, including queued and executing tasks.
Functional requirements
- Configure worker count independently of maximum in-flight tasks.
- Use a semaphore for admission control.
- Support immediate rejection and timed admission.
- Return an asynchronous completion stage.
- Support explicit task cancellation.
- Release permits after actual execution finishes.
- Remove cancelled queued tasks and reclaim their permits.
- Prevent permit leaks on rejection, failure and shutdown.
- Prevent cancellation of a running task from prematurely releasing its capacity.

```mermaid
sequenceDiagram
    participant C as Caller
    participant F as FutureTask
    participant W as Worker
    participant S as Semaphore

    C->>F: cancel(true)
    F->>W: Request interruption
    F-->>C: Future cancelled

    Note over W,S: Computation may still be running
    Note over W,S: Permit remains reserved

    W->>W: Actual execution exits
    W->>S: Release permit exactly once
```