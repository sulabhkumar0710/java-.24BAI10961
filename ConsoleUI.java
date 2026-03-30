package src;

import java.util.List;

/**
 * Handles all console output formatting.
 * Keeps display logic separated from business logic.
 */
public class ConsoleUI {

    private static final String LINE  = "─".repeat(90);
    private static final String DLINE = "═".repeat(90);

    // ANSI color codes (gracefully ignored on terminals that don't support them)
    public static final String RESET  = "\u001B[0m";
    public static final String BOLD   = "\u001B[1m";
    public static final String RED    = "\u001B[31m";
    public static final String GREEN  = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String CYAN   = "\u001B[36m";
    public static final String WHITE  = "\u001B[37m";

    public static void printBanner() {
        System.out.println(CYAN + DLINE);
        System.out.println("  📚  STUDENT TASK & DEADLINE TRACKER");
        System.out.println("       Stay organized. Never miss a deadline.");
        System.out.println(DLINE + RESET);
    }

    public static void printMainMenu() {
        System.out.println("\n" + BOLD + "  MAIN MENU" + RESET);
        System.out.println(LINE);
        System.out.println("  1. ➕  Add New Task");
        System.out.println("  2. 📋  View All Tasks");
        System.out.println("  3. ✅  Mark Task as Completed");
        System.out.println("  4. 🔍  Search Tasks");
        System.out.println("  5. 📂  Filter Tasks");
        System.out.println("  6. 📊  Dashboard / Summary");
        System.out.println("  7. 🗑️   Delete a Task");
        System.out.println("  0. 🚪  Exit");
        System.out.println(LINE);
        System.out.print("  Enter choice: ");
    }

    public static void printFilterMenu() {
        System.out.println("\n" + BOLD + "  FILTER BY" + RESET);
        System.out.println(LINE);
        System.out.println("  1. Pending tasks only");
        System.out.println("  2. Completed tasks only");
        System.out.println("  3. Overdue tasks");
        System.out.println("  4. Due in next 3 days");
        System.out.println("  5. Due in next 7 days");
        System.out.println("  6. By subject");
        System.out.println("  7. By priority (HIGH)");
        System.out.println(LINE);
        System.out.print("  Enter choice: ");
    }

    public static void printTaskList(List<Task> tasks, String header) {
        System.out.println("\n" + BOLD + "  " + header + RESET);
        System.out.println(LINE);
        if (tasks.isEmpty()) {
            System.out.println("  " + YELLOW + "(No tasks found)" + RESET);
        } else {
            System.out.printf("  %-4s %-30s %-15s %-6s %-9s %s%n",
                    "ID", "Title", "Subject", "Prio", "Status", "Deadline");
            System.out.println("  " + "·".repeat(86));
            for (Task t : tasks) {
                String color = t.isOverdue() ? RED :
                               t.isDueSoon(3) ? YELLOW :
                               t.getStatus() == Task.Status.COMPLETED ? GREEN : RESET;
                System.out.println("  " + color + t + RESET);
            }
        }
        System.out.println(LINE);
    }

    public static void printDashboard(TaskManager tm) {
        System.out.println("\n" + BOLD + CYAN + "  📊  DASHBOARD" + RESET);
        System.out.println(DLINE);
        System.out.printf("  %-25s %d%n", "Total Tasks:",     tm.totalTasks());
        System.out.printf("  %-25s " + YELLOW + "%d" + RESET + "%n", "Pending:",    tm.totalPending());
        System.out.printf("  %-25s " + GREEN  + "%d" + RESET + "%n", "Completed:",  tm.totalCompleted());
        System.out.printf("  %-25s " + RED    + "%d" + RESET + "%n", "Overdue:",    tm.totalOverdue());

        List<String> subjects = tm.getAllSubjects();
        if (!subjects.isEmpty()) {
            System.out.println();
            System.out.println("  Subjects tracked: " + String.join(", ", subjects));
        }

        List<Task> urgent = tm.getUpcomingTasks(3);
        if (!urgent.isEmpty()) {
            System.out.println();
            System.out.println("  " + RED + BOLD + "⚠  URGENT — Due within 3 days:" + RESET);
            for (Task t : urgent) {
                System.out.println("    → " + YELLOW + t.getTitle() + RESET +
                        " (" + t.getSubject() + ") — " + t.daysRemaining() + " day(s) left");
            }
        }
        System.out.println(DLINE);
    }

    public static void printSuccess(String msg) {
        System.out.println("\n  " + GREEN + "✔  " + msg + RESET);
    }

    public static void printError(String msg) {
        System.out.println("\n  " + RED + "✖  " + msg + RESET);
    }

    public static void printInfo(String msg) {
        System.out.println("\n  " + CYAN + "ℹ  " + msg + RESET);
    }
}
