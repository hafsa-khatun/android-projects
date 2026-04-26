package com.example.tailormanagement.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tailormanagement.R;
import com.example.tailormanagement.adapter.CustomerAdapter;
import com.example.tailormanagement.database.DBHelper;
import com.example.tailormanagement.models.Customer;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class CustomerActivity extends AppCompatActivity {

    private TextInputEditText etName, etPhone, etAddress;
    private MaterialButton btnAddCustomer;
    private RecyclerView recyclerView;
    private CustomerAdapter adapter;
    private List<Customer> customerList;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        etName = findViewById(R.id.etCustName);
        etPhone = findViewById(R.id.etCustPhone);
        etAddress = findViewById(R.id.etCustAddress);
        btnAddCustomer = findViewById(R.id.btnAddCustomer);
        recyclerView = findViewById(R.id.recyclerCustomer);

        dbHelper = new DBHelper(this);
        customerList = new ArrayList<>();
        
        adapter = new CustomerAdapter(this, customerList);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadCustomers();

        btnAddCustomer.setOnClickListener(v -> addCustomer());
    }

    private void addCustomer() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone) || TextUtils.isEmpty(address)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        dbHelper.insertCustomer(name, phone, address);
        Toast.makeText(this, "Customer Added", Toast.LENGTH_SHORT).show();

        etName.setText("");
        etPhone.setText("");
        etAddress.setText("");

        loadCustomers();
    }

    private void loadCustomers() {
        customerList.clear();
        customerList.addAll(dbHelper.getAllCustomers());
        adapter.notifyDataSetChanged();
    }
}
