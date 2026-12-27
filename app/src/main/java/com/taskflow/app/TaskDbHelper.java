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
    private static final int DB_VERSION = 1;
    private static final String TABLE = "tasks";

    public TaskDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "is_done INTEGER NOT NULL DEFAULT 0, " +
                "created_at INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 has no previous schema to migrate.
    }

    public long addTask(String title) {
        ContentValues values = new ContentValues();
        values.put("title", TaskInputValidator.normalize(title));
        values.put("is_done", 0);
        values.put("created_at", System.currentTimeMillis());
        return getWritableDatabase().insert(TABLE, null, values);
    }

    public List<Task> getTasks() {
        List<Task> tasks = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(
                TABLE, new String[]{"id", "title", "is_done"},
                null, null, null, null, "is_done ASC, created_at DESC")) {
            while (cursor.moveToNext()) {
                tasks.add(new Task(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getInt(2) == 1
                ));
            }
        }
        return tasks;
    }

    public int setDone(long id, boolean done) {
        ContentValues values = new ContentValues();
        values.put("is_done", done ? 1 : 0);
        return getWritableDatabase().update(TABLE, values, "id = ?",
                new String[]{String.valueOf(id)});
    }

    public int deleteTask(long id) {
        return getWritableDatabase().delete(TABLE, "id = ?",
                new String[]{String.valueOf(id)});
    }

    public int countDone() {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TABLE + " WHERE is_done = 1", null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    public int countAll() {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TABLE, null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }
}
