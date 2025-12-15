package com.example.electricitybillapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText edtUnit;
    RadioGroup radioGroupRebate;
    TextView txtTotal, txtFinal;
    Button btnCalculate, btnViewHistory, btnAbout;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        edtUnit = findViewById(R.id.edtUnit);
        radioGroupRebate = findViewById(R.id.radioGroupRebate);
        txtTotal = findViewById(R.id.txtTotal);
        txtFinal = findViewById(R.id.txtFinal);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        btnAbout = findViewById(R.id.btnAbout);

        db = new DBHelper(this);

        String[] months = {"Jan","Feb","Mar","Apr","May","Jun",
                "Jul","Aug","Sep","Oct","Nov","Dec"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                months
        );
        spinnerMonth.setAdapter(adapter);

        btnCalculate.setOnClickListener(v -> calculate());

        btnViewHistory.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
    }

    private void calculate() {

        if (edtUnit.getText().toString().isEmpty()) {
            edtUnit.setError("Please enter unit used");
            return;
        }

        int unit = Integer.parseInt(edtUnit.getText().toString());

        // Calculate raw total
        double rawTotal = calculateCharge(unit);

        // ✅ MATCH PDF: round DOWN to whole RM
        double total = Math.floor(rawTotal);

        double rebate = 0;
        int selected = radioGroupRebate.getCheckedRadioButtonId();

        if (selected == R.id.r1) rebate = 0.01;
        else if (selected == R.id.r3) rebate = 0.03;
        else if (selected == R.id.r5) rebate = 0.05;

        double finalCost = total - (total * rebate);
        String month = spinnerMonth.getSelectedItem().toString();

        txtTotal.setText("Total Charges: RM " + String.format("%.2f", total));
        txtFinal.setText("Final Cost: RM " + String.format("%.2f", finalCost));

        db.insertBill(month, unit, total, rebate, finalCost);
        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
    }

    private double calculateCharge(int unit) {

        double total;

        if (unit <= 200) {
            total = unit * 0.218;
        } else if (unit <= 300) {
            total = (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            total = (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        } else {
            total = (200 * 0.218) + (100 * 0.334)
                    + (300 * 0.516) + ((unit - 600) * 0.546);
        }

        return total;
    }
}
