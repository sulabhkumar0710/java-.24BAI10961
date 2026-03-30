package src;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Represents a single academic task or assignment.
 */
public class Task implements Comparable<Task> {

    public enum Priority { HIGH, MEDIUM, LOW }
    public enum Status { PENDING, COMPLETED }

    private static int idCounter = 1;

    private int id;
    private String title;
    private String subject;
    private LocalDate dueDate;
    private Priority priority;
    private Status status;
    private String notes;

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public Task(String title, String subject, LocalDate dueDate, Priority priority, String notes) {
        this.id = idCounter++;
        this.title = title;
        this.subject = subject;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = Status.PENDING;
        this.notes = notes;
    }

    // For loading from file (id already assigned)
    public Task(int id, String title, String subject, LocalDate dueDate,
                Priority priority, Status status, String notes) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = status;
        this.notes = notes;
        if (id >= idCounter) idCounter = id + 1;
    }

    // --- Getters ---
    public int getId()           { return id; }
    public String getTitle()     { return title; }
    public String getSubject()   { return subject; }
    public LocalDate getDueDate(){ return dueDate; }
    public Priority getPriority(){ return priority; }
    public Status getStatus()    { return status; }
    public String getNotes()     { return notes; }

    // --- Setters ---
    public void setStatus(Status status) { this.status = status; }
    public void setNotes(String notes)   { this.notes = notes; }

    /** Days remaining until due date (negative = overdue) */
    public long daysRemaining() {
        return ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
    }

    public boolean isOverdue() {
        return status == Status.PENDING && dueDate.isBefore(LocalDate.now());
    }

    public boolean isDueSoon(int withinDays) {
        long days = daysRemaining();
        return status == Status.PENDING && days >= 0 && days <= withinDays;
    }

    /** Sort by due date ascending, then by priority */
    @Override
    public int compareTo(Task other) {
        int dateComp = this.dueDate.compareTo(other.dueDate);
        if (dateComp != 0) return dateComp;
        return this.priority.compareTo(other.priority);
    }

    /** Serialize to a pipe-delimited string for file storage */
    public String toFileString() {
        return id + "|" + title + "|" + subject + "|" +
               dueDate.format(DATE_FORMAT) + "|" + priority + "|" + status + "|" + notes;
    }

    /** Deserialize from a pipe-delimited string */
    public static Task fromFileString(String line) {
        String[] parts = line.split("\\|", 7);
        if (parts.length < 7) throw new IllegalArgumentException("Corrupt task record: " + line);
        int id = Integer.parseInt(parts[0]);
        String title = parts[1];
        String subject = parts[2];
        LocalDate dueDate = LocalDate.parse(parts[3], DATE_FORMAT);
        Priority priority = Priority.valueOf(parts[4]);
        Status status = Status.valueOf(parts[5]);
        String notes = parts[6];
        return new Task(id, title, subject, dueDate, priority, status, notes);
    }

    @Override
    public String toString() {
        String dueLine;
        long days = daysRemaining();
        if (status == Status.COMPLETED) {
            dueLine = "Done";
        } else if (isOverdue()) {
            dueLine = "OVERDUE by " + Math.abs(days) + " day(s)";
        } else if (days == 0) {
            dueLine = "Due TODAY";
        } else {
            dueLine = "Due in " + days + " day(s) (" + dueDate.format(DATE_FORMAT) + ")";
        }

        return String.format("[%d] %-30s | %-15s | %-6s | %-8s | %s",
                id, title, subject, priority, status, dueLine);
    }
}
