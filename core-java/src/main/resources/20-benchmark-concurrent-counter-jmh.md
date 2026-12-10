## Implement and benchmark concurrent counter strategies using JMH
Problem statement
An enterprise platform maintains high-frequency operational counters for request throughput, completed jobs, failures and processed events.

A single shared atomic counter may become a scalability bottleneck under high contention. However, replacing it with a striped accumulator changes the consistency guarantees of concurrent reads.

Implement and compare four concurrent counter strategies:
Strategy	Synchronization mechanism
Synchronized counter	Intrinsic monitor
Lock-based counter	ReentrantLock
Atomic counter	AtomicLong
Striped counter	LongAdder

The objective is to determine which counter implementation satisfies the workload's correctness and performance requirements, rather than assuming one implementation is universally faster.
Functional requirements
- Provide a common counter abstraction.
- Guarantee no lost increments.
- Support concurrent updates.
- Support reading the current accumulated value.
- Validate final values after worker completion.
- Benchmark write-only and mixed read/write contention.
- Compare performance on Java 21 and Java 25.
- Measure throughput, sampled operation latency and allocation behavior.
- Diagnose runtime contention using JFR.