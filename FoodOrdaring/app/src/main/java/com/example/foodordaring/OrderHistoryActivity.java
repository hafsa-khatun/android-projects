package com.example.foodordaring;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foodordaring.database.DatabaseHelper;

public class OrderHistoryActivity extends AppCompatActivity {

    ListView listView;
    DatabaseHelper db;
    ImageView ivBackHistory;
    Button btnBackHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        listView = findViewById(R.id.listViewOrders);
        ivBackHistory = findViewById(R.id.ivBackHistory);
        btnBackHome = findViewById(R.id.btnBackHome);
        db = new DatabaseHelper(this);

        loadOrders();

        ivBackHistory.setOnClickListener(v -> finish());
        btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void loadOrders() {
        Cursor cursor = db.getOrders();
        int count = cursor.getCount();
        String[] orders = new String[count];
        int i = 0;

        if (cursor.moveToFirst()) {
            do {
                double total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
                String address = cursor.getString(cursor.getColumnIndexOrThrow("address"));
                String payment = cursor.getString(cursor.getColumnIndexOrThrow("payment_method"));
                // String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));

                orders[i++] = "Order Total: ৳" + total +
                        "\nDelivery to: " + address +
                        "\nPaid via: " + payment;
            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, orders);
        listView.setAdapter(adapter);
    }
}
