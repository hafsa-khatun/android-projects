package com.example.tailormanagement;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tailormanagement.adapter.OrderAdapter;
import com.example.tailormanagement.database.DBHelper;
import com.example.tailormanagement.models.Customer;
import com.example.tailormanagement.models.Order;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class OrderActivity extends AppCompatActivity {

    private AutoCompleteTextView spinnerCustomer;
    private TextInputEditText etOrderDate, etDeliveryDate;
    private MaterialButton btnPlaceOrder;
    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private List<Order> orderList;
    private DBHelper dbHelper;
    private List<Customer> customerList;
    private int selectedCustomerId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DBHelper(this);
        
        spinnerCustomer = findViewById(R.id.spinnerCustomer);
        etOrderDate = findViewById(R.id.etOrderDate);
        etDeliveryDate = findViewById(R.id.etDeliveryDate);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        recyclerView = findViewById(R.id.recyclerOrders);

        orderList = new ArrayList<>();
        adapter = new OrderAdapter(this, orderList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        setupCustomerDropdown();
        loadOrders();

        etOrderDate.setOnClickListener(v -> showDatePicker(etOrderDate));
        etDeliveryDate.setOnClickListener(v -> showDatePicker(etDeliveryDate));

        btnPlaceOrder.setOnClickListener(v -> {
            if (selectedCustomerId == -1) {
                Toast.makeText(this, "Please select a customer", Toast.LENGTH_SHORT).show();
                return;
            }
            
            String orderDate = etOrderDate.getText().toString();
            String delivDate = etDeliveryDate.getText().toString();

            if (orderDate.isEmpty() || delivDate.isEmpty()) {
                Toast.makeText(this, "Please select dates", Toast.LENGTH_SHORT).show();
                return;
            }

            dbHelper.insertOrder(selectedCustomerId, orderDate, delivDate, "Pending");
            Toast.makeText(this, "Order Placed Successfully", Toast.LENGTH_SHORT).show();
            
            etOrderDate.setText("");
            etDeliveryDate.setText("");
            spinnerCustomer.setText("");
            selectedCustomerId = -1;
            
            loadOrders();
        });
    }

    private void setupCustomerDropdown() {
        customerList = dbHelper.getAllCustomers();
        List<String> customerNames = new ArrayList<>();
        for (Customer c : customerList) {
            customerNames.add(c.getName() + " (" + c.getPhone() + ")");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, customerNames);
        spinnerCustomer.setAdapter(adapter);

        spinnerCustomer.setOnItemClickListener((parent, view, position, id) -> {
            // Find the customer by searching names to avoid index mismatch
            String selectedName = parent.getItemAtPosition(position).toString();
            for (Customer c : customerList) {
                if ((c.getName() + " (" + c.getPhone() + ")").equals(selectedName)) {
                    selectedCustomerId = c.getId();
                    break;
                }
            }
        });
    }

    private void loadOrders() {
        orderList.clear();
        orderList.addAll(dbHelper.getAllOrders());
        adapter.notifyDataSetChanged();
    }

    private void showDatePicker(TextInputEditText editText) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            editText.setText(day + "/" + (month + 1) + "/" + year);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }
}
