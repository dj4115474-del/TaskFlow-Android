package com.taskflow.app;

public class Task {
    public final long id;
    public final String title;
    public final boolean done;
    public final long dueAt;
    public final String priority;
    public final String category;
    public final String project;
    public final String notes;

    public Task(long id, String title, boolean done, long dueAt,
                String priority, String category, String project, String notes) {
        this.id = id;
        this.title = title;
        this.done = done;
        this.dueAt = dueAt;
        this.priority = priority == null ? "Normal" : priority;
        this.category = category == null ? "General" : category;
        this.project = project == null ? "" : project;
        this.notes = notes == null ? "" : notes;
    }
}
