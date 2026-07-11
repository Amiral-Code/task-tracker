package tasktracker;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A tiny, purpose-built JSON reader/writer for a flat list of tasks.
 *
 * This is NOT a general JSON library: it only understands the exact shape this class
 * writes. That is deliberate. The roadmap.sh brief says "no external libraries", so the
 * persistence is hand-rolled to practice string handling and file I/O. In a real backend
 * you would use Jackson or Gson and never write this by hand.
 *
 * This file is part of the scaffold (plumbing). You do not need to change it to finish
 * the project, though reading it is worthwhile.
 */
public final class Json {

    private Json() {
    }

    // ---------- writing ----------

    public static String write(List<Task> tasks) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < tasks.size(); i++) {
            Task t = tasks.get(i);
            sb.append("  {")
              .append("\"id\":").append(t.getId()).append(",")
              .append("\"description\":").append(quote(t.getDescription())).append(",")
              .append("\"status\":").append(quote(t.getStatus().label())).append(",")
              .append("\"createdAt\":").append(quote(t.getCreatedAt().toString())).append(",")
              .append("\"updatedAt\":").append(quote(t.getUpdatedAt().toString()))
              .append("}");
            if (i < tasks.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        return sb.append("]\n").toString();
    }

    private static String quote(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"'  -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default   -> sb.append(c);
            }
        }
        return sb.append("\"").toString();
    }

    // ---------- reading ----------

    public static List<Task> read(String json) {
        List<Task> tasks = new ArrayList<>();
        for (String objectBody : splitTopLevelObjects(json)) {
            tasks.add(parseTask(objectBody));
        }
        return tasks;
    }

    /** Returns the raw text inside each top-level { ... }, respecting quotes and escapes. */
    private static List<String> splitTopLevelObjects(String json) {
        List<String> objects = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;

        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (inString) {
                current.append(c);
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }
            switch (c) {
                case '"' -> { inString = true; current.append(c); }
                case '{' -> { depth++; if (depth == 1) current.setLength(0); else current.append(c); }
                case '}' -> { depth--; if (depth == 0) objects.add(current.toString()); else current.append(c); }
                default  -> { if (depth >= 1) current.append(c); }
            }
        }
        return objects;
    }

    private static Task parseTask(String body) {
        int id = Integer.parseInt(numberField(body, "id"));
        String description = stringField(body, "description");
        TaskStatus status = TaskStatus.fromLabel(stringField(body, "status"));
        LocalDateTime createdAt = LocalDateTime.parse(stringField(body, "createdAt"));
        LocalDateTime updatedAt = LocalDateTime.parse(stringField(body, "updatedAt"));
        return new Task(id, description, status, createdAt, updatedAt);
    }

    private static int keyValueStart(String body, String key) {
        String marker = "\"" + key + "\":";
        int at = body.indexOf(marker);
        if (at < 0) {
            throw new IllegalStateException("Missing field \"" + key + "\" in: " + body);
        }
        return at + marker.length();
    }

    private static String numberField(String body, String key) {
        int i = keyValueStart(body, key);
        StringBuilder sb = new StringBuilder();
        while (i < body.length() && "-0123456789".indexOf(body.charAt(i)) >= 0) {
            sb.append(body.charAt(i++));
        }
        return sb.toString();
    }

    private static String stringField(String body, String key) {
        int i = keyValueStart(body, key);
        while (body.charAt(i) != '"') {
            i++; // skip whitespace to the opening quote
        }
        i++; // move past the opening quote
        StringBuilder sb = new StringBuilder();
        boolean escaped = false;
        while (i < body.length()) {
            char c = body.charAt(i++);
            if (escaped) {
                switch (c) {
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    default  -> sb.append(c);
                }
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                break;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
