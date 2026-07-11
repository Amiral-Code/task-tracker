package tasktracker;

/** The three states a task can be in. Each has a lowercase label used in the CLI and JSON. */
public enum TaskStatus {
    TODO("todo"),
    IN_PROGRESS("in-progress"),
    DONE("done");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Turns a CLI/JSON label like "in-progress" back into a TaskStatus. */
    public static TaskStatus fromLabel(String label) {
        for (TaskStatus s : values()) {
            if (s.label.equals(label)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown status: " + label
                + " (use one of: todo, in-progress, done)");
    }
}
