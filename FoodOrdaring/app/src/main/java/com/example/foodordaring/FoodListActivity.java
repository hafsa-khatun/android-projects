package com.example.foodordaring;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodordaring.adapters.FoodAdapter;
import com.example.foodordaring.database.DatabaseHelper;
import com.example.foodordaring.models.Food;

import java.util.List;

public class FoodListActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    DatabaseHelper db;
    int restaurantId;
    ImageView ivBack;
    Button btnGoToCart;
    TextView tvTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_list);

        recyclerView = findViewById(R.id.recyclerViewFoods);
        ivBack = findViewById(R.id.ivBack);
        btnGoToCart = findViewById(R.id.btnGoToCart);
        tvTitle = findViewById(R.id.tvTitle);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = new DatabaseHelper(this);
        restaurantId = getIntent().getIntExtra("restaurant_id", 1);
        String restaurantName = getIntent().getStringExtra("restaurant_name");
        
        if (restaurantName != null) {
            tvTitle.setText(restaurantName);
        }

        List<Food> foodList = db.getFoodsByRestaurant(restaurantId);
        FoodAdapter adapter = new FoodAdapter(this, foodList);
        recyclerView.setAdapter(adapter);

        ivBack.setOnClickListener(v -> finish());
        
        btnGoToCart.setOnClickListener(v -> {
            startActivity(new Intent(this, CartActivity.class));
        });
    }
}
