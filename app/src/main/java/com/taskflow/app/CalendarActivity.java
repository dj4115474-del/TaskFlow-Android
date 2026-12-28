package com.taskflow.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class CalendarActivity extends Activity {
    private static final int BG=0xFF080D19, PANEL=0xFF111A2C, BLUE=0xFF4384FF, WHITE=0xFFF1F6FF, MUTED=0xFF8B9BB5, CYAN=0xFF43D3FF;
    private Calendar month=Calendar.getInstance();
    private LinearLayout grid, agenda;
    private TextView monthTitle;
    private TaskDbHelper db;
    @Override protected void onCreate(Bundle b){super.onCreate(b);db=new TaskDbHelper(this);build();}
    private void build(){
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(20),dp(18),dp(18));root.setBackgroundColor(BG);
        LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);root.addView(top);
        TextView back=label("‹",30,CYAN,true);top.addView(back);back.setOnClickListener(v->finish());
        monthTitle=label("",21,WHITE,true);monthTitle.setPadding(dp(15),0,0,0);top.addView(monthTitle,new LinearLayout.LayoutParams(0,-2,1));
        TextView today=label("TODAY",10,CYAN,true);top.addView(today);today.setOnClickListener(v->{month=Calendar.getInstance();render();});
        LinearLayout arrows=new LinearLayout(this);arrows.setGravity(Gravity.CENTER);arrows.setPadding(0,dp(18),0,dp(12));root.addView(arrows);
        TextView prev=label("‹  PREVIOUS",11,MUTED,true), next=label("NEXT  ›",11,MUTED,true);
        arrows.addView(prev,new LinearLayout.LayoutParams(0,-2,1));arrows.addView(next);
        prev.setOnClickListener(v->{month.add(Calendar.MONTH,-1);render();});next.setOnClickListener(v->{month.add(Calendar.MONTH,1);render();});
        grid=new LinearLayout(this);grid.setOrientation(1);grid.setPadding(dp(8),dp(10),dp(8),dp(10));grid.setBackground(round(PANEL,17));root.addView(grid);
        TextView agendaTitle=label("SCHEDULE",11,CYAN,true);agendaTitle.setPadding(0,dp(22),0,dp(10));root.addView(agendaTitle);
        ScrollView sc=new ScrollView(this);agenda=new LinearLayout(this);agenda.setOrientation(1);sc.addView(agenda);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout bottom=new LinearLayout(this);bottom.setGravity(Gravity.CENTER);bottom.setPadding(0,dp(12),0,0);root.addView(bottom);
        TextView home=label("BACK TO TASKS",10,CYAN,true);bottom.addView(home);home.setOnClickListener(v->finish());
        setContentView(root);render();
    }
    private void render(){
        monthTitle.setText(new SimpleDateFormat("MMMM yyyy",Locale.getDefault()).format(month.getTime()));
        grid.removeAllViews(); agenda.removeAllViews();
        String[] days={"S","M","T","W","T","F","S"}; LinearLayout head=new LinearLayout(this);grid.addView(head);
        for(String d:days){TextView t=label(d,10,MUTED,true);t.setGravity(Gravity.CENTER);head.addView(t,new LinearLayout.LayoutParams(0,dp(30),1));}
        Calendar first=(Calendar)month.clone();first.set(Calendar.DAY_OF_MONTH,1);int offset=first.get(Calendar.DAY_OF_WEEK)-1;
        int max=month.getActualMaximum(Calendar.DAY_OF_MONTH); Calendar today=Calendar.getInstance();
        Map<Integer,Integer> dueCounts=new HashMap<>();
        for(Task t:db.getTasks())if(t.dueAt>0){Calendar d=Calendar.getInstance();d.setTimeInMillis(t.dueAt);if(d.get(Calendar.YEAR)==month.get(Calendar.YEAR)&&d.get(Calendar.MONTH)==month.get(Calendar.MONTH))dueCounts.put(d.get(Calendar.DAY_OF_MONTH),dueCounts.getOrDefault(d.get(Calendar.DAY_OF_MONTH),0)+1);}
        int day=1;
        for(int week=0;week<6&&day<=max;week++){
            LinearLayout line=new LinearLayout(this);grid.addView(line);
            for(int col=0;col<7;col++){
                TextView cell=label("",12,WHITE,false);cell.setGravity(Gravity.CENTER);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(43),1);line.addView(cell,cp);
                if((week==0&&col<offset)||day>max)continue;
                final int selected=day;cell.setText(String.valueOf(day));
                if(today.get(Calendar.YEAR)==month.get(Calendar.YEAR)&&today.get(Calendar.MONTH)==month.get(Calendar.MONTH)&&today.get(Calendar.DAY_OF_MONTH)==day)cell.setTextColor(CYAN);
                if(dueCounts.containsKey(day)){cell.setBackground(round(0xFF243A5F,11));}
                cell.setOnClickListener(v->showDay(selected));day++;
            }
        }
        showDay(today.get(Calendar.DAY_OF_MONTH));
    }
    private void showDay(int day){
        agenda.removeAllViews();Calendar start=(Calendar)month.clone();start.set(Calendar.DAY_OF_MONTH,day);start.set(Calendar.HOUR_OF_DAY,0);start.set(Calendar.MINUTE,0);start.set(Calendar.SECOND,0);start.set(Calendar.MILLISECOND,0);
        Calendar end=(Calendar)start.clone();end.add(Calendar.DAY_OF_MONTH,1);
        TextView date=label(new SimpleDateFormat("EEEE, MMMM d",Locale.getDefault()).format(start.getTime()),13,WHITE,true);date.setPadding(0,0,0,dp(10));agenda.addView(date);
        int count=0;
        for(Task t:db.getTasks())if(t.dueAt>=start.getTimeInMillis()&&t.dueAt<end.getTimeInMillis()){
            count++;LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(13),dp(12),dp(13),dp(12));card.setBackground(round(PANEL,13));
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(8));agenda.addView(card,p);
            card.addView(label(t.title,13,WHITE,true));card.addView(label(t.done?"COMPLETED":"DUE  •  "+t.priority,10,CYAN,false));
        }
        if(count==0){TextView empty=label("No scheduled tasks for this day.",12,MUTED,false);empty.setPadding(dp(4),dp(12),0,dp(12));agenda.addView(empty);}
    }
    private TextView label(String s,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return v;}
    private GradientDrawable round(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    @Override protected void onDestroy(){if(db!=null)db.close();super.onDestroy();}
}
