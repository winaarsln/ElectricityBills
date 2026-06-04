package com.example.electricitybills;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class DetailActivity extends AppCompatActivity {

    private TextView tvMonth, tvUnits, tvRebate, tvTotalCharges, tvFinalCost, tvBreakdown;
    private Button btnEdit, btnDelete;
    private DatabaseHelper dbHelper;
    private int recordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Record Detail");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        recordId = getIntent().getIntExtra("record_id", -1);

        tvMonth        = findViewById(R.id.tvDetailMonth);
        tvUnits        = findViewById(R.id.tvDetailUnits);
        tvRebate       = findViewById(R.id.tvDetailRebate);
        tvTotalCharges = findViewById(R.id.tvDetailTotal);
        tvFinalCost    = findViewById(R.id.tvDetailFinal);
        tvBreakdown    = findViewById(R.id.tvDetailBreakdown);
        btnEdit        = findViewById(R.id.btnEdit);
        btnDelete      = findViewById(R.id.btnDelete);

        loadRecord();

        btnEdit.setOnClickListener(v -> editRecord());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadRecord() {
        BillRecord r = dbHelper.getBillById(recordId);
        if (r == null) { finish(); return; }

        tvMonth.setText(r.month);
        tvUnits.setText(r.units + " kWh");
        tvRebate.setText((int) r.rebate + "%");
        tvTotalCharges.setText(String.format("RM %.2f", r.totalCharges));
        tvFinalCost.setText(String.format("RM %.2f", r.finalCost));
        tvBreakdown.setText(BillCalculator.getBreakdown(r.units));
    }

    private void editRecord() {
        BillRecord r = dbHelper.getBillById(recordId);
        if (r == null) return;
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("edit_month", r.month);
        intent.putExtra("edit_units", r.units);
        intent.putExtra("edit_rebate", r.rebate);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteBill(recordId);
                    Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}



