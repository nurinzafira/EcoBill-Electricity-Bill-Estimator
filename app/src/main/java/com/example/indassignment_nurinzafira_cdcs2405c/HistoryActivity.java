
package com.example.indassignment_nurinzafira_cdcs2405c;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.content.Intent;
import android.widget.AdapterView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    DatabaseHelper databaseHelper;

    ArrayList<String> billList;
    ArrayList<Integer> billIds;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewBills = findViewById(R.id.listViewBills);

        databaseHelper = new DatabaseHelper(this);

        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listViewBills.setAdapter(adapter);

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {

            int selectedBillId = billIds.get(position);

            Intent intent = new Intent(
                    HistoryActivity.this,
                    DetailsActivity.class
            );

            intent.putExtra("BILL_ID", selectedBillId);

            startActivity(intent);
        });

        loadBillHistory();
    }

    // Load saved bills from SQLite

    private void loadBillHistory() {

        billList.clear();
        billIds.clear();

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor != null) {

            try {

                while (cursor.moveToNext()) {

                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow("id")
                    );

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow("month")
                    );

                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("final_cost")
                    );

                    String billInfo = String.format(
                            java.util.Locale.US,
                            "%s - RM %.2f",
                            month,
                            finalCost
                    );

                    billIds.add(id);
                    billList.add(billInfo);
                }

            } finally {
                cursor.close();
            }
        }

        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBillHistory();
    }

}
