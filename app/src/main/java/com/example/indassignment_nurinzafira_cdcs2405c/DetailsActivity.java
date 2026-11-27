
package com.example.indassignment_nurinzafira_cdcs2405c;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.content.DialogInterface;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailsActivity extends AppCompatActivity {

    Spinner spinnerDetailMonth;
    EditText etDetailUnits;
    SeekBar seekDetailRebate;

    TextView tvDetailRebate;
    TextView tvDetailTotal;
    TextView tvDetailFinal;

    Button btnUpdateBill;
    Button btnDeleteBill;

    DatabaseHelper databaseHelper;

    int billId;
    double totalCharges;
    double finalCost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        // Connect XML components
        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        etDetailUnits = findViewById(R.id.etDetailUnits);
        seekDetailRebate = findViewById(R.id.seekDetailRebate);

        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);

        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);

        databaseHelper = new DatabaseHelper(this);

        // Receive selected bill ID
        billId = getIntent().getIntExtra("BILL_ID", -1);

        if (billId == -1) {
            Toast.makeText(this, "Bill not found",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load selected bill
        loadBillDetails();

        // Rebate slider
        seekDetailRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress,
                            boolean fromUser) {

                        tvDetailRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Update button
        btnUpdateBill.setOnClickListener(v -> updateBill());

        // Delete button
        btnDeleteBill.setOnClickListener(v -> confirmDelete());
    }

    // Retrieve selected bill from SQLite
    private void loadBillDetails() {

        Cursor cursor = databaseHelper.getBillById(billId);

        if (cursor != null) {

            try {

                if (cursor.moveToFirst()) {

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow("month")
                    );

                    int units = cursor.getInt(
                            cursor.getColumnIndexOrThrow("units")
                    );

                    totalCharges = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("total_charges")
                    );

                    int rebate = cursor.getInt(
                            cursor.getColumnIndexOrThrow("rebate")
                    );

                    finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("final_cost")
                    );

                    // Display saved information
                    int position = ((android.widget.ArrayAdapter<String>)
                            spinnerDetailMonth.getAdapter())
                            .getPosition(month);

                    if (position >= 0) {
                        spinnerDetailMonth.setSelection(position);
                    }

                    etDetailUnits.setText(String.valueOf(units));

                    seekDetailRebate.setProgress(rebate);
                    tvDetailRebate.setText(rebate + "%");

                    displayResults();
                } else {
                    Toast.makeText(this, "Bill not found",
                            Toast.LENGTH_SHORT).show();
                    finish();
                }

            } finally {
                cursor.close();
            }
        }
    }

    // Calculate electricity charges
    private double calculateCharges(int units) {

        double total;

        if (units <= 200) {
            total = units * 0.218;
        } else if (units <= 300) {
            total = (200 * 0.218)
                    + ((units - 200) * 0.334);
        } else if (units <= 600) {
            total = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);
        } else {
            total = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        return total;
    }

    // Display bill results
    private void displayResults() {

        tvDetailTotal.setText(
                String.format(Locale.US,
                        "Total Charges: RM %.2f", totalCharges)
        );

        tvDetailFinal.setText(
                String.format(Locale.US,
                        "Final Cost: RM %.2f", finalCost)
        );
    }

    // Update selected bill
    private void updateBill() {

        String unitsText = etDetailUnits.getText().toString().trim();

        if (unitsText.isEmpty()) {
            etDetailUnits.setError("Please enter electricity usage");
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            etDetailUnits.setError("Invalid electricity usage");
            return;
        }

        if (units < 1 || units > 1000) {
            etDetailUnits.setError(
                    "Usage must be between 1 and 1000 kWh"
            );
            return;
        }

        String month = spinnerDetailMonth.getSelectedItem().toString();

        int rebate = seekDetailRebate.getProgress();

        totalCharges = calculateCharges(units);

        finalCost = totalCharges -
                (totalCharges * rebate / 100.0);

        boolean updated = databaseHelper.updateBill(
                billId,
                month,
                units,
                totalCharges,
                rebate,
                finalCost
        );

        if (updated) {

            displayResults();

            Toast.makeText(this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT).show();

            finish();

        } else {

            Toast.makeText(this,
                    "Failed to update bill!",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Confirm before deleting
    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill?")
                .setPositiveButton("Delete",
                        (dialog, which) -> deleteBill())
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Delete selected bill
    private void deleteBill() {

        boolean deleted = databaseHelper.deleteBill(billId);

        if (deleted) {

            Toast.makeText(this,
                    "Bill deleted successfully!",
                    Toast.LENGTH_SHORT).show();

            finish();

        } else {

            Toast.makeText(this,
                    "Failed to delete bill!",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
