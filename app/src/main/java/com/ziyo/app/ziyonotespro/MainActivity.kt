package com.ziyoprime.notespro
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*

import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*

import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*
;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {
    private ArrayList<String> noteList;
    private ArrayAdapter<String> adapter;
    private SharedPreferences prefs;
    private static final String PREF_NAME = "ZiyoNotesPrefs";
    private static final String KEY_NOTES = "notes_set";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        noteList = new ArrayList<>();
        loadNotes();

        // Asosiy Layout (Zamonaviy Dark Tma)
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.parseColor("#121212"));
        mainLayout.setPadding(32, 32, 32, 32);

        // Sarlavha
        TextView title = new TextView(this);
        title.setText("ZIYO NOTES PRO");
        title.setTextColor(Color.parseColor("#00E676"));
        title.setTextSize(24);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 16, 0, 32);
        mainLayout.addView(title);

        // Yangi eslatma yozish uchun maydon
        final EditText inputNote = new EditText(this);
        inputNote.setHint("Yangi eslatma yozing...");
        inputNote.setHintTextColor(Color.parseColor("#757575"));
        inputNote.setTextColor(Color.WHITE);
        inputNote.setBackgroundColor(Color.parseColor("#1E1E1E"));
        inputNote.setPadding(24, 24, 24, 24);
        mainLayout.addView(inputNote);

        // Qo'shish tugmasi
        Button addBtn = new Button(this);
        addBtn.setText("QO'SHISH");
        addBtn.setTextColor(Color.BLACK);
        addBtn.setBackgroundColor(Color.parseColor("#00E676"));
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnParams.setMargins(0, 24, 0, 32);
        addBtn.setLayoutParams(btnParams);
        mainLayout.addView(addBtn);

        // Eslatmalar ro'yxati (ListView)
        ListView listView = new ListView(this);
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, noteList) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView tv = view.findViewById(android.R.id.text1);
                tv.setTextColor(Color.WHITE);
                tv.setPadding(16, 16, 16, 16);
                view.setBackgroundColor(Color.parseColor("#1E1E1E"));
                return view;
            }
        };
        listView.setAdapter(adapter);
        mainLayout.addView(listView);

        // Tugma bosilganda
        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = inputNote.getText().toString().trim();
                if (!text.isEmpty()) {
                    String timeStamp = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date());
                    String fullNote = text + "\n[" + timeStamp + "]";
                    noteList.add(0, fullNote);
                    saveNotes();
                    adapter.notifyDataSetChanged();
                    inputNote.setText("");
                    Toast.makeText(MainActivity.this, "Saqlandi, bro!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Bo'sh matn yozib bo'lmaydi!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Ro'yxatdan element o'chirish uchun bosish
        listView.setOnItemClickListener((parent, view, position, id) -> {
            final int pos = position;
            new AlertDialog.Builder(MainActivity.this)
                .setTitle("O'chirish")
                .setMessage("Bu eslatmani o'chirib tashlaymizmi?")
                .setPositiveButton("Ha", (dialog, which) -> {
                    noteList.remove(pos);
                    saveNotes();
                    adapter.notifyDataSetChanged();
                    Toast.makeText(MainActivity.this, "O'chirildi!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Yo'q", null)
                .show();
        });

        setContentView(mainLayout);
    }

    private void saveNotes() {
        Set<String> set = new HashSet<>(noteList);
        prefs.edit().putStringSet(KEY_NOTES, set).apply();
    }

    private void loadNotes() {
        Set<String> set = prefs.getStringSet(KEY_NOTES, new HashSet<>());
        noteList.clear();
        noteList.addAll(set);
    }
}