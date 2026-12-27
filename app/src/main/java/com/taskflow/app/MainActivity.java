package com.taskflow.app;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(8, 13, 25);
    private static final int PANEL = Color.rgb(17, 26, 44);
    private static final int PANEL_LIGHT = Color.rgb(24, 36, 59);
    private static final int BLUE = Color.rgb(67, 132, 255);
    private static final int CYAN = Color.rgb(67, 211, 255);
    private static final int WHITE = Color.rgb(241, 246, 255);
    private static final int MUTED = Color.rgb(139, 155, 181);
    private static final int LINE = Color.rgb(37, 52, 78);

    private TaskDbHelper db;
    private LinearLayout taskList;
    private TextView summary, totalValue, doneValue, progressLabel;
    private LinearLayout progressFill;
    private EditText taskInput;
    private TextView allTab, activeTab, doneTab;
    private String filter = "all";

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
        root.setBackgroundColor(BG);

        ScrollView page = new ScrollView(this);
        page.setFillViewport(true);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(22), dp(22), dp(22), dp(28));
        page.addView(content);
        root.addView(page, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        content.addView(top, new LinearLayout.LayoutParams(-1, dp(46)));

        LinearLayout brandMark = new LinearLayout(this);
        brandMark.setGravity(Gravity.CENTER);
        brandMark.setBackground(round(BLUE, 14));
        brandMark.addView(text("T", 21, Color.WHITE, true));
        top.addView(brandMark, new LinearLayout.LayoutParams(dp(42), dp(42)));

        LinearLayout brandText = new LinearLayout(this);
        brandText.setOrientation(LinearLayout.VERTICAL);
        brandText.setPadding(dp(11), 0, 0, 0);
        top.addView(brandText, new LinearLayout.LayoutParams(0, -2, 1));
        TextView brand = text("TASKFLOW", 14, WHITE, true);
        brand.setLetterSpacing(0.12f);
        brandText.addView(brand);
        TextView subBrand = text("PERSONAL WORKSPACE", 9, MUTED, true);
        subBrand.setLetterSpacing(0.08f);
        brandText.addView(subBrand);

        TextView today = text("⚙  SETTINGS", 10, CYAN, true);
        today.setLetterSpacing(0.14f);
        today.setPadding(dp(12), dp(8), dp(12), dp(8));
        today.setBackground(round(PANEL_LIGHT, 30));
        top.addView(today);
        today.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        TextView greeting = text("Your day,\nyour momentum.", 31, WHITE, true);
        greeting.setLineSpacing(dp(1), 1.0f);
        greeting.setPadding(0, dp(28), 0, dp(7));
        content.addView(greeting);

        summary = text("A clear plan makes room for great work.", 13, MUTED, false);
        content.addView(summary);

        LinearLayout overview = new LinearLayout(this);
        overview.setOrientation(LinearLayout.VERTICAL);
        overview.setPadding(dp(18), dp(17), dp(18), dp(17));
        overview.setBackground(round(PANEL, 20));
        LinearLayout.LayoutParams overviewParams = new LinearLayout.LayoutParams(-1, -2);
        overviewParams.setMargins(0, dp(22), 0, dp(14));
        content.addView(overview, overviewParams);

        LinearLayout overviewTop = new LinearLayout(this);
        overviewTop.setGravity(Gravity.CENTER_VERTICAL);
        overview.addView(overviewTop);
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        overviewTop.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));
        TextView overviewTitle = text("DAILY OVERVIEW", 10, MUTED, true);
        overviewTitle.setLetterSpacing(0.12f);
        labels.addView(overviewTitle);
        TextView overviewSub = text("Small steps. Real progress.", 13, WHITE, true);
        overviewSub.setPadding(0, dp(5), 0, 0);
        labels.addView(overviewSub);
        TextView icon = text("↗", 23, CYAN, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(round(PANEL_LIGHT, 13));
        overviewTop.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));

        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams statsParams = new LinearLayout.LayoutParams(-1, -2);
        statsParams.setMargins(0, dp(19), 0, dp(15));
        overview.addView(stats, statsParams);
        addStat(stats, "TOTAL TASKS", true);
        addStat(stats, "COMPLETED", false);

        LinearLayout progressHeader = new LinearLayout(this);
        progressHeader.setGravity(Gravity.CENTER_VERTICAL);
        overview.addView(progressHeader);
        progressLabel = text("0% complete", 11, CYAN, true);
        progressHeader.addView(progressLabel, new LinearLayout.LayoutParams(0, -2, 1));
        TextView progressHint = text("DAILY PROGRESS", 9, MUTED, true);
        progressHint.setLetterSpacing(0.07f);
        progressHeader.addView(progressHint);

        LinearLayout track = new LinearLayout(this);
        track.setBackground(round(LINE, 20));
        track.setClipToOutline(true);
        LinearLayout.LayoutParams trackParams = new LinearLayout.LayoutParams(-1, dp(7));
        trackParams.setMargins(0, dp(10), 0, 0);
        overview.addView(track, trackParams);
        progressFill = new LinearLayout(this);
        progressFill.setBackground(round(BLUE, 20));
        track.addView(progressFill, new LinearLayout.LayoutParams(0, -1));

        TextView addHeading = text("ADD A TASK", 10, MUTED, true);
        addHeading.setLetterSpacing(0.12f);
        LinearLayout.LayoutParams addHeadingParams = new LinearLayout.LayoutParams(-1, -2);
        addHeadingParams.setMargins(0, dp(15), 0, dp(10));
        content.addView(addHeading, addHeadingParams);

        LinearLayout entry = new LinearLayout(this);
        entry.setGravity(Gravity.CENTER_VERTICAL);
        entry.setOrientation(LinearLayout.HORIZONTAL);
        entry.setPadding(dp(12), dp(5), dp(5), dp(5));
        entry.setBackground(round(PANEL_LIGHT, 16));
        content.addView(entry, new LinearLayout.LayoutParams(-1, dp(58)));

        taskInput = new EditText(this);
        taskInput.setSingleLine(true);
        taskInput.setTextColor(WHITE);
        taskInput.setHintTextColor(MUTED);
        taskInput.setHint("What needs to get done?");
        taskInput.setTextSize(14);
        taskInput.setBackgroundColor(Color.TRANSPARENT);
        taskInput.setPadding(dp(8), 0, dp(5), 0);
        taskInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        entry.addView(taskInput, new LinearLayout.LayoutParams(0, -1, 1));

        Button add = new Button(this);
        add.setText("+  ADD");
        add.setTextSize(12);
        add.setTextColor(Color.WHITE);
        add.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        add.setAllCaps(false);
        add.setBackground(round(BLUE, 12));
        entry.addView(add, new LinearLayout.LayoutParams(dp(88), dp(46)));
        add.setOnClickListener(v -> addTask());
        taskInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addTask();
                return true;
            }
            return false;
        });

        LinearLayout listHeader = new LinearLayout(this);
        listHeader.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams listHeaderParams = new LinearLayout.LayoutParams(-1, -2);
        listHeaderParams.setMargins(0, dp(27), 0, dp(13));
        content.addView(listHeader, listHeaderParams);
        TextView listTitle = text("MY TASKS", 12, WHITE, true);
        listTitle.setLetterSpacing(0.1f);
        listHeader.addView(listTitle, new LinearLayout.LayoutParams(0, -2, 1));
        TextView saved = text("SAVED ON DEVICE", 9, MUTED, true);
        saved.setLetterSpacing(0.06f);
        listHeader.addView(saved);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(dp(4), dp(4), dp(4), dp(4));
        tabs.setBackground(round(PANEL, 14));
        content.addView(tabs, new LinearLayout.LayoutParams(-1, dp(45)));
        allTab = tab("ALL");
        activeTab = tab("ACTIVE");
        doneTab = tab("DONE");
        tabs.addView(allTab, new LinearLayout.LayoutParams(0, -1, 1));
        tabs.addView(activeTab, new LinearLayout.LayoutParams(0, -1, 1));
        tabs.addView(doneTab, new LinearLayout.LayoutParams(0, -1, 1));
        allTab.setOnClickListener(v -> setFilter("all"));
        activeTab.setOnClickListener(v -> setFilter("active"));
        doneTab.setOnClickListener(v -> setFilter("done"));

        taskList = new LinearLayout(this);
        taskList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams taskListParams = new LinearLayout.LayoutParams(-1, -2);
        taskListParams.setMargins(0, dp(14), 0, 0);
        content.addView(taskList, taskListParams);

        TextView footer = text("TASKFLOW  •  FOCUSED ON WHAT MATTERS", 9, MUTED, true);
        footer.setGravity(Gravity.CENTER);
        footer.setLetterSpacing(0.08f);
        footer.setPadding(0, dp(25), 0, dp(5));
        content.addView(footer);

        setContentView(root);
    }

    private void addStat(LinearLayout parent, String label, boolean total) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(13), dp(11), dp(10), dp(10));
        card.setBackground(round(PANEL_LIGHT, 14));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
        if (!total) params.setMargins(dp(9), 0, 0, 0);
        parent.addView(card, params);
        TextView caption = text(label, 9, MUTED, true);
        caption.setLetterSpacing(0.06f);
        card.addView(caption);
        TextView value = text("0", 25, total ? WHITE : CYAN, true);
        value.setPadding(0, dp(4), 0, 0);
        card.addView(value);
        if (total) totalValue = value;
        else doneValue = value;
    }

    private TextView tab(String label) {
        TextView view = text(label, 10, MUTED, true);
        view.setGravity(Gravity.CENTER);
        view.setLetterSpacing(0.08f);
        view.setBackground(round(Color.TRANSPARENT, 10));
        return view;
    }

    private void setFilter(String value) {
        filter = value;
        updateTabs();
        refreshTasks();
    }

    private void updateTabs() {
        styleTab(allTab, "all".equals(filter));
        styleTab(activeTab, "active".equals(filter));
        styleTab(doneTab, "done".equals(filter));
    }

    private void styleTab(TextView tab, boolean selected) {
        tab.setTextColor(selected ? WHITE : MUTED);
        tab.setBackground(round(selected ? BLUE : Color.TRANSPARENT, 10));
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
        filter = "all";
        updateTabs();
        refreshTasks();
    }

    private void refreshTasks() {
        taskList.removeAllViews();
        List<Task> tasks = db.getTasks();
        int done = db.countDone();
        int total = tasks.size();
        int percent = total == 0 ? 0 : done * 100 / total;

        totalValue.setText(String.valueOf(total));
        doneValue.setText(String.valueOf(done));
        progressLabel.setText(percent + "% complete");
        summary.setText(total == 0
                ? "A clear plan makes room for great work."
                : (total - done) + " tasks to go  •  " + done + " completed");

        progressFill.post(() -> {
            android.view.View parent = (android.view.View) progressFill.getParent();
            int available = parent.getWidth();
            int width = total == 0 ? 0 : (int) (available * (percent / 100f));
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) progressFill.getLayoutParams();
            lp.width = width;
            progressFill.setLayoutParams(lp);
        });

        updateTabs();
        int shown = 0;
        for (Task task : tasks) {
            if ("active".equals(filter) && task.done) continue;
            if ("done".equals(filter) && !task.done) continue;
            shown++;
            addTaskRow(task);
        }

        if (shown == 0) {
            String message;
            if ("done".equals(filter)) message = "No completed tasks yet.\nFinish a task and it will appear here.";
            else if ("active".equals(filter)) message = "You're all caught up.\nNo active tasks right now.";
            else message = "Your task list starts here.\nAdd your first task above.";
            TextView empty = text(message, 13, MUTED, false);
            empty.setGravity(Gravity.CENTER);
            empty.setLineSpacing(dp(5), 1.0f);
            empty.setPadding(dp(15), dp(35), dp(15), dp(35));
            empty.setBackground(round(PANEL, 16));
            taskList.addView(empty, new LinearLayout.LayoutParams(-1, -2));
        }
    }

    private void addTaskRow(Task task) {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        card.setBackground(round(PANEL, 15));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 0, 0, dp(9));
        taskList.addView(card, params);

        CheckBox check = new CheckBox(this);
        check.setButtonTintList(new ColorStateList(
                new int[][] { new int[] { android.R.attr.state_checked }, new int[] {} },
                new int[] { CYAN, MUTED }));
        check.setChecked(task.done);
        card.addView(check, new LinearLayout.LayoutParams(dp(34), dp(42)));

        LinearLayout textColumn = new LinearLayout(this);
        textColumn.setOrientation(LinearLayout.VERTICAL);
        textColumn.setPadding(dp(7), dp(2), dp(5), dp(2));
        card.addView(textColumn, new LinearLayout.LayoutParams(0, -2, 1));
        TextView title = text(task.title, 14, task.done ? MUTED : WHITE, true);
        title.setMaxLines(3);
        if (task.done) title.setPaintFlags(title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        textColumn.addView(title);
        TextView state = text(task.done ? "COMPLETED" : "IN PROGRESS", 9,
                task.done ? CYAN : MUTED, true);
        state.setLetterSpacing(0.07f);
        state.setPadding(0, dp(5), 0, 0);
        textColumn.addView(state);

        TextView delete = text("×", 24, MUTED, false);
        delete.setGravity(Gravity.CENTER);
        card.addView(delete, new LinearLayout.LayoutParams(dp(32), dp(42)));
        check.setOnCheckedChangeListener((button, checked) -> {
            db.setDone(task.id, checked);
            refreshTasks();
        });
        delete.setOnClickListener(v -> {
            db.deleteTask(task.id);
            refreshTasks();
        });
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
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
        if (db != null) db.close();
        super.onDestroy();
    }
}
