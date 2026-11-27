
package com.example.indassignment_nurinzafira_cdcs2405c;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // Declare UI components
    Spinner spinnerMonth;
    EditText etUnits;
    SeekBar seekBarRebate;
    TextView tvRebate;
    TextView tvTotalCharges;
    TextView tvFinalCost;
    Button btnCalculate;
    Button btnSave;
    Button btnHistory;
    Button btnAbout;

    DatabaseHelper databaseHelper;

    // Store calculation results for future database use
    double lastTotalCharges = 0;
    double lastFinalCost = 0;
    boolean hasCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect Java with XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        databaseHelper = new DatabaseHelper(this);

        // Rebate slider
        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        tvRebate.setText(progress + "%");
                        hasCalculated = false;
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Calculate button
        btnCalculate.setOnClickListener(v -> calculateBill());

        // Save button
        btnSave.setOnClickListener(v -> saveBill());

        // History button
        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );
            startActivity(intent);
        });

        // About button
        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );
            startActivity(intent);
        });
    }

    // Calculate electricity bill
    private void calculateBill() {

        String unitsText = etUnits.getText().toString().trim();

        // Validate empty input
        if (unitsText.isEmpty()) {
            etUnits.setError("Please enter electricity usage");
            etUnits.requestFocus();
            hasCalculated = false;
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number");
            etUnits.requestFocus();
            hasCalculated = false;
            return;
        }

        // Validate electricity usage
        if (units < 1 || units > 1000) {
            etUnits.setError("Usage must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            hasCalculated = false;
            return;
        }

        // Get selected rebate percentage
        int rebate = seekBarRebate.getProgress();

        // Calculate total charges
        double totalCharges = calculateCharges(units);

        // Calculate final cost after rebate
        double finalCost = totalCharges -
                (totalCharges * rebate / 100.0);

        // Store results
        lastTotalCharges = totalCharges;
        lastFinalCost = finalCost;
        hasCalculated = true;

        // Display results
        tvTotalCharges.setText(
                String.format(Locale.US,
                        "Total Charges: RM %.2f", totalCharges)
        );

        tvFinalCost.setText(
                String.format(Locale.US,
                        "Final Cost: RM %.2f", finalCost)
        );

        Toast.makeText(this,
                "Bill calculated successfully!",
                Toast.LENGTH_SHORT).show();
    }

    // Progressive block-based electricity calculation
    private double calculateCharges(int units) {

        double total = 0;

        // First 200 kWh
        if (units <= 200) {
            total = units * 0.218;
        }

        // Next 100 kWh
        else if (units <= 300) {
            total = (200 * 0.218)
                    + ((units - 200) * 0.334);
        }

        // Next 300 kWh
        else if (units <= 600) {
            total = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);
        }

        // Above 600 kWh
        else {
            total = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        return total;
    }

    // Save bill into SQLite database
    private void saveBill() {

        // Validate input before calculating
        String unitsText = etUnits.getText().toString().trim();

        if (unitsText.isEmpty()) {
            etUnits.setError("Please enter electricity usage");
            etUnits.requestFocus();
            hasCalculated = false;
            return;
        }

        // Calculate again to ensure the latest inputs are used
        hasCalculated = false;
        calculateBill();

        // Stop saving if calculation is unsuccessful
        if (!hasCalculated) {
            return;
        }

        // Get selected month
        String month = spinnerMonth.getSelectedItem().toString();

        // Get electricity usage
        int units = Integer.parseInt(unitsText);

        // Get rebate percentage
        int rebate = seekBarRebate.getProgress();

        // Insert record into database
        boolean inserted = databaseHelper.insertBill(
                month,
                units,
                lastTotalCharges,
                rebate,
                lastFinalCost
        );

        if (inserted) {
            Toast.makeText(this,
                    "Bill saved successfully!",
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this,
                    "Failed to save bill!",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
