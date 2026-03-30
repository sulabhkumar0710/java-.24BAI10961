package src;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles saving and loading tasks to/from a plain text file.
 * Each line in the file represents one serialized Task.
 */
public class FileHandler {

    private final String filePath;

    public FileHandler(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Saves all tasks to the file, overwriting any previous content.
     * @throws IOException if the file cannot be written.
     */
    public void saveTasks(List<Task> tasks) throws IOException {
        File file = new File(filePath);
        // Create parent directories if they don't exist
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (Task task : tasks) {
                writer.write(task.toFileString());
                writer.newLine();
            }
        }
    }

    /**
     * Loads all tasks from the file.
     * @return list of loaded tasks (empty list if file doesn't exist).
     * @throws IOException if the file exists but cannot be read.
     */
    public List<Task> loadTasks() throws IOException {
        List<Task> tasks = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            return tasks; // No file yet — first run
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty()) continue;
                try {
                    tasks.add(Task.fromFileString(line));
                } catch (Exception e) {
                    System.err.println("[WARNING] Skipping corrupt record at line " + lineNumber + ": " + e.getMessage());
                }
            }
        }
        return tasks;
    }

    public String getFilePath() {
        return filePath;
    }
}
