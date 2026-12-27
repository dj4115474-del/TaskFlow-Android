package com.taskflow.app;

public class Task {
    public final long id;
    public final String title;
    public final boolean done;

    public Task(long id, String title, boolean done) {
        this.id = id;
        this.title = title;
        this.done = done;
    }
}
