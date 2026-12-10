## Implement an asynchronous retry executor with exponential backoff, jitter, deadlines and cancellation

Problem statement
Enterprise applications commonly encounter transient failures such as network timeouts, temporary downstream unavailability and service overload.

Implement an asynchronous retry mechanism that retries eligible failures without blocking worker threads during backoff intervals.
Functional requirements
- Execute an operation asynchronously.
- Configure the maximum number of attempts.
- Implement exponential backoff with a maximum delay.
- Support configurable jitter.
- Retry only explicitly eligible failures.
- Enforce an end-to-end timeout budget.
- Cancel pending retry timers and request interruption of active attempts.
- Prevent overlapping executions of the same logical operation.
- Propagate terminal failures.
- Handle executor and scheduler rejection.
- Do not use Thread.sleep() for backoff.