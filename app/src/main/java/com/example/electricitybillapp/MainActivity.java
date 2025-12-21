package com.example.electricitybillapp;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText edtUnit;
    RadioGroup radioGroup;
    TextView txtResult;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        edtUnit = findViewById(R.id.edtUnit);
        radioGroup = findViewById(R.id.radioGroupRebate);
        txtResult = findViewById(R.id.txtResult);
        db = new DBHelper(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"January","February","March","April","May","June",
                        "July","August","September","October","November","December"}
        );
        spinnerMonth.setAdapter(adapter);

        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculate());
        findViewById(R.id.btnHistory).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.btnAbout).setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
    }

    private void calculate() {
        if (edtUnit.getText().toString().isEmpty()) {
            edtUnit.setError("Required");
            return;
        }

        int unit = Integer.parseInt(edtUnit.getText().toString());
        int checkedId = radioGroup.getCheckedRadioButtonId();

        if (checkedId == -1) {
            Toast.makeText(this, "Select rebate", Toast.LENGTH_SHORT).show();
            return;
        }

        int rebatePercent = Integer.parseInt(
                ((RadioButton)findViewById(checkedId))
                        .getText().toString().replace("%","")
        );

        double rebate = rebatePercent / 100.0;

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

        txtResult.setText(
                "Total: RM " + String.format("%.2f", total) +
                        "\nFinal: RM " + String.format("%.2f", finalCost)
        );

        db.insertBill(
                spinnerMonth.getSelectedItem().toString(),
                unit, total, rebate, finalCost
        );
    }
}
