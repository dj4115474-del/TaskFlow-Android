package com.taskflow.app;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    static final int BG=0xFF080D19, PANEL=0xFF111A2C, PANEL2=0xFF18243B,
            BLUE=0xFF4384FF, CYAN=0xFF43D3FF, WHITE=0xFFF1F6FF, MUTED=0xFF8B9BB5;
    private TaskDbHelper db;
    private LinearLayout list;
    private TextView total, completed, overdue, progress, dateLabel;
    private EditText input;
    private long selectedDue;
    private String filter="all";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        db=new TaskDbHelper(this);
        build();
        refresh();
    }

    private void build() {
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(BG);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true);
        LinearLayout body=new LinearLayout(this); body.setOrientation(1);
        body.setPadding(dp(20),dp(20),dp(20),dp(24)); scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

        LinearLayout top=row(body);
        LinearLayout mark=new LinearLayout(this); mark.setGravity(Gravity.CENTER); mark.setBackground(round(BLUE,14));
        TextView t=label("T",22,Color.WHITE,true); mark.addView(t); top.addView(mark,new LinearLayout.LayoutParams(dp(44),dp(44)));
        LinearLayout brand=new LinearLayout(this); brand.setOrientation(1); brand.setPadding(dp(11),0,0,0);
        top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        brand.addView(label("TASKFLOW",14,WHITE,true)); brand.addView(label("PERSONAL PRODUCTIVITY",9,MUTED,true));
        TextView account=label("ACCOUNT",10,CYAN,true); account.setPadding(dp(10),dp(9),dp(10),dp(9));
        account.setBackground(round(PANEL2,24)); top.addView(account);
        account.setOnClickListener(v->startActivity(new Intent(this,AccountActivity.class)));

        TextView heading=label("Make today\ncount.",32,WHITE,true); heading.setPadding(0,dp(26),0,dp(6)); body.addView(heading);
        dateLabel=label(new SimpleDateFormat("EEEE, MMMM d",Locale.getDefault()).format(new Date()),13,MUTED,false);
        body.addView(dateLabel);

        LinearLayout nav=row(body); nav.setPadding(0,dp(18),0,dp(4));
        navButton(nav,"CALENDAR",()->startActivity(new Intent(this,CalendarActivity.class)));
        navButton(nav,"SETTINGS",()->startActivity(new Intent(this,SettingsActivity.class)));

        LinearLayout stats=new LinearLayout(this); stats.setOrientation(0);
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2); sp.setMargins(0,dp(15),0,dp(14)); body.addView(stats,sp);
        total=stat(stats,"TASKS"); completed=stat(stats,"DONE"); overdue=stat(stats,"OVERDUE");

        LinearLayout progressCard=card(body);
        progress=label("0% completed",12,CYAN,true); progressCard.addView(progress);
        TextView hint=label("Your progress builds one task at a time.",11,MUTED,false);
        hint.setPadding(0,dp(5),0,dp(10)); progressCard.addView(hint);
        LinearLayout track=new LinearLayout(this); track.setBackground(round(0xFF263653,10)); progressCard.addView(track,new LinearLayout.LayoutParams(-1,dp(7)));
        ViewFill fill=new ViewFill(); fill.attach(track);

        TextView addTitle=label("QUICK ADD",10,CYAN,true); addTitle.setLetterSpacing(.1f);
        LinearLayout.LayoutParams atp=new LinearLayout.LayoutParams(-1,-2); atp.setMargins(0,dp(24),0,dp(9)); body.addView(addTitle,atp);
        LinearLayout entry=row(body); entry.setPadding(dp(10),dp(5),dp(5),dp(5)); entry.setBackground(round(PANEL2,15));
        input=new EditText(this); input.setSingleLine(true); input.setTextColor(WHITE); input.setHintTextColor(MUTED);
        input.setHint("Add a task to your day"); input.setTextSize(14); input.setBackgroundColor(Color.TRANSPARENT);
        input.setPadding(dp(8),0,dp(5),0); input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        entry.addView(input,new LinearLayout.LayoutParams(0,dp(48),1));
        Button add=new Button(this); add.setText("ADD"); add.setAllCaps(false); add.setTextColor(Color.WHITE);
        add.setBackground(round(BLUE,12)); entry.addView(add,new LinearLayout.LayoutParams(dp(76),dp(44)));
        add.setOnClickListener(v->addTask());
        input.setOnEditorActionListener((v,a,e)->{if(a==EditorInfo.IME_ACTION_DONE){addTask();return true;}return false;});

        LinearLayout schedule=row(body); schedule.setPadding(0,dp(10),0,dp(4));
        TextView due=label("＋ Set due date",12,CYAN,true); schedule.addView(due);
        due.setOnClickListener(v->pickDate(due));
        TextView reset=label("Clear date",11,MUTED,false); reset.setPadding(dp(15),0,0,0); schedule.addView(reset);
        reset.setOnClickListener(v->{selectedDue=0;due.setText("＋ Set due date");});

        LinearLayout listHead=row(body); LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);
        hp.setMargins(0,dp(22),0,dp(10)); body.addView(listHead,hp);
        listHead.addView(label("MY TASKS",12,WHITE,true),new LinearLayout.LayoutParams(0,-2,1));
        TextView cal=label("OPEN CALENDAR  ↗",9,CYAN,true); listHead.addView(cal); cal.setOnClickListener(v->startActivity(new Intent(this,CalendarActivity.class)));

        LinearLayout tabs=row(body); tabs.setPadding(dp(4),dp(4),dp(4),dp(4)); tabs.setBackground(round(PANEL,13));
        for(String f:new String[]{"all","active","done"}) {
            TextView b=label(f.toUpperCase(Locale.ROOT),10,MUTED,true); b.setGravity(Gravity.CENTER);
            tabs.addView(b,new LinearLayout.LayoutParams(0,dp(38),1));
            b.setOnClickListener(v->{filter=f;refresh();});
        }
        list=new LinearLayout(this); list.setOrientation(1); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,dp(12),0,0); body.addView(list,lp);
        TextView footer=label("TASKFLOW  •  FOCUSED ON WHAT MATTERS",9,MUTED,true);
        footer.setGravity(Gravity.CENTER); footer.setPadding(0,dp(25),0,dp(4)); body.addView(footer);

        LinearLayout bottom=row(root); bottom.setPadding(dp(18),dp(10),dp(18),dp(10)); bottom.setBackgroundColor(PANEL);
        bottomNav(bottom,"HOME",()->{});
        bottomNav(bottom,"CALENDAR",()->startActivity(new Intent(this,CalendarActivity.class)));
        bottomNav(bottom,"SETTINGS",()->startActivity(new Intent(this,SettingsActivity.class)));
        setContentView(root);
    }

    private static class ViewFill {
        void attach(LinearLayout track) {
            // The bar is intentionally a neutral progress track; percentage is shown above.
        }
    }
    private void navButton(LinearLayout p,String text,Runnable r) {
        TextView v=label(text,10,CYAN,true); v.setPadding(0,dp(7),dp(18),dp(7)); p.addView(v); v.setOnClickListener(w->r.run());
    }
    private void bottomNav(LinearLayout p,String text,Runnable r) {
        TextView v=label(text,10,MUTED,true); v.setGravity(Gravity.CENTER); p.addView(v,new LinearLayout.LayoutParams(0,dp(34),1)); v.setOnClickListener(w->r.run());
    }
    private TextView stat(LinearLayout parent,String title) {
        LinearLayout c=new LinearLayout(this); c.setOrientation(1); c.setPadding(dp(11),dp(12),dp(7),dp(11));
        c.setBackground(round(PANEL,14)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);
        p.setMargins(dp(3),0,dp(3),0); parent.addView(c,p);
        TextView cap=label(title,9,MUTED,true); c.addView(cap);
        TextView value=label("0",24,WHITE,true); value.setPadding(0,dp(4),0,0); c.addView(value); return value;
    }
    private LinearLayout card(LinearLayout parent) {
        LinearLayout c=new LinearLayout(this); c.setOrientation(1); c.setPadding(dp(15),dp(14),dp(15),dp(14));
        c.setBackground(round(PANEL,17)); parent.addView(c); return c;
    }
    private LinearLayout row(LinearLayout parent) {
        LinearLayout r=new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL); parent.addView(r,new LinearLayout.LayoutParams(-1,-2)); return r;
    }
    private void pickDate(TextView target) {
        Calendar c=Calendar.getInstance();
        if(selectedDue>0)c.setTimeInMillis(selectedDue);
        new DatePickerDialog(this,(v,y,m,d)->{
            Calendar picked=Calendar.getInstance(); picked.set(y,m,d,12,0,0); picked.set(Calendar.MILLISECOND,0);
            selectedDue=picked.getTimeInMillis();
            target.setText("DUE  "+new SimpleDateFormat("EEE, MMM d",Locale.getDefault()).format(picked.getTime()));
        },c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();
    }
    private void addTask() {
        String title=TaskInputValidator.normalize(input.getText().toString());
        if(!TaskInputValidator.isValid(title)){input.setError(title.isEmpty()?"Enter a task":"Maximum 160 characters");return;}
        if(db.addTask(title,selectedDue,"Normal","General","","")==-1){Toast.makeText(this,"Could not save task",0).show();return;}
        input.setText(""); selectedDue=0; refresh();
    }
    private void refresh() {
        list.removeAllViews(); List<Task> tasks=db.getTasks(); int done=db.countDone(), all=db.countAll();
        total.setText(String.valueOf(all)); completed.setText(String.valueOf(done));
        overdue.setText(String.valueOf(db.countOverdue(System.currentTimeMillis())));
        progress.setText((all==0?0:done*100/all)+"% completed");
        int shown=0;
        for(Task task:tasks) {
            if("active".equals(filter)&&task.done)continue;
            if("done".equals(filter)&&!task.done)continue;
            shown++; addTaskRow(task);
        }
        if(shown==0) {
            TextView empty=label("Nothing here yet.\nAdd a task and start building momentum.",13,MUTED,false);
            empty.setGravity(Gravity.CENTER); empty.setPadding(dp(15),dp(28),dp(15),dp(28)); empty.setBackground(round(PANEL,15)); list.addView(empty);
        }
    }
    private void addTaskRow(Task task) {
        LinearLayout c=new LinearLayout(this); c.setGravity(Gravity.CENTER_VERTICAL); c.setPadding(dp(10),dp(9),dp(9),dp(9));
        c.setBackground(round(PANEL,14)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,0,0,dp(8)); list.addView(c,p);
        CheckBox check=new CheckBox(this); check.setButtonTintList(android.content.res.ColorStateList.valueOf(CYAN)); check.setChecked(task.done);
        c.addView(check,new LinearLayout.LayoutParams(dp(35),dp(42)));
        LinearLayout col=new LinearLayout(this); col.setOrientation(1); col.setPadding(dp(5),0,dp(5),0); c.addView(col,new LinearLayout.LayoutParams(0,-2,1));
        TextView title=label(task.title,14,task.done?MUTED:WHITE,true);
        if(task.done)title.setPaintFlags(title.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG); col.addView(title);
        String meta=task.category+"  •  "+task.priority+(task.dueAt>0?"  •  "+new SimpleDateFormat("MMM d",Locale.getDefault()).format(new Date(task.dueAt)):"");
        col.addView(label(meta,10,MUTED,false));
        TextView del=label("×",23,MUTED,false); del.setGravity(Gravity.CENTER); c.addView(del,new LinearLayout.LayoutParams(dp(30),dp(40)));
        check.setOnCheckedChangeListener((b,on)->{db.setDone(task.id,on);refresh();});
        del.setOnClickListener(v->{new android.app.AlertDialog.Builder(this).setMessage("Delete this task?")
                .setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{db.deleteTask(task.id);refresh();}).show();});
    }
    private TextView label(String s,int size,int color,boolean bold) {
        TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);
        if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return v;
    }
    private GradientDrawable round(int color,int radius) {
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;
    }
    private int dp(int x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    @Override protected void onResume(){super.onResume();if(db!=null)refresh();}
    @Override protected void onDestroy(){if(db!=null)db.close();super.onDestroy();}
}
