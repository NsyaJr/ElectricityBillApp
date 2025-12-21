package com.example.electricitybillapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listView;
    Button btnBack;
    DBHelper db;
    ArrayList<String> list;
    ArrayList<Integer> idList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listView = findViewById(R.id.listView);
        btnBack = findViewById(R.id.btnBack);
        db = new DBHelper(this);
        list = new ArrayList<>();
        idList = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                list
        );
        listView.setAdapter(adapter);

        loadHistory(); // initial load

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent i = new Intent(this, DetailActivity.class);
            i.putExtra("id", idList.get(position));
            startActivity(i);
        });

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistory(); // refresh after update/delete
    }

    private void loadHistory() {
        list.clear();
        idList.clear();

        Cursor c = db.getAllBills();
        while (c.moveToNext()) {
            idList.add(c.getInt(0));
            list.add(c.getString(1) + " - RM " + String.format("%.2f", c.getDouble(5)));
        }

        adapter.notifyDataSetChanged();
    }
}
