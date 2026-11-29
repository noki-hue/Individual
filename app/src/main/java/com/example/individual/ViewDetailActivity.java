package com.example.individual;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ViewDetailActivity extends AppCompatActivity {

    protected Cursor cursor;
    DataHelper dbHelper;
    Spinner spinnerMonth;
    EditText etUnit;
    SeekBar seekBarRebate;
    TextView tvRebateLabel, tvTotal, tvFinal;
    Button btnUpdate, btnBack;
    int recordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_detail);

        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerDetailMonth);
        etUnit = findViewById(R.id.etDetailUnit);
        seekBarRebate = findViewById(R.id.seekBarDetailRebate);
        tvRebateLabel = findViewById(R.id.tvDetailRebateLabel);
        tvTotal = findViewById(R.id.tvDetailTotal);
        tvFinal = findViewById(R.id.tvDetailFinal);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnBack = findViewById(R.id.buttonBack);

        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(adapter);

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebateLabel.setText("Rebate: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        recordId = getIntent().getIntExtra("id", 0);

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        cursor = db.rawQuery("SELECT * FROM bill WHERE id = " + recordId, null);

        if (cursor.moveToFirst()) {
            String savedMonth = cursor.getString(1);
            int spinnerPos = adapter.getPosition(savedMonth);
            spinnerMonth.setSelection(spinnerPos);

            etUnit.setText(String.valueOf(cursor.getDouble(2)));
            int savedRebate = (int) cursor.getDouble(3);
            seekBarRebate.setProgress(savedRebate);
            tvRebateLabel.setText("Rebate: " + savedRebate + "%");

            tvTotal.setText(String.format("Total Charges: RM %.2f", cursor.getDouble(4)));
            tvFinal.setText(String.format("Final Cost: RM %.2f", cursor.getDouble(5)));
        }
        cursor.close();

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnBack.setOnClickListener(v -> finish());
    }

    private void updateRecord() {
        String unitInput = etUnit.getText().toString().trim();
        if (TextUtils.isEmpty(unitInput)) {
            etUnit.setError("Please enter electricity unit!");
            return;
        }

        double unit = Double.parseDouble(unitInput);
        if (unit < 1 || unit > 1000) {
            etUnit.setError("Units must be between 1 and 1000 kWh!");
            return;
        }

        double totalCharges;
        if (unit <= 200) {
            totalCharges = unit * 0.218;
        } else if (unit <= 300) {
            totalCharges = (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            totalCharges = (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        } else {
            totalCharges = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);
        }

        int rebate = seekBarRebate.getProgress();
        double finalCost = totalCharges - (totalCharges * (rebate / 100.0));
        String month = spinnerMonth.getSelectedItem().toString();

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("UPDATE bill SET month = '" + month + "', unit = " + unit +
                ", rebate = " + rebate + ", total_charge = " + totalCharges +
                ", final_cost = " + finalCost + " WHERE id = " + recordId);

        tvTotal.setText(String.format("Total Charges: RM %.2f", totalCharges));
        tvFinal.setText(String.format("Final Cost: RM %.2f", finalCost));
        Toast.makeText(getApplicationContext(), "Record Updated Successfully", Toast.LENGTH_SHORT).show();
    }
}