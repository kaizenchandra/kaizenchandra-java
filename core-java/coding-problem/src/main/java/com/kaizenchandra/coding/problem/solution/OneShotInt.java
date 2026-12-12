package com.kaizenchandra.coding.problem.solution;


import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.OptionalInt;

/*
Problem statement
Implement a one-shot, concurrent message-publication primitive using VarHandle, then validate its memory-ordering behavior using JUnit 5 and JCStress.

This exercise addresses a fundamental limitation of ordinary unit tests: observing correct behavior in a particular execution does not establish correctness under every Java Memory Model-permitted execution.
Functional requirements
- Permit only one publisher to reserve and publish a value.
- Support concurrent readers.
- Prevent duplicate successful publication.
- Prevent readers from observing partially published payloads.
- Use acquire/release memory ordering rather than declaring every field volatile.
- Avoid explicit locks.
- Define acceptable and forbidden concurrent outcomes.
- Include an intentionally unsafe implementation as a JCStress negative control.
 */
public final class OneShotInt {

    private static final int EMPTY = 0;
    private static final int WRITING = 1;
    private static final int READY = 2;

    private static final VarHandle STATE;

    static {
        try {
            STATE = MethodHandles.lookup()
                    .findVarHandle(
                            OneShotInt.class,
                            "state",
                            int.class);

        } catch (ReflectiveOperationException ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    // Accessed through VarHandle.
    private int state;

    // Intentionally non-volatile.
    private int payload;

    public boolean tryPublish(int value) {

        if (!STATE.compareAndSet(
                this, EMPTY, WRITING)) {

            return false;
        }

        // Ordinary payload write.
        payload = value;

        // Publish preceding writes with release semantics.
        STATE.setRelease(this, READY);

        return true;
    }

    public OptionalInt read() {

        // Acquire observation of the publication marker.
        int observed = (int) STATE.getAcquire(this);

        if (observed != READY) {
            return OptionalInt.empty();
        }

        return OptionalInt.of(payload);
    }
}