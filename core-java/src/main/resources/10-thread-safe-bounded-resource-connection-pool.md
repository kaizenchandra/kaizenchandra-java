## Implement a thread-safe bounded resource and connection pool
Problem statement
Implement a bounded pool of expensive reusable resources, such as database connections, HTTP sessions or computational workers.

Use Semaphore for admission control and ArrayBlockingQueue for storing available resource instances.
Functional requirements
- Maintain a fixed number of reusable resources.
- Prevent simultaneous borrowing of the same resource instance.
- Support blocking and timed resource acquisition.
- Support interruption while waiting.
- Return resources automatically through AutoCloseable.
- Prevent duplicate returns and permit over-release.
- Reject duplicate resource identities during initialization.
- Safely publish resource state to subsequent borrowers.