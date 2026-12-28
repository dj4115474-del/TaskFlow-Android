package com.taskflow.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class TaskDbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "taskflow.db";
    private static final int DB_VERSION = 2;
    private static final String TABLE = "tasks";

    public TaskDbHelper(Context context) { super(context, DB_NAME, null, DB_VERSION); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "is_done INTEGER NOT NULL DEFAULT 0, " +
                "created_at INTEGER NOT NULL, " +
                "due_at INTEGER NOT NULL DEFAULT 0, " +
                "priority TEXT NOT NULL DEFAULT 'Normal', " +
                "category TEXT NOT NULL DEFAULT 'General', " +
                "project TEXT NOT NULL DEFAULT '', " +
                "notes TEXT NOT NULL DEFAULT '')");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            addColumn(db, "due_at", "INTEGER NOT NULL DEFAULT 0");
            addColumn(db, "priority", "TEXT NOT NULL DEFAULT 'Normal'");
            addColumn(db, "category", "TEXT NOT NULL DEFAULT 'General'");
            addColumn(db, "project", "TEXT NOT NULL DEFAULT ''");
            addColumn(db, "notes", "TEXT NOT NULL DEFAULT ''");
        }
    }

    private void addColumn(SQLiteDatabase db, String name, String definition) {
        db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + name + " " + definition);
    }

    public long addTask(String title) {
        return addTask(title, 0L, "Normal", "General", "", "");
    }

    public long addTask(String title, long dueAt, String priority,
                        String category, String project, String notes) {
        ContentValues values = new ContentValues();
        values.put("title", TaskInputValidator.normalize(title));
        values.put("is_done", 0);
        values.put("created_at", System.currentTimeMillis());
        values.put("due_at", dueAt);
        values.put("priority", priority);
        values.put("category", category);
        values.put("project", project);
        values.put("notes", notes);
        return getWritableDatabase().insert(TABLE, null, values);
    }

    public List<Task> getTasks() {
        List<Task> tasks = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(TABLE,
                new String[]{"id","title","is_done","due_at","priority","category","project","notes"},
                null, null, null, null, "is_done ASC, CASE WHEN due_at=0 THEN 1 ELSE 0 END ASC, due_at ASC, created_at DESC")) {
            while (c.moveToNext()) tasks.add(new Task(c.getLong(0), c.getString(1),
                    c.getInt(2) == 1, c.getLong(3), c.getString(4),
                    c.getString(5), c.getString(6), c.getString(7)));
        }
        return tasks;
    }

    public int setDone(long id, boolean done) {
        ContentValues v = new ContentValues(); v.put("is_done", done ? 1 : 0);
        return getWritableDatabase().update(TABLE, v, "id=?", new String[]{String.valueOf(id)});
    }
    public int deleteTask(long id) {
        return getWritableDatabase().delete(TABLE, "id=?", new String[]{String.valueOf(id)});
    }
    public int clearCompleted() {
        return getWritableDatabase().delete(TABLE, "is_done=1", null);
    }
    public int countDone() { return count("is_done=1"); }
    public int countAll() { return count(null); }
    public int countOverdue(long now) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TABLE + " WHERE is_done=0 AND due_at>0 AND due_at<?",
                new String[]{String.valueOf(now)})) { return c.moveToFirst() ? c.getInt(0) : 0; }
    }
    private int count(String where) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TABLE + (where == null ? "" : " WHERE " + where), null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }
}
