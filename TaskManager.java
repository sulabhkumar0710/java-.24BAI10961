package src;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages all tasks: add, view, complete, filter, sort, search.
 * Acts as the central service layer of the application.
 */
public class TaskManager {

    private List<Task> tasks;

    public TaskManager() {
        this.tasks = new ArrayList<>();
    }

    // -------------------------------------------------------------------------
    // CRUD Operations
    // -------------------------------------------------------------------------

    public void addTask(Task task) {
        if (task == null) throw new IllegalArgumentException("Task cannot be null.");
        tasks.add(task);
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = new ArrayList<>(tasks);
    }

    public List<Task> getAllTasks() {
        return Collections.unmodifiableList(tasks);
    }

    /**
     * Marks a task as COMPLETED by its ID.
     * @return true if found and updated, false otherwise.
     */
    public boolean completeTask(int id) {
        Task task = findById(id);
        if (task == null) return false;
        if (task.getStatus() == Task.Status.COMPLETED) return false;
        task.setStatus(Task.Status.COMPLETED);
        return true;
    }

    /**
     * Deletes a task by ID.
     * @return true if removed, false if not found.
     */
    public boolean deleteTask(int id) {
        return tasks.removeIf(t -> t.getId() == id);
    }

    public Task findById(int id) {
        return tasks.stream().filter(t -> t.getId() == id).findFirst().orElse(null);
    }

    // -------------------------------------------------------------------------
    // Filters & Views
    // -------------------------------------------------------------------------

    /** All pending tasks sorted by due date */
    public List<Task> getPendingTasks() {
        return tasks.stream()
                .filter(t -> t.getStatus() == Task.Status.PENDING)
                .sorted()
                .collect(Collectors.toList());
    }

    /** All completed tasks */
    public List<Task> getCompletedTasks() {
        return tasks.stream()
                .filter(t -> t.getStatus() == Task.Status.COMPLETED)
                .sorted()
                .collect(Collectors.toList());
    }

    /** Tasks overdue (past due date, still pending) */
    public List<Task> getOverdueTasks() {
        return tasks.stream()
                .filter(Task::isOverdue)
                .sorted()
                .collect(Collectors.toList());
    }

    /** Tasks due within the next N days */
    public List<Task> getUpcomingTasks(int withinDays) {
        return tasks.stream()
                .filter(t -> t.isDueSoon(withinDays))
                .sorted()
                .collect(Collectors.toList());
    }

    /** Tasks filtered by subject name (case-insensitive) */
    public List<Task> getTasksBySubject(String subject) {
        return tasks.stream()
                .filter(t -> t.getSubject().equalsIgnoreCase(subject))
                .sorted()
                .collect(Collectors.toList());
    }

    /** Tasks filtered by priority */
    public List<Task> getTasksByPriority(Task.Priority priority) {
        return tasks.stream()
                .filter(t -> t.getPriority() == priority && t.getStatus() == Task.Status.PENDING)
                .sorted()
                .collect(Collectors.toList());
    }

    /** Search tasks by keyword in title or notes */
    public List<Task> searchTasks(String keyword) {
        String lower = keyword.toLowerCase();
        return tasks.stream()
                .filter(t -> t.getTitle().toLowerCase().contains(lower)
                          || t.getNotes().toLowerCase().contains(lower))
                .sorted()
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // Summary / Statistics
    // -------------------------------------------------------------------------

    public int totalTasks()     { return tasks.size(); }
    public int totalPending()   { return (int) tasks.stream().filter(t -> t.getStatus() == Task.Status.PENDING).count(); }
    public int totalCompleted() { return (int) tasks.stream().filter(t -> t.getStatus() == Task.Status.COMPLETED).count(); }
    public int totalOverdue()   { return (int) tasks.stream().filter(Task::isOverdue).count(); }

    /** Returns a sorted list of unique subject names */
    public List<String> getAllSubjects() {
        return tasks.stream()
                .map(Task::getSubject)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
}
