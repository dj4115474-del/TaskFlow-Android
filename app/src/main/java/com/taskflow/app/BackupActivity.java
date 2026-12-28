package com.taskflow.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class BackupActivity extends Activity {
    private static final int EXPORT=801,IMPORT=802;
    @Override protected void onCreate(Bundle b){super.onCreate(b);String action=getIntent().getAction();if("EXPORT".equals(action))exportFile();else importFile();}
    private void exportFile(){Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");i.putExtra(Intent.EXTRA_TITLE,"taskflow-backup.json");startActivityForResult(i,EXPORT);}
    private void importFile(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");startActivityForResult(i,IMPORT);}
    @Override protected void onActivityResult(int r,int c,Intent data){super.onActivityResult(r,c,data);if(c!=RESULT_OK||data==null)return;try{
        if(r==EXPORT)writeBackup(data.getData());else if(r==IMPORT)restore(data.getData());
    }catch(Exception e){Toast.makeText(this,"Backup failed: "+e.getMessage(),Toast.LENGTH_LONG).show();}finally{finish();}}
    private void writeBackup(Uri uri)throws Exception{
        TaskDbHelper db=new TaskDbHelper(this);JSONArray arr=new JSONArray();
        for(Task t:db.getTasks()){JSONObject o=new JSONObject();o.put("title",t.title);o.put("done",t.done);o.put("due_at",t.dueAt);o.put("priority",t.priority);o.put("category",t.category);o.put("project",t.project);o.put("notes",t.notes);arr.put(o);}
        db.close();JSONObject root=new JSONObject();root.put("format","taskflow-backup-v1");root.put("tasks",arr);
        try(OutputStream out=getContentResolver().openOutputStream(uri)){out.write(root.toString(2).getBytes(StandardCharsets.UTF_8));}
        Toast.makeText(this,"Backup exported",Toast.LENGTH_SHORT).show();
    }
    private void restore(Uri uri)throws Exception{
        StringBuilder s=new StringBuilder();try(BufferedReader r=new BufferedReader(new InputStreamReader(getContentResolver().openInputStream(uri),StandardCharsets.UTF_8))){String line;while((line=r.readLine())!=null)s.append(line);}
        JSONObject root=new JSONObject(s.toString());if(!"taskflow-backup-v1".equals(root.optString("format")))throw new IllegalArgumentException("Unsupported backup format");
        JSONArray arr=root.getJSONArray("tasks");TaskDbHelper db=new TaskDbHelper(this);int count=0;
        for(int i=0;i<arr.length();i++){JSONObject o=arr.getJSONObject(i);String title=o.optString("title","").trim();if(title.isEmpty()||title.length()>160)continue;
            long id=db.addTask(title,o.optLong("due_at",0),o.optString("priority","Normal"),o.optString("category","General"),o.optString("project",""),o.optString("notes",""));
            if(id!=-1){if(o.optBoolean("done",false))db.setDone(id,true);count++;}}
        db.close();Toast.makeText(this,count+" tasks restored",Toast.LENGTH_LONG).show();
    }
}
