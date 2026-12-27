package com.taskflow.app;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.content.Context;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(10, 15, 28);
    private final int panel = Color.rgb(20, 29, 48);
    private final int blue = Color.rgb(67, 130, 255);
    private final int white = Color.rgb(240, 244, 255);
    private final int muted = Color.rgb(150, 163, 187);

    private TaskDbHelper db;
    private LinearLayout taskList;
    private TextView summary;
    private EditText taskInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = new TaskDbHelper(this);
        buildScreen();
        refreshTasks();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(30), dp(22), dp(18));
        root.setBackgroundColor(bg);

        TextView brand = text("TASKFLOW", 13, blue, true);
        brand.setLetterSpacing(0.16f);
        root.addView(brand);

        TextView heading = text("Make today\ncount.", 32, white, true);
        heading.setPadding(0, dp(13), 0, dp(6));
        root.addView(heading);

        summary = text("Your tasks, organized.", 14, muted, false);
        root.addView(summary);

        LinearLayout entry = new LinearLayout(this);
        entry.setGravity(Gravity.CENTER_VERTICAL);
        entry.setOrientation(LinearLayout.HORIZONTAL);
        entry.setPadding(dp(12), dp(5), dp(5), dp(5));
        entry.setBackground(round(panel, 16));
        LinearLayout.LayoutParams entryParams = new LinearLayout.LayoutParams(
                -1, dp(58));
        entryParams.setMargins(0, dp(24), 0, dp(20));
        root.addView(entry, entryParams);

        taskInput = new EditText(this);
        taskInput.setSingleLine(true);
        taskInput.setTextColor(white);
        taskInput.setHintTextColor(muted);
        taskInput.setHint("Add a task...");
        taskInput.setTextSize(15);
        taskInput.setBackgroundColor(Color.TRANSPARENT);
        taskInput.setPadding(dp(8), 0, dp(5), 0);
        taskInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        entry.addView(taskInput, new LinearLayout.LayoutParams(0, -1, 1));

        Button add = button("ADD");
        entry.addView(add, new LinearLayout.LayoutParams(dp(72), dp(46)));
        add.setOnClickListener(v -> addTask());
        taskInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addTask();
                return true;
            }
            return false;
        });

        TextView section = text("YOUR TASKS", 12, muted, true);
        section.setLetterSpacing(0.12f);
        section.setPadding(0, 0, 0, dp(12));
        root.addView(section);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        taskList = new LinearLayout(this);
        taskList.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(taskList);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView footer = text("OFFLINE • SAVED ON THIS DEVICE", 10, muted, true);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(14), 0, 0);
        root.addView(footer);

        setContentView(root);
    }

    private void addTask() {
        String value = TaskInputValidator.normalize(taskInput.getText().toString());
        if (!TaskInputValidator.isValid(value)) {
            taskInput.setError(value.isEmpty() ? "Enter a task" : "Maximum 160 characters");
            return;
        }
        if (db.addTask(value) == -1) {
            Toast.makeText(this, "Could not save task", Toast.LENGTH_SHORT).show();
            return;
        }
        taskInput.setText("");
        refreshTasks();
    }

    private void refreshTasks() {
        taskList.removeAllViews();
        List<Task> tasks = db.getTasks();
        int done = db.countDone();
        summary.setText(tasks.size() + " tasks  •  " + done + " completed");

        if (tasks.isEmpty()) {
            TextView empty = text("Nothing here yet.\nAdd your first task above.", 15, muted, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(55), 0, dp(30));
            taskList.addView(empty);
            return;
        }

        for (Task task : tasks) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(7), dp(10), dp(7));
            row.setBackground(round(panel, 14));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(62));
            params.setMargins(0, 0, 0, dp(10));
            taskList.addView(row, params);

            CheckBox check = new CheckBox(this);
            check.setButtonTintList(android.content.res.ColorStateList.valueOf(
                    task.done ? blue : muted));
            check.setChecked(task.done);
            row.addView(check);

            TextView title = text(task.title, 14, task.done ? muted : white, false);
            title.setMaxLines(2);
            title.setGravity(Gravity.CENTER_VERTICAL);
            if (task.done) title.setPaintFlags(title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            row.addView(title, new LinearLayout.LayoutParams(0, -1, 1));
            check.setOnCheckedChangeListener((button, checked) -> {
                db.setDone(task.id, checked);
                refreshTasks();
            });

            TextView delete = text("×", 26, muted, false);
            delete.setGravity(Gravity.CENTER);
            delete.setPadding(dp(12), 0, dp(5), 0);
            row.addView(delete);
            delete.setOnClickListener(v -> {
                db.deleteTask(task.id);
                refreshTasks();
            });
        }
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private Button button(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(12);
        button.setTextColor(Color.WHITE);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setAllCaps(false);
        button.setBackground(round(blue, 12));
        return button;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}
