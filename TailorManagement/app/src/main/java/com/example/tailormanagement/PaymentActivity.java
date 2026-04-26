package com.example.tailormanagement;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tailormanagement.adapter.PaymentAdapter;
import com.example.tailormanagement.database.DBHelper;
import com.example.tailormanagement.models.Payment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;

public class PaymentActivity extends AppCompatActivity {

    private TextInputEditText etOrderId, etTotalAmount, etPaidAmount;
    private MaterialButton btnSubmitPayment;
    private RecyclerView recyclerView;
    private PaymentAdapter adapter;
    private List<Payment> paymentList;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DBHelper(this);

        etOrderId = findViewById(R.id.etOrderId);
        etTotalAmount = findViewById(R.id.etTotalAmount);
        etPaidAmount = findViewById(R.id.etPaidAmount);
        btnSubmitPayment = findViewById(R.id.btnSubmitPayment);
        recyclerView = findViewById(R.id.recyclerPayments);

        paymentList = new ArrayList<>();
        adapter = new PaymentAdapter(this, paymentList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        if (getIntent().hasExtra("ORDER_ID")) {
            int orderId = getIntent().getIntExtra("ORDER_ID", -1);
            etOrderId.setText(String.valueOf(orderId));
            etOrderId.setEnabled(false);
        }

        loadPayments();

        btnSubmitPayment.setOnClickListener(v -> {
            processPayment();
        });
    }

    private void loadPayments() {
        paymentList.clear();
        paymentList.addAll(dbHelper.getAllPayments());
        adapter.notifyDataSetChanged();
    }

    private void processPayment() {
        String orderIdStr = etOrderId.getText().toString().trim();
        String totalStr = etTotalAmount.getText().toString().trim();
        String paidStr = etPaidAmount.getText().toString().trim();

        if (TextUtils.isEmpty(orderIdStr) || TextUtils.isEmpty(totalStr) || TextUtils.isEmpty(paidStr)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int orderId = Integer.parseInt(orderIdStr);
            double total = Double.parseDouble(totalStr);
            double paid = Double.parseDouble(paidStr);
            double due = total - paid;
            String status = (due <= 0) ? "Paid" : "Partial";

            long id = dbHelper.insertPayment(orderId, total, paid, due, status);

            if (id > 0) {
                updateOrderTableStatus(orderId, status);
                Toast.makeText(this, "Payment Successful!", Toast.LENGTH_SHORT).show();
                
                etTotalAmount.setText("");
                etPaidAmount.setText("");
                loadPayments();
            } else {
                Toast.makeText(this, "Error saving payment", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid numbers entered", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateOrderTableStatus(int orderId, String status) {
        dbHelper.getWritableDatabase().execSQL(
            "UPDATE orders SET status = ? WHERE id = ?", 
            new Object[]{status, orderId}
        );
    }
}
