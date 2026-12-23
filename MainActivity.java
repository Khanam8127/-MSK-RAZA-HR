package com.mskraza.hr;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    DB db; LinearLayout page; String lang="English";
    String tr(String en,String hi,String bn){ return lang.equals("Hindi")?hi:lang.equals("বাংলা")?bn:en; }
    public void onCreate(Bundle b){ super.onCreate(b); db=new DB(); home(); }
    TextView text(String s,int size){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(Color.rgb(30,41,59)); t.setPadding(12,10,12,10); return t; }
    Button button(String s,Runnable r){ Button x=new Button(this); x.setText(s); x.setAllCaps(false); x.setOnClickListener(v->r.run()); return x; }
    void base(String title){
        ScrollView sc=new ScrollView(this); page=new LinearLayout(this); page.setOrientation(1); page.setPadding(18,18,18,18); page.setBackgroundColor(Color.rgb(245,247,251)); sc.addView(page); setContentView(sc);
        TextView h=text(title,24); h.setTextColor(Color.rgb(15,70,130)); h.setTypeface(null,1); page.addView(h);
    }
    void home(){
        base("MSK RAZA HR");
        page.addView(text(tr("Labour & Workforce Management","मजदूर और कार्य प्रबंधन","শ্রমিক ও কর্মী ব্যবস্থাপনা"),16));
        Spinner sp=new Spinner(this); String[] langs={"English","Hindi","বাংলা"}; sp.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,langs));
        sp.setSelection(lang.equals("Hindi")?1:lang.equals("বাংলা")?2:0);
        sp.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){ public void onNothingSelected(android.widget.AdapterView<?> a){} public void onItemSelected(android.widget.AdapterView<?> a,View v,int p,long id){lang=langs[p];} }); page.addView(sp);
        page.addView(button(tr("Register Labour","मजदूर रजिस्टर करें","শ্রমিক নিবন্ধন"),()->form("Labour","name,phone,trade")));
        page.addView(button(tr("Attendance","हाजिरी","হাজিরা"),()->form("Attendance","name,date,status")));
        page.addView(button(tr("Daily Kharchi","दैनिक खर्ची","দৈনিক খরচি"),()->form("Kharchi","name,date,amount,note")));
        page.addView(button(tr("Overtime","ओवरटाइम","ওভারটাইম"),()->form("Overtime","name,date,hours,amount")));
        page.addView(button(tr("Salary Entry","वेतन एंट्री","বেতন এন্ট্রি"),()->form("Salary","name,date,amount,note")));
        page.addView(button(tr("View Reports","रिपोर्ट देखें","রিপোর্ট দেখুন"),()->reports()));
        page.addView(text(tr("Data is saved on this phone in this first version.","इस शुरुआती संस्करण में डेटा इसी फोन में सेव होता है।","এই প্রাথমিক সংস্করণে ডেটা এই ফোনে সংরক্ষিত হয়।"),13));
    }
    void form(String type,String fields){
        base(type); String[] names=fields.split(","); EditText[] inputs=new EditText[names.length];
        for(int i=0;i<names.length;i++){ page.addView(text(names[i].toUpperCase(Locale.ROOT),13)); inputs[i]=new EditText(this); inputs[i].setSingleLine(true); if(names[i].equals("date")) inputs[i].setText(new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date())); if(names[i].equals("status")) inputs[i].setHint("Present / Absent"); page.addView(inputs[i]); }
        page.addView(button("SAVE",()->{ String[] vals=new String[inputs.length]; for(int i=0;i<inputs.length;i++) vals[i]=inputs[i].getText().toString().trim(); if(vals[0].isEmpty()){Toast.makeText(this,"Please enter name",Toast.LENGTH_SHORT).show();return;} db.insert(type,names,vals); Toast.makeText(this,"Saved successfully",Toast.LENGTH_SHORT).show(); home(); }));
        page.addView(button("BACK",()->home()));
    }
    void reports(){
        base("Reports"); Cursor c=db.getReadableDatabase().rawQuery("SELECT kind, payload, created FROM records ORDER BY id DESC",null);
        if(c.getCount()==0) page.addView(text("No records yet.",16)); while(c.moveToNext()) page.addView(text(c.getString(0)+"  •  "+c.getString(1)+"\n"+c.getString(2),14)); c.close(); page.addView(button("BACK",()->home()));
    }
    class DB extends SQLiteOpenHelper {
        DB(){super(MainActivity.this,"msk_raza_hr.db",null,1);} public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE records(id INTEGER PRIMARY KEY AUTOINCREMENT, kind TEXT, payload TEXT, created TEXT)");} public void onUpgrade(SQLiteDatabase d,int a,int b){}
        void insert(String kind,String[] keys,String[] vals){ StringBuilder p=new StringBuilder(); for(int i=0;i<keys.length;i++){if(i>0)p.append(" | ");p.append(keys[i]).append(": ").append(vals[i]);} android.content.ContentValues cv=new android.content.ContentValues(); cv.put("kind",kind);cv.put("payload",p.toString());cv.put("created",new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US).format(new Date()));getWritableDatabase().insert("records",null,cv); }
    }
}
