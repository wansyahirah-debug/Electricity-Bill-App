package com.example.electricitybillestimator;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;


public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText edtUnit;
    SeekBar seekRebate;
    TextView txtRebateValue, txtResult;
    Button btnCalculate, btnViewList, btnAbout;
    DBHelper dbHelper;


    int rebatePercent = 0;


    @SuppressLint({"MissingInflatedId", "SetTextI18n", "DefaultLocale"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        edtUnit = findViewById(R.id.edtUnit);
        seekRebate = findViewById(R.id.seekRebate);
        txtRebateValue = findViewById(R.id.txtRebateValue);
        txtResult = findViewById(R.id.txtResult);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnViewList = findViewById(R.id.btnViewList);
        btnAbout = findViewById(R.id.btnAbout);

        dbHelper = new DBHelper(this);

        // Month list
        String[] months = {
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                months
        );

        spinnerMonth.setAdapter(adapter);

        // Rebate SeekBar
        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebatePercent = progress;
                txtRebateValue.setText(progress + " %");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Calculate button & save button
        btnCalculate.setOnClickListener(view -> {

            String unitText = edtUnit.getText().toString();

            // Validation
            if (unitText.isEmpty()) {
                edtUnit.setError("Please enter electricity unit");
                return;
            }

            int unit = Integer.parseInt(unitText);

            if (unit < 1 || unit > 1000) {
                edtUnit.setError("Unit must be between 1 and 1000");
                return;
            }

            String month = spinnerMonth.getSelectedItem().toString();

            double totalCharge = calculateTotal(unit);
            double finalCost = totalCharge - (totalCharge * rebatePercent / 100);

            // Display result
            txtResult.setText(
                    "Month: " + month +
                            "\nUnit Used: " + unit + " kWh" +
                            "\nTotal Charges: RM " + String.format("%.2f", totalCharge) +
                            "\nRebate: " + rebatePercent + "%" +
                            "\nFinal Cost: RM " + String.format("%.2f", finalCost)
            );

            // Save to SQLite
            boolean inserted = dbHelper.insertBill(month, unit, totalCharge, rebatePercent, finalCost);
            if (inserted) {
                Toast.makeText(MainActivity.this, "Saved successfully!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "Error saving record!", Toast.LENGTH_SHORT).show();
            }
        });

    // View List button
        btnViewList.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ListActivity.class))
        );
        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AboutActivity.class))
        );
}
        // Electricity bill calculation (BLOCK RATE)
    private double calculateTotal(int unit) {
        double total;

        if (unit <= 200) {
            total = unit * 0.218;
        } else if (unit <= 300) {
            total = (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            total = (200 * 0.218) + (100 * 0.334)
                    + ((unit - 300) * 0.516);
        } else {
            total = (200 * 0.218) + (100 * 0.334)
                    + (300 * 0.516)
                    + ((unit - 600) * 0.546);
        }
        return total;

    }
}
