package com.example.tailormanagement;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.btnCustomer).setOnClickListener(v ->
                startActivity(new Intent(this, CustomerActivity.class)));

        findViewById(R.id.btnOrder).setOnClickListener(v ->
                startActivity(new Intent(this, OrderActivity.class)));

        findViewById(R.id.btnPayment).setOnClickListener(v ->
                startActivity(new Intent(this, PaymentActivity.class)));

        findViewById(R.id.btnMeasurement).setOnClickListener(v ->
                startActivity(new Intent(this, MeasurementActivity.class)));
    }
}
