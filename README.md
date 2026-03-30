# 📚 Student Task & Deadline Tracker

A command-line Java application that helps students manage their academic assignments, track deadlines, and never miss a submission again.

---

## 🧩 Problem Statement

Students juggle multiple subjects, assignments, and deadlines simultaneously. Forgetting a submission or realizing a deadline has passed is a common and stressful experience. This tool provides a simple, always-available CLI app to log tasks, monitor deadlines, and stay on top of academic work — no internet or login required.

---

## ✨ Features

- ➕ **Add tasks** with title, subject, due date, priority (HIGH/MEDIUM/LOW), and notes
- 📋 **View all tasks** sorted by due date
- ✅ **Mark tasks as completed**
- 🗑️ **Delete tasks**
- 🔍 **Search tasks** by keyword (title or notes)
- 📂 **Filter tasks** by:
  - Pending / Completed
  - Overdue
  - Due in next 3 or 7 days
  - Subject / Course
  - High priority
- 📊 **Dashboard** showing summary stats and urgent alerts
- 💾 **Persistent storage** — tasks saved to a local text file automatically

---

## 🛠️ Tech Stack

- **Language**: Java (JDK 8+)
- **Concepts used**: OOP, Collections (ArrayList, List), Enums, Exception Handling, File I/O, Comparable, Stream API, LocalDate

---

## 📁 Project Structure

```
StudentTaskTracker/
├── src/
│   ├── Main.java          # Entry point, CLI loop, user input handling
│   ├── Task.java          # Task model (title, subject, due date, priority, status)
│   ├── TaskManager.java   # Core logic: add, filter, search, sort tasks
│   ├── FileHandler.java   # Save/load tasks from file
│   └── ConsoleUI.java     # All console output and formatting
├── data/
│   └── tasks.txt          # Auto-created on first run (do not edit manually)
└── README.md
```

---

## 🚀 How to Run

### Prerequisites
- Java JDK 8 or higher installed
- A terminal / command prompt

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/YOUR_USERNAME/StudentTaskTracker.git
   cd StudentTaskTracker
   ```

2. **Compile the source files**
   ```bash
   javac -d out src/*.java
   ```

3. **Run the application**
   ```bash
   java -cp out src.Main
   ```

> On first run, the `data/tasks.txt` file is created automatically. Tasks are saved after every action.

---

## 🖥️ Usage Example

```
══════════════════════════════════════════════════════════════════════════════
  📚  STUDENT TASK & DEADLINE TRACKER
       Stay organized. Never miss a deadline.
══════════════════════════════════════════════════════════════════════════════

  MAIN MENU
──────────────────────────────────────────────────────────────────────────────
  1. ➕  Add New Task
  2. 📋  View All Tasks
  3. ✅  Mark Task as Completed
  4. 🔍  Search Tasks
  5. 📂  Filter Tasks
  6. 📊  Dashboard / Summary
  7. 🗑️   Delete a Task
  0. 🚪  Exit
──────────────────────────────────────────────────────────────────────────────
  Enter choice: 1

  Task title: Operating Systems Assignment 2
  Subject/Course: OS
  Due date (dd-MM-yyyy): 30-03-2025
  Priority (HIGH / MEDIUM / LOW): HIGH
  Notes (optional): Chapter 5 - Deadlocks

  ✔  Task added successfully! (ID: 1)
```

---

## 📊 OOP Design

| Class | Role |
|---|---|
| `Task` | Model — encapsulates all task data + serialization |
| `TaskManager` | Service — business logic, filtering, searching |
| `FileHandler` | Repository — persistence layer (read/write file) |
| `ConsoleUI` | View — all display/output formatting |
| `Main` | Controller — CLI loop, user input, wires everything |

---

## 🔮 Possible Extensions

- Export tasks to CSV
- Add recurring tasks (weekly submissions)
- JavaFX GUI version
- Email/desktop reminders using Java Timer

---

## 👤 Author

**[Your Name]**  
VIT — [Your Program / Branch]  
BYOP Submission — Java Programming Course
