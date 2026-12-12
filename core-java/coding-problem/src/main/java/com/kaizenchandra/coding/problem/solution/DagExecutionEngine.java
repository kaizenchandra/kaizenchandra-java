package com.kaizenchandra.coding.problem.solution;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/*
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
 */

public final class DagExecutionEngine<T> {

    private final Executor executor;

    public DagExecutionEngine(Executor executor) {
        this.executor = Objects.requireNonNull(executor);
    }

    public Workflow<T> execute(
            Collection<Node<T>> definitions) {

        List<Node<T>> ordered =
                validateAndSort(definitions);

        var cancelled = new AtomicBoolean();

        Map<String, CompletableFuture<T>> futures =
                new LinkedHashMap<>();

        for (Node<T> node : ordered) {

            Map<String, CompletableFuture<T>> prerequisites =
                    new LinkedHashMap<>();

            for (String dependency : node.dependencies()) {

                prerequisites.put(
                        dependency,
                        futures.get(dependency));
            }

            CompletableFuture<Void> dependenciesReady =
                    CompletableFuture.allOf(
                            prerequisites.values().toArray(
                                    CompletableFuture<?>[]::new));

            CompletableFuture<T> future =
                    dependenciesReady.thenApplyAsync(
                            ignored -> executeNode(
                                    node,
                                    prerequisites,
                                    cancelled),
                            executor);

            futures.put(node.id(), future);
        }

        Map<String, CompletableFuture<T>> immutableFutures =
                Map.copyOf(futures);

        CompletableFuture<Map<String, T>> result =
                CompletableFuture.allOf(
                                immutableFutures.values().toArray(
                                        CompletableFuture<?>[]::new))
                        .thenApply(ignored -> {

                            Map<String, T> values =
                                    new LinkedHashMap<>();

                            immutableFutures.forEach(
                                    (id, future) ->
                                            values.put(id, future.join()));

                            return Map.copyOf(values);
                        });

        return new Workflow<>(
                cancelled,
                new ArrayList<>(futures.values()),
                result);
    }

    private T executeNode(
            Node<T> node,
            Map<String, CompletableFuture<T>> prerequisites,
            AtomicBoolean cancelled) {

        if (cancelled.get()) {
            throw new CancellationException(
                    "Workflow cancelled");
        }

        Map<String, T> inputs = new HashMap<>();

        prerequisites.forEach(
                (id, future) ->
                        inputs.put(id, future.join()));

        try {
            return Objects.requireNonNull(
                    node.action().execute(
                            Map.copyOf(inputs)),
                    "Task result must not be null");

        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();

            throw new CompletionException(failure);

        } catch (Exception failure) {
            throw new CompletionException(failure);
        }
    }

    private List<Node<T>> validateAndSort(
            Collection<Node<T>> definitions) {

        Objects.requireNonNull(definitions);

        List<Node<T>> nodes = List.copyOf(definitions);

        Map<String, Node<T>> byId =
                new LinkedHashMap<>();

        Map<String, Integer> inDegree =
                new HashMap<>();

        Map<String, List<String>> dependents =
                new HashMap<>();

        for (Node<T> node : nodes) {

            if (byId.putIfAbsent(
                    node.id(), node) != null) {

                throw new IllegalArgumentException(
                        "Duplicate task: " + node.id());
            }

            inDegree.put(
                    node.id(),
                    node.dependencies().size());

            dependents.put(
                    node.id(),
                    new ArrayList<>());
        }

        for (Node<T> node : nodes) {

            for (String dependency : node.dependencies()) {

                if (!byId.containsKey(dependency)) {
                    throw new IllegalArgumentException(
                            "Unknown dependency: "
                                    + dependency);
                }

                dependents.get(dependency)
                        .add(node.id());
            }
        }

        Deque<String> ready = new ArrayDeque<>();

        for (String id : byId.keySet()) {
            if (inDegree.get(id) == 0) {
                ready.addLast(id);
            }
        }

        List<Node<T>> ordered = new ArrayList<>();

        while (!ready.isEmpty()) {

            String id = ready.removeFirst();

            ordered.add(byId.get(id));

            for (String dependent : dependents.get(id)) {

                int remaining = inDegree.compute(
                        dependent,
                        (key, value) -> value - 1);

                if (remaining == 0) {
                    ready.addLast(dependent);
                }
            }
        }

        if (ordered.size() != nodes.size()) {
            throw new IllegalArgumentException(
                    "Dependency graph contains a cycle");
        }

        return List.copyOf(ordered);
    }

    @FunctionalInterface
    public interface TaskAction<T> {

        T execute(Map<String, T> dependencyResults)
                throws Exception;
    }

    public record Node<T>(
            String id,
            Set<String> dependencies,
            TaskAction<T> action) {

        public Node {
            Objects.requireNonNull(id);
            Objects.requireNonNull(dependencies);
            Objects.requireNonNull(action);

            if (id.isBlank()) {
                throw new IllegalArgumentException(
                        "Task identifier must not be blank");
            }

            dependencies = Set.copyOf(dependencies);
        }
    }

    public static final class Workflow<T> {

        private final AtomicBoolean cancelled;

        private final List<CompletableFuture<T>> tasks;

        private final CompletableFuture<Map<String, T>>
                result;

        private Workflow(
                AtomicBoolean cancelled,
                List<CompletableFuture<T>> tasks,
                CompletableFuture<Map<String, T>> result) {

            this.cancelled = cancelled;
            this.tasks = List.copyOf(tasks);
            this.result = result;
        }

        public CompletionStage<Map<String, T>> result() {
            return result.minimalCompletionStage();
        }

        public boolean cancel() {

            cancelled.set(true);

            if (!result.cancel(false)) {
                return false;
            }

            for (CompletableFuture<T> task : tasks) {
                task.cancel(false);
            }

            return true;
        }
    }
}