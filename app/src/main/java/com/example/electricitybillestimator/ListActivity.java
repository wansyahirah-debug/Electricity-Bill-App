package com.example.electricitybillestimator;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;


public class ListActivity extends AppCompatActivity {

    ListView listView;
    DBHelper dbHelper;
    ArrayList<String> billList; // directly store strings
    ArrayAdapter<String> adapter;
    ArrayList<Integer> billIdList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_list);

        listView = findViewById(R.id.listViewBill);
        dbHelper = new DBHelper(this);

        loadBills();

        // Click item → open DetailActivity
        listView.setOnItemClickListener((parent, view, position, id) -> {
            int billId = billIdList.get(position); // get ID
            Intent intent = new Intent(ListActivity.this, DetailActivity.class);
            intent.putExtra("billId", billId);
            startActivity(intent);
        });
    }

    @SuppressLint("DefaultLocale")
    private void loadBills() {
        billList = new ArrayList<>();
        billIdList = new ArrayList<>();
        Cursor cursor = dbHelper.getAllBills();

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String month = cursor.getString(cursor.getColumnIndexOrThrow("month"));
                double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow("final_cost"));

                billList.add(month + "   RM " + String.format("%.2f", finalCost));
                billIdList.add(id);
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, billList);
        listView.setAdapter(adapter);
    }
}