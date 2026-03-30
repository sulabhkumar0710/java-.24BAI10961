package src;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Entry point for the Student Task & Deadline Tracker.
 * Manages the CLI loop, user input, and ties all components together.
 */
public class Main {

    private static final String DATA_FILE = "data/tasks.txt";

    private static TaskManager taskManager = new TaskManager();
    private static FileHandler fileHandler = new FileHandler(DATA_FILE);
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        ConsoleUI.printBanner();
        loadData();

        // Show dashboard on startup if tasks exist
        if (taskManager.totalTasks() > 0) {
            ConsoleUI.printDashboard(taskManager);
        }

        boolean running = true;
        while (running) {
            ConsoleUI.printMainMenu();
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1": addTask();         break;
                case "2": viewAllTasks();    break;
                case "3": completeTask();    break;
                case "4": searchTasks();     break;
                case "5": filterTasks();     break;
                case "6": ConsoleUI.printDashboard(taskManager); break;
                case "7": deleteTask();      break;
                case "0": running = false;   break;
                default:  ConsoleUI.printError("Invalid option. Please enter a number from the menu.");
            }

            if (running) saveData();
        }

        saveData();
        ConsoleUI.printInfo("Data saved. Goodbye! Keep up with your studies! 📖");
        scanner.close();
    }

    // -------------------------------------------------------------------------
    // Feature: Add Task
    // -------------------------------------------------------------------------
    private static void addTask() {
        System.out.println("\n  ─── Add New Task ───");

        String title = promptNonEmpty("  Task title: ");
        String subject = promptNonEmpty("  Subject/Course: ");
        LocalDate dueDate = promptDate("  Due date (dd-MM-yyyy): ");
        Task.Priority priority = promptPriority();
        System.out.print("  Notes (optional, press Enter to skip): ");
        String notes = scanner.nextLine().trim();
        if (notes.isEmpty()) notes = "-";

        Task task = new Task(title, subject, dueDate, priority, notes);
        taskManager.addTask(task);
        ConsoleUI.printSuccess("Task added successfully! (ID: " + task.getId() + ")");
    }

    // -------------------------------------------------------------------------
    // Feature: View All Tasks
    // -------------------------------------------------------------------------
    private static void viewAllTasks() {
        List<Task> all = taskManager.getPendingTasks();
        ConsoleUI.printTaskList(all, "ALL PENDING TASKS (sorted by due date)");

        List<Task> completed = taskManager.getCompletedTasks();
        if (!completed.isEmpty()) {
            ConsoleUI.printTaskList(completed, "COMPLETED TASKS");
        }
    }

    // -------------------------------------------------------------------------
    // Feature: Mark Complete
    // -------------------------------------------------------------------------
    private static void completeTask() {
        List<Task> pending = taskManager.getPendingTasks();
        if (pending.isEmpty()) {
            ConsoleUI.printInfo("No pending tasks to complete.");
            return;
        }
        ConsoleUI.printTaskList(pending, "PENDING TASKS");

        System.out.print("  Enter Task ID to mark as completed: ");
        int id = promptInt();
        if (id == -1) { ConsoleUI.printError("Invalid ID."); return; }

        boolean success = taskManager.completeTask(id);
        if (success) {
            ConsoleUI.printSuccess("Task #" + id + " marked as completed! Great work! 🎉");
        } else {
            ConsoleUI.printError("Task #" + id + " not found or already completed.");
        }
    }

    // -------------------------------------------------------------------------
    // Feature: Search
    // -------------------------------------------------------------------------
    private static void searchTasks() {
        System.out.print("  Enter keyword to search (title or notes): ");
        String keyword = scanner.nextLine().trim();
        if (keyword.isEmpty()) { ConsoleUI.printError("Please enter a keyword."); return; }

        List<Task> results = taskManager.searchTasks(keyword);
        ConsoleUI.printTaskList(results, "SEARCH RESULTS for \"" + keyword + "\"");
    }

    // -------------------------------------------------------------------------
    // Feature: Filter
    // -------------------------------------------------------------------------
    private static void filterTasks() {
        ConsoleUI.printFilterMenu();
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                ConsoleUI.printTaskList(taskManager.getPendingTasks(), "PENDING TASKS");
                break;
            case "2":
                ConsoleUI.printTaskList(taskManager.getCompletedTasks(), "COMPLETED TASKS");
                break;
            case "3":
                ConsoleUI.printTaskList(taskManager.getOverdueTasks(), "OVERDUE TASKS");
                break;
            case "4":
                ConsoleUI.printTaskList(taskManager.getUpcomingTasks(3), "DUE IN NEXT 3 DAYS");
                break;
            case "5":
                ConsoleUI.printTaskList(taskManager.getUpcomingTasks(7), "DUE IN NEXT 7 DAYS");
                break;
            case "6":
                List<String> subjects = taskManager.getAllSubjects();
                if (subjects.isEmpty()) { ConsoleUI.printInfo("No subjects found."); return; }
                System.out.println("  Available subjects: " + String.join(", ", subjects));
                System.out.print("  Enter subject name: ");
                String subj = scanner.nextLine().trim();
                ConsoleUI.printTaskList(taskManager.getTasksBySubject(subj), "TASKS FOR: " + subj.toUpperCase());
                break;
            case "7":
                ConsoleUI.printTaskList(taskManager.getTasksByPriority(Task.Priority.HIGH), "HIGH PRIORITY TASKS");
                break;
            default:
                ConsoleUI.printError("Invalid filter option.");
        }
    }

    // -------------------------------------------------------------------------
    // Feature: Delete Task
    // -------------------------------------------------------------------------
    private static void deleteTask() {
        ConsoleUI.printTaskList(taskManager.getAllTasks(), "ALL TASKS");
        System.out.print("  Enter Task ID to delete: ");
        int id = promptInt();
        if (id == -1) { ConsoleUI.printError("Invalid ID."); return; }

        System.out.print("  Are you sure you want to delete task #" + id + "? (yes/no): ");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("yes")) {
            ConsoleUI.printInfo("Delete cancelled.");
            return;
        }

        boolean success = taskManager.deleteTask(id);
        if (success) {
            ConsoleUI.printSuccess("Task #" + id + " deleted.");
        } else {
            ConsoleUI.printError("Task #" + id + " not found.");
        }
    }

    // -------------------------------------------------------------------------
    // Persistence
    // -------------------------------------------------------------------------
    private static void loadData() {
        try {
            List<Task> loaded = fileHandler.loadTasks();
            taskManager.setTasks(loaded);
            if (!loaded.isEmpty()) {
                ConsoleUI.printInfo("Loaded " + loaded.size() + " task(s) from " + DATA_FILE);
            }
        } catch (IOException e) {
            ConsoleUI.printError("Could not load saved tasks: " + e.getMessage());
        }
    }

    private static void saveData() {
        try {
            fileHandler.saveTasks(taskManager.getAllTasks());
        } catch (IOException e) {
            ConsoleUI.printError("Could not save tasks: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Input Helpers
    // -------------------------------------------------------------------------
    private static String promptNonEmpty(String prompt) {
        String value;
        do {
            System.out.print(prompt);
            value = scanner.nextLine().trim();
            if (value.isEmpty()) ConsoleUI.printError("This field cannot be empty.");
        } while (value.isEmpty());
        return value;
    }

    private static LocalDate promptDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return LocalDate.parse(input, Task.DATE_FORMAT);
            } catch (DateTimeParseException e) {
                ConsoleUI.printError("Invalid date format. Use dd-MM-yyyy (e.g., 25-06-2025).");
            }
        }
    }

    private static Task.Priority promptPriority() {
        while (true) {
            System.out.print("  Priority (HIGH / MEDIUM / LOW): ");
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                return Task.Priority.valueOf(input);
            } catch (IllegalArgumentException e) {
                ConsoleUI.printError("Invalid priority. Enter HIGH, MEDIUM, or LOW.");
            }
        }
    }

    private static int promptInt() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
