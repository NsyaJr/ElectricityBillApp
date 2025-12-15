package com.example.electricitybillapp;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    TextView txtMonth, txtUnit, txtTotal, txtRebate, txtFinal;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        txtMonth = findViewById(R.id.txtMonth);
        txtUnit = findViewById(R.id.txtUnit);
        txtTotal = findViewById(R.id.txtTotal);
        txtRebate = findViewById(R.id.txtRebate);
        txtFinal = findViewById(R.id.txtFinal);

        db = new DBHelper(this);

        int id = getIntent().getIntExtra("id", -1);

        Cursor c = db.getBillById(id);
        if (c.moveToFirst()) {

            txtMonth.setText("Month: " + c.getString(1));
            txtUnit.setText("Unit Used: " + c.getInt(2) + " kWh");
            txtTotal.setText("Total Charges: RM " + String.format("%.2f", c.getDouble(3)));
            txtRebate.setText("Rebate: " + (int)(c.getDouble(4) * 100) + "%");
            txtFinal.setText("Final Cost: RM " + String.format("%.2f", c.getDouble(5)));
        }
    }
}
