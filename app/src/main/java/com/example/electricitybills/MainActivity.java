package com.example.electricitybills;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekBarRebate;
    private TextView tvRebateValue;
    private Button btnCalculate;
    private LinearLayout layoutResult;
    private TextView tvBreakdown;
    private TextView tvTotalCharges;
    private TextView tvFinalCost;
    private Button btnSave;

    private double lastTotalCharges = 0;
    private double lastFinalCost = 0;
    private DatabaseHelper dbHelper;

    private final String[] MONTHS = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle(R.string.app_name);

        dbHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        btnCalculate = findViewById(R.id.btnCalculate);
        layoutResult = findViewById(R.id.layoutResult);
        tvBreakdown = findViewById(R.id.tvBreakdown);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnSave = findViewById(R.id.btnSave);

        // Month spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, MONTHS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        // Rebate seekbar (0-5)
        seekBarRebate.setMax(5);
        seekBarRebate.setProgress(0);
        tvRebateValue.setText("0%");
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebateValue.setText(progress + "%");
            }
            public void onStartTrackingTouch(SeekBar seekBar) {}
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnCalculate.setOnClickListener(v -> calculate());
        btnSave.setOnClickListener(v -> saveRecord());

        // Handle "Edit" intent from DetailActivity
        if (getIntent().hasExtra("edit_month")) {
            prefillFromIntent(getIntent());
        }
    }

    private void prefillFromIntent(Intent intent) {
        String month = intent.getStringExtra("edit_month");
        double units = intent.getDoubleExtra("edit_units", 0);
        double rebate = intent.getDoubleExtra("edit_rebate", 0);

        for (int i = 0; i < MONTHS.length; i++) {
            if (MONTHS[i].equals(month)) { spinnerMonth.setSelection(i); break; }
        }
        etUnits.setText(String.valueOf((int) units));
        seekBarRebate.setProgress((int) rebate);
        tvRebateValue.setText((int) rebate + "%");
    }

    private void calculate() {
        String unitsStr = etUnits.getText().toString().trim();

        if (unitsStr.isEmpty()) {
            etUnits.setError("Please enter units used");
            return;
        }

        double units;
        try {
            units = Double.parseDouble(unitsStr);
        } catch (NumberFormatException e) {
            etUnits.setError("Invalid number");
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000");
            return;
        }

        int rebatePercent = seekBarRebate.getProgress();
        lastTotalCharges = BillCalculator.calculateTotalCharges(units);
        lastFinalCost = BillCalculator.calculateFinalCost(lastTotalCharges, rebatePercent);

        // Show result section
        layoutResult.setVisibility(View.VISIBLE);
        tvBreakdown.setText(BillCalculator.getBreakdown(units));
        tvTotalCharges.setText(String.format("RM %.2f", lastTotalCharges));
        tvFinalCost.setText(String.format("RM %.2f", lastFinalCost));

        btnSave.setVisibility(View.VISIBLE);
    }

    private void saveRecord() {
        String month = spinnerMonth.getSelectedItem().toString();
        String unitsStr = etUnits.getText().toString().trim();
        int rebatePercent = seekBarRebate.getProgress();

        if (unitsStr.isEmpty()) {
            Toast.makeText(this, "Please calculate first", Toast.LENGTH_SHORT).show();
            return;
        }

        double units = Double.parseDouble(unitsStr);
        BillRecord record = new BillRecord(month, units, rebatePercent,
                lastTotalCharges, lastFinalCost);
        long result = dbHelper.upsertBill(record);

        if (result >= 0) {
            Toast.makeText(this, "Saved! (" + month + ")", Toast.LENGTH_SHORT).show();
            btnSave.setText("✓ Saved");
        } else {
            Toast.makeText(this, "Error saving record", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        findViewById(R.id.btnGoRecords).setOnClickListener(v ->
                startActivity(new Intent(this, RecordsActivity.class)));

        findViewById(R.id.btnGoAbout).setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
        return false;
    }

}
