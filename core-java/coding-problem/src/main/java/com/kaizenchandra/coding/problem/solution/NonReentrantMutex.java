package com.kaizenchandra.coding.problem.solution;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.AbstractQueuedSynchronizer;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

public class NonReentrantMutex implements Lock {

    private final Mutex mutex = new Mutex();

    @Override
    public void lock() {
        mutex.acquire(1);
    }

    @Override
    public void lockInterruptibly() throws InterruptedException {
        mutex.acquireInterruptibly(1);
    }

    @Override
    public boolean tryLock() {
        return mutex.tryAcquire(1);
    }

    @Override
    public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
        return mutex.tryAcquireNanos(1, unit.toNanos(time));
    }

    @Override
    public void unlock() {
        mutex.release(1);
    }

    @Override
    public Condition newCondition() {
        return mutex.newCondition();
    }

    public boolean isLocked() {
        return mutex.isLocked();
    }

    public boolean isHeldByCurrentThread() {
        return mutex.isHeldExclusively();
    }

    public int estimatedQueueLength() {
        return mutex.getQueueLength();
    }

    private final class Mutex extends AbstractQueuedSynchronizer {
        @Override
        protected boolean tryAcquire(int arg) {
            if (compareAndSetState(0, 1)) {
                setExclusiveOwnerThread(Thread.currentThread());
                return true;
            }
            return false;
        }

        @Override
        protected boolean tryRelease(int arg) {
            if (!isHeldExclusively()) {
                throw new IllegalMonitorStateException("Current thread does not own the mutex");
            }
            setExclusiveOwnerThread(null);
            setState(0);
            return true;
        }

        @Override
        protected boolean isHeldExclusively() {
            return getState() == 1 && getExclusiveOwnerThread() == Thread.currentThread();
        }

        Condition newCondition() {
            return new ConditionObject();
        }

        boolean isLocked() {
            return getState() == 1;
        }
    }
}
