package com.example.foodordaring;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    ListView listView;
    Button btnViewCart;
    ImageView ivBackHome;
    String[] restaurants = {"Grand Dine", "Foodie's Paradise", "The Royal Kitchen"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        listView = findViewById(R.id.listRestaurants);
        btnViewCart = findViewById(R.id.btnViewCart);
        ivBackHome = findViewById(R.id.ivBackHome);

        // Custom Adapter to make restaurant names look beautiful
        RestaurantAdapter adapter = new RestaurantAdapter(this, restaurants);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, FoodListActivity.class);
            intent.putExtra("restaurant_name", restaurants[position]);
            intent.putExtra("restaurant_id", position + 1);
            startActivity(intent);
        });

        btnViewCart.setOnClickListener(v -> {
            startActivity(new Intent(this, CartActivity.class));
        });

        ivBackHome.setOnClickListener(v -> finish());
    }

    // Custom Adapter class
    private static class RestaurantAdapter extends ArrayAdapter<String> {
        private Context context;
        private String[] names;

        public RestaurantAdapter(Context context, String[] names) {
            super(context, R.layout.item_restaurant, names);
            this.context = context;
            this.names = names;
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.item_restaurant, parent, false);
            }
            TextView tvName = convertView.findViewById(R.id.tvRestaurantName);
            tvName.setText(names[position]);
            return convertView;
        }
    }
}
