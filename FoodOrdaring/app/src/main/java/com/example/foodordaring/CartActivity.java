package com.example.foodordaring;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodordaring.adapters.CartAdapter;
import com.example.foodordaring.database.DatabaseHelper;
import com.example.foodordaring.models.CartItem;

import java.util.List;

public class CartActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    TextView tvTotal;
    Button btnCheckout;
    ImageView ivBackCart;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        recyclerView = findViewById(R.id.recyclerViewCart);
        tvTotal = findViewById(R.id.tvTotal);
        btnCheckout = findViewById(R.id.btnCheckout);
        ivBackCart = findViewById(R.id.ivBackCart);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        db = new DatabaseHelper(this);

        loadCartItems();

        btnCheckout.setOnClickListener(v ->
                startActivity(new Intent(this, CheckoutActivity.class)));

        ivBackCart.setOnClickListener(v -> finish());
    }

    private void loadCartItems() {
        List<CartItem> cartList = db.getCartItems();
        CartAdapter adapter = new CartAdapter(this, cartList);
        recyclerView.setAdapter(adapter);

        double total = db.getCartTotal();
        tvTotal.setText("Total: ৳" + total);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCartItems();
    }
}
