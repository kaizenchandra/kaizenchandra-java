## Implement a dependency-aware DAG task execution engine
 Problem statement
Implement an asynchronous workflow engine that executes tasks represented as a Directed Acyclic Graph (DAG).

Each task may depend on the successful completion of multiple predecessor tasks. Independent tasks should execute concurrently.
Functional requirements
- Accept a collection of uniquely identified tasks.
- Support arbitrary directed dependencies.
- Reject duplicate identifiers and missing dependencies.
- Detect cycles before executing any task.
- Execute each task at most once per workflow invocation.
- Execute independent branches concurrently.
- Supply predecessor results to dependent tasks.
- Prevent dependent tasks from executing after prerequisite failure.
- Support workflow-level cancellation.
- Avoid blocking executor workers while waiting for dependencies.