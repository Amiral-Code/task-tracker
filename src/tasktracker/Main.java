package tasktracker;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Task Tracker CLI (roadmap.sh Java project).
 *
 * Usage:
 *   add "description"
 *   update <id> "new description"
 *   delete <id>
 *   mark-in-progress <id>
 *   mark-done <id>
 *   list
 *   list <todo|in-progress|done>
 */
public class Main {

    private static final TaskRepository repo = new TaskRepository(Path.of("tasks.json"));

    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }

        String command = args[0];
        try {
            switch (command) {
                case "add"              -> add(args);
                case "list"             -> list(args);
                case "update"           -> update(args);
                case "delete"           -> delete(args);
                case "mark-in-progress" -> mark(args, TaskStatus.IN_PROGRESS);
                case "mark-done"        -> mark(args, TaskStatus.DONE);
                default -> {
                    System.out.println("Unknown command: " + command);
                    printUsage();
                }
            }
        } catch (IllegalArgumentException e) {
            // Friendly message for bad input instead of a stack trace.
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ---------- add ----------

    private static void add(String[] args) {
        if (args.length < 2) {
            throw new IllegalArgumentException("usage: add \"description\"");
        }
        String description = args[1];

        List<Task> tasks = repo.load();
        int id = nextId(tasks);
        LocalDateTime now = LocalDateTime.now();
        tasks.add(new Task(id, description, TaskStatus.TODO, now, now));
        repo.save(tasks);

        System.out.println("Task added successfully (ID: " + id + ")");
    }

    // ---------- list ----------

    private static void list(String[] args) {
        List<Task> tasks = repo.load();

        // Optional status filter: `list done`, `list todo`, `list in-progress`.
        TaskStatus filter = (args.length >= 2) ? TaskStatus.fromLabel(args[1]) : null;

        boolean any = false;
        for (Task t : tasks) {
            if (filter == null || t.status() == filter) {
                System.out.println(t);
                any = true;
            }
        }
        if (!any) {
            System.out.println("No tasks found.");
        }
    }

    // ---------- update / delete / mark ----------

    private static void update(String[] args) {
        if (args.length < 3) {
            throw new IllegalArgumentException("usage: update <id> \"description\"");
        }
        int id = parseId(args);
        String description = args[2];

        List<Task> tasks = repo.load();

        Task task = findById(tasks, id);
        LocalDateTime now = LocalDateTime.now();

        int index = tasks.indexOf(task);
        Task updated = task.withDescription(description).withUpdatedAt(now);
        tasks.set(index, updated);
        repo.save(tasks);

        System.out.println("Task updated successfully (ID: " + id + ")");
    }

    private static void delete(String[] args) {
        if (args.length < 2) {
            throw new IllegalArgumentException("usage: delete <id> ");
        }
        int id = parseId(args);


        List<Task> tasks = repo.load();

        Task task = findById(tasks, id);
        tasks.remove(task);
        repo.save(tasks);

        System.out.println("Task deleted successfully (ID: " + id + ")");
    }

    private static void mark(String[] args, TaskStatus status) {
        if (args.length < 2) {
            throw new IllegalArgumentException("usage: mark-done <id> ");
        }
        int id = parseId(args);

        List<Task> tasks = repo.load();

        Task task = findById(tasks, id);
        LocalDateTime now = LocalDateTime.now();

        int index = tasks.indexOf(task);
        Task updated = task.withStatus(status).withUpdatedAt(now);
        tasks.set(index, updated);
        repo.save(tasks);

        System.out.println("Task marked "+ status.label() + " successfully (ID: " + id + ")");
    }

    // ---------- helpers ----------

    public static Task findById(List<Task> tasks, int id ) {
        return tasks.stream()
                .filter(t -> t.id() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No task found with id " + id)
                );

    }

    /** Next id is one more than the current maximum (1 when the list is empty). */
    private static int nextId(List<Task> tasks) {
        int max = 0;
        for (Task t : tasks) {
            max = Math.max(max, t.id());
        }
        return max + 1;
    }

    // Parse an id argument, with a friendly error if it is missing or not a number.
    private static int parseId(String[] args) {
        if (args.length < 2) {
            throw new IllegalArgumentException("this command needs an id, e.g. " + args[0] + " 1");
        }
        try {
            return Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("id must be a number, got: " + args[1]);
        }
    }

    private static void printUsage() {
        System.out.println("""
                Task Tracker CLI
                  add "description"
                  update <id> "new description"
                  delete <id>
                  mark-in-progress <id>
                  mark-done <id>
                  list
                  list <todo|in-progress|done>
                """);
    }
}
