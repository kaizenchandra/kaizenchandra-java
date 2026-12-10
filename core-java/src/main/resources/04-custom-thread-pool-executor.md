##  Implement a custom bounded thread pool executor
Problem statement
Implement a fixed-size thread pool from scratch without using ThreadPoolExecutor internally.

The executor must support concurrent task submission, bounded queueing, task cancellation, overload handling and graceful lifecycle management.
Functional requirements
- Maintain a fixed number of reusable worker threads.
- Use a bounded task queue.
- Return a Future<T> for each accepted task.
- Support abort and caller-runs rejection policies.
- Reject submissions after shutdown.
- Support graceful shutdown and forced shutdown.
- Cancel queued tasks during forced shutdown.
- Request interruption of active worker tasks.
- Support timed termination waiting.
- Prevent task exceptions from terminating worker threads.