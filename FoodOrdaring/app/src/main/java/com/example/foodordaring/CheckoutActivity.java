package com.example.foodordaring;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foodordaring.database.DatabaseHelper;

public class CheckoutActivity extends AppCompatActivity {

    EditText etAddress;
    RadioGroup rgPayment;
    Button btnPlaceOrder;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        etAddress = findViewById(R.id.etAddress);
        rgPayment = findViewById(R.id.rgPayment);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        db = new DatabaseHelper(this);

        btnPlaceOrder.setOnClickListener(v -> {
            String address = etAddress.getText().toString().trim();

            int selectedId = rgPayment.getCheckedRadioButtonId();
            if (selectedId == -1 || address.isEmpty()) {
                Toast.makeText(this, "Please enter address and select payment method", Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton rb = findViewById(selectedId);
            String paymentMethod = rb.getText().toString();

            double total = db.getCartTotal();
            boolean success = db.insertOrder(total, address, paymentMethod);

            if (success) {
                db.clearCart();
                Toast.makeText(this, "Order Placed Successfully!", Toast.LENGTH_LONG).show();

                startActivity(new Intent(this, OrderHistoryActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Order Failed!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
