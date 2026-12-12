package com.kaizenchandra.coding.problem.solution;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.TimeoutException;

public final class ScatterGather {

    private final int maxFanOut;

    public ScatterGather(int maxFanOut) {
        if (maxFanOut <= 0) {
            throw new IllegalArgumentException(
                    "Fan-out must be positive");
        }

        this.maxFanOut = maxFanOut;
    }

    public <T> List<T> all(
            List<Callable<T>> tasks,
            Duration timeout)
            throws InterruptedException,
            ExecutionException,
            TimeoutException {

        List<Callable<T>> inputs =
                validate(tasks, timeout);

        try (var scope = StructuredTaskScope.open(
                Joiner.<T>allSuccessfulOrThrow(),
                config -> config.withTimeout(timeout))) {

            for (Callable<T> task : inputs) {
                scope.fork(task);
            }

            return scope.join()
                    .map(StructuredTaskScope.Subtask::get)
                    .toList();
        } catch (StructuredTaskScope.FailedException e) {
            throw new ExecutionException(e.getCause());
        } catch (StructuredTaskScope.TimeoutException e) {
            throw new TimeoutException("Scatter-gather operation timed out");
        }
    }

    public <T> T firstSuccess(
            List<Callable<T>> tasks,
            Duration timeout)
            throws InterruptedException,
            ExecutionException,
            TimeoutException {

        List<Callable<T>> inputs =
                validate(tasks, timeout);

        try (var scope = StructuredTaskScope.open(
                Joiner.<T>anySuccessfulResultOrThrow(),
                config -> config.withTimeout(timeout))) {

            for (Callable<T> task : inputs) {
                scope.fork(task);
            }

            return scope.join();
        } catch (StructuredTaskScope.FailedException e) {
            throw new ExecutionException(e.getCause());
        } catch (StructuredTaskScope.TimeoutException e) {
            throw new TimeoutException("Scatter-gather operation timed out");
        }
    }

    private <T> List<Callable<T>> validate(
            List<Callable<T>> tasks,
            Duration timeout) {

        Objects.requireNonNull(timeout);

        List<Callable<T>> inputs =
                List.copyOf(tasks);

        if (inputs.isEmpty()
                || inputs.size() > maxFanOut) {

            throw new IllegalArgumentException(
                    "Invalid fan-out size");
        }

        if (timeout.isNegative() || timeout.isZero()) {

            throw new IllegalArgumentException(
                    "Timeout must be positive");
        }

        return inputs;
    }
}
