package com.example.tailormanagement;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.tailormanagement.database.DBHelper;
import com.example.tailormanagement.models.Customer;
import com.example.tailormanagement.models.Measurement;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.List;

public class MeasurementActivity extends AppCompatActivity {

    private AutoCompleteTextView spinnerCustomer;
    private TextInputEditText etChest, etLength, etSleeve, etWaist;
    private MaterialButton btnSave;
    private DBHelper dbHelper;
    private List<Customer> customerList;
    private Customer selectedCustomer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_measurement);

        dbHelper = new DBHelper(this);

        spinnerCustomer = findViewById(R.id.spinnerCustomer);
        etChest = findViewById(R.id.etChest);
        etLength = findViewById(R.id.etLength);
        etSleeve = findViewById(R.id.etSleeve);
        etWaist = findViewById(R.id.etWaist);
        btnSave = findViewById(R.id.btnSaveMeasurement);

        loadCustomers();

        spinnerCustomer.setOnItemClickListener((parent, view, position, id) -> {
            selectedCustomer = (Customer) parent.getItemAtPosition(position);
            loadMeasurementForCustomer(selectedCustomer.getId());
        });

        btnSave.setOnClickListener(v -> saveMeasurement());
    }

    private void loadCustomers() {
        customerList = dbHelper.getAllCustomers();
        ArrayAdapter<Customer> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, customerList);
        spinnerCustomer.setAdapter(adapter);
    }

    private void loadMeasurementForCustomer(int customerId) {
        Measurement m = dbHelper.getMeasurementByCustomerId(customerId);
        if (m != null) {
            etChest.setText(String.valueOf(m.getChest()));
            etLength.setText(String.valueOf(m.getLength()));
            etSleeve.setText(String.valueOf(m.getSleeve()));
            etWaist.setText(String.valueOf(m.getWaist()));
            Toast.makeText(this, "Existing measurement loaded", Toast.LENGTH_SHORT).show();
        } else {
            clearFields();
        }
    }

    private void clearFields() {
        etChest.setText("");
        etLength.setText("");
        etSleeve.setText("");
        etWaist.setText("");
    }

    private void saveMeasurement() {
        if (selectedCustomer == null) {
            Toast.makeText(this, "Please select a customer first", Toast.LENGTH_SHORT).show();
            return;
        }

        String chestStr = etChest.getText().toString();
        String lengthStr = etLength.getText().toString();
        String sleeveStr = etSleeve.getText().toString();
        String waistStr = etWaist.getText().toString();

        if (TextUtils.isEmpty(chestStr) || TextUtils.isEmpty(lengthStr) || 
            TextUtils.isEmpty(sleeveStr) || TextUtils.isEmpty(waistStr)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double chest = Double.parseDouble(chestStr);
            double length = Double.parseDouble(lengthStr);
            double sleeve = Double.parseDouble(sleeveStr);
            double waist = Double.parseDouble(waistStr);

            long result = dbHelper.saveOrUpdateMeasurement(selectedCustomer.getId(), chest, length, sleeve, waist);
            if (result != -1) {
                Toast.makeText(this, "Measurement saved successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error saving measurement", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
        }
    }
}
