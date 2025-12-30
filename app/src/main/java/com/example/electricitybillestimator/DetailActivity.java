package com.example.electricitybillestimator;

import android.annotation.SuppressLint;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    EditText edtMonth, edtUnit, edtTotal, edtRebate, edtFinalCost;
    Button btnUpdate, btnDelete;
    DBHelper dbHelper;
    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);

        edtMonth = findViewById(R.id.edtMonth);
        edtUnit = findViewById(R.id.edtUnit);
        edtTotal = findViewById(R.id.edtTotal);
        edtRebate = findViewById(R.id.edtRebate);
        edtFinalCost = findViewById(R.id.edtFinalCost);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        dbHelper = new DBHelper(this);

        // Get billId from Intent
        billId = getIntent().getIntExtra("billId", -1);
        if(billId != -1) loadBill(billId);

        btnUpdate.setOnClickListener(v -> updateBill());
        btnDelete.setOnClickListener(v -> deleteBill());
    }

    @SuppressLint("DefaultLocale")
    private void loadBill(int id){
        Cursor cursor = dbHelper.getBillById(id);
        if(cursor.moveToFirst()){
            String month = cursor.getString(cursor.getColumnIndexOrThrow("month"));
            int unit = cursor.getInt(cursor.getColumnIndexOrThrow("unit"));
            double total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
            int rebate = cursor.getInt(cursor.getColumnIndexOrThrow("rebate"));
            double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow("final_cost"));

            edtMonth.setText(month);
            edtUnit.setText(String.valueOf(unit));
            edtTotal.setText(String.format("%.2f", total));
            edtRebate.setText(String.valueOf(rebate));
            edtFinalCost.setText(String.format("%.2f", finalCost));
        }
        cursor.close();
    }

    @SuppressLint("DefaultLocale")
    private void updateBill(){
        String month = edtMonth.getText().toString();
        int unit = Integer.parseInt(edtUnit.getText().toString());
        int rebate = Integer.parseInt(edtRebate.getText().toString());
        double total = calculateTotal(unit);
        double finalCost = total - (total * rebate / 100);

        boolean updated = dbHelper.updateBill(billId, month, unit, total, rebate, finalCost);
        if(updated){
            Toast.makeText(this,"Updated successfully!", Toast.LENGTH_SHORT).show();
            edtTotal.setText(String.format("%.2f", total));
            edtFinalCost.setText(String.format("%.2f", finalCost));
        } else {
            Toast.makeText(this,"Update failed!",Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteBill(){
        boolean deleted = dbHelper.deleteBill(billId);
        if(deleted){
            Toast.makeText(this,"Deleted successfully!",Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this,"Delete failed!",Toast.LENGTH_SHORT).show();
        }
    }

    private double calculateTotal(int unit){
        double total;
        if(unit<=200) total=unit*0.218;
        else if(unit<=300) total=200*0.218 + (unit-200)*0.334;
        else if(unit<=600) total=200*0.218 + 100*0.334 + (unit-300)*0.516;
        else total=200*0.218 + 100*0.334 + 300*0.516 + (unit-600)*0.546;
        return total;
    }

}