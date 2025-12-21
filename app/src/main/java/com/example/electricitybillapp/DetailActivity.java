package com.example.electricitybillapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    TextView txtMonth, txtTotal, txtRebate, txtFinal;
    EditText edtUnit;
    Button btnUpdate, btnDelete, btnBack;
    RadioGroup radioGroupRebate;
    DBHelper db;
    int billId;
    double rebate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        txtMonth = findViewById(R.id.txtMonth);
        txtTotal = findViewById(R.id.txtTotal);
        txtRebate = findViewById(R.id.txtRebate);
        txtFinal = findViewById(R.id.txtFinal);
        edtUnit = findViewById(R.id.edtUnit);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);
        radioGroupRebate = findViewById(R.id.radioGroupRebate);

        db = new DBHelper(this);
        billId = getIntent().getIntExtra("id", -1);

        loadData();

        btnUpdate.setOnClickListener(v -> updateData());

        btnDelete.setOnClickListener(v -> {
            db.deleteBill(billId);
            startActivity(new Intent(this, HistoryActivity.class));
            finish();
        });

        btnBack.setOnClickListener(v -> {
            startActivity(new Intent(this, HistoryActivity.class));
            finish();
        });
    }

    private void loadData() {
        Cursor c = db.getBillById(billId);
        if (c.moveToFirst()) {
            txtMonth.setText("Month: " + c.getString(1));
            edtUnit.setText(String.valueOf(c.getInt(2)));
            rebate = c.getDouble(4);

            txtTotal.setText("Total Charges: RM " + String.format("%.2f", c.getDouble(3)));
            txtRebate.setText("Rebate: " + (int)(rebate * 100) + "%");
            txtFinal.setText("Final Cost: RM " + String.format("%.2f", c.getDouble(5)));

            int rebatePercent = (int)(rebate * 100);
            if (rebatePercent == 1) radioGroupRebate.check(R.id.rb1);
            else if (rebatePercent == 3) radioGroupRebate.check(R.id.rb3);
            else if (rebatePercent == 5) radioGroupRebate.check(R.id.rb5);
        }
    }

    private void updateData() {
        int unit = Integer.parseInt(edtUnit.getText().toString());

        int checkedId = radioGroupRebate.getCheckedRadioButtonId();
        if (checkedId == -1) {
            Toast.makeText(this, "Select rebate", Toast.LENGTH_SHORT).show();
            return;
        }

        int rebatePercent = Integer.parseInt(
                ((RadioButton) findViewById(checkedId))
                        .getText().toString().replace("%", "")
        );
        rebate = rebatePercent / 100.0;

        double rawTotal;
        if (unit <= 200)
            rawTotal = unit * 0.218;
        else if (unit <= 300)
            rawTotal = (200 * 0.218) + ((unit - 200) * 0.334);
        else if (unit <= 600)
            rawTotal = (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        else
            rawTotal = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);

        double total = Math.floor(rawTotal);
        double finalCost = total - (total * rebate);

        db.updateBill(billId, unit, total, rebate, finalCost);
        loadData();
        Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
    }
}
