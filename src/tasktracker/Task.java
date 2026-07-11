package tasktracker;

import java.time.LocalDateTime;

/**
 * A single task. Immutable: "changing" a task produces a new instance via the with* methods.
 */
record Task(int id,
        String description,
        TaskStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {


    public Task(int id, String description, TaskStatus status,
                LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }


    public Task withDescription(String description) {
        return new Task(id(), description, status(), createdAt(), updatedAt());
    }

    public Task withStatus(TaskStatus status) {
        return new Task(id(), description(), status, createdAt(), updatedAt());
    }

    public Task withUpdatedAt(LocalDateTime now) {
        return new Task(id(), description(), status(), createdAt(), now);
    }


    @Override
    public String toString() {
        return String.format("#%d [%s] %s", id, status.label(), description);
    }
}
