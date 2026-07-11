package tasktracker;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads and saves the task list to a JSON file in the current directory.
 *
 * Persistence is done for you. The command logic in Main is yours to implement:
 * each command loads the list, changes it, then saves it.
 */
public class TaskRepository {

    private final Path file;

    public TaskRepository(Path file) {
        this.file = file;
    }

    /** Reads all tasks. Returns an empty, mutable list if the file does not exist yet. */
    public List<Task> load() {
        try {
            if (Files.notExists(file)) {
                return new ArrayList<>();
            }
            String json = Files.readString(file);
            if (json.isBlank()) {
                return new ArrayList<>();
            }
            return Json.read(json);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file, e);
        }
    }

    /** Writes the whole task list back to the file. */
    public void save(List<Task> tasks) {
        try {
            Files.writeString(file, Json.write(tasks));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        }
    }
}
