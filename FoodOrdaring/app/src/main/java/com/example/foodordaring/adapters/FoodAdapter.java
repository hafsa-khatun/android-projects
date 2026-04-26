package com.example.foodordaring.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.foodordaring.R;
import com.example.foodordaring.database.DatabaseHelper;
import com.example.foodordaring.models.Food;
import java.util.List;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.ViewHolder> {

    private Context context;
    private List<Food> foodList;
    private DatabaseHelper db;

    public FoodAdapter(Context context, List<Food> foodList) {
        this.context = context;
        this.foodList = foodList;
        this.db = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_food, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Food food = foodList.get(position);
        holder.tvName.setText(food.getName());
        holder.tvPrice.setText("৳" + food.getPrice());
        holder.tvCategory.setText(food.getCategory());

        // Mapping specific images based on food names
        String name = food.getName().toLowerCase();
        
        if (name.equals("chicken burger")) holder.ivFood.setImageResource(R.drawable.barger);
        else if (name.equals("beef burger 1")) holder.ivFood.setImageResource(R.drawable.barger1);
        else if (name.equals("cheese burger 2")) holder.ivFood.setImageResource(R.drawable.barger2);
        else if (name.equals("mini burger 3")) holder.ivFood.setImageResource(R.drawable.barger3);
        
        else if (name.equals("chicken pizza")) holder.ivFood.setImageResource(R.drawable.pizza);
        else if (name.equals("vegetable pizza 1")) holder.ivFood.setImageResource(R.drawable.pizza1);
        else if (name.equals("beef pizza 2")) holder.ivFood.setImageResource(R.drawable.pizza2);
        else if (name.equals("cheese pizza 3")) holder.ivFood.setImageResource(R.drawable.pizza3);
        
        else if (name.equals("chicken biryani")) holder.ivFood.setImageResource(R.drawable.biriany);
        else if (name.equals("beef biryani 1")) holder.ivFood.setImageResource(R.drawable.bryani1);
        else if (name.equals("mutton biryani 2")) holder.ivFood.setImageResource(R.drawable.biryani2);
        
        else if (name.equals("special semai")) holder.ivFood.setImageResource(R.drawable.semai);
        else if (name.equals("milk semai 1")) holder.ivFood.setImageResource(R.drawable.semai1);
        else if (name.equals("sweet semai 2")) holder.ivFood.setImageResource(R.drawable.semai2);
        else if (name.equals("laccha semai 3")) holder.ivFood.setImageResource(R.drawable.semai3);
        
        else if (name.contains("pakora")) holder.ivFood.setImageResource(R.drawable.pakora);
        else if (name.contains("noodles")) holder.ivFood.setImageResource(R.drawable.nodloss);
        else if (name.contains("payesh")) holder.ivFood.setImageResource(R.drawable.payesh);
        else {
            holder.ivFood.setImageResource(R.drawable.ic_launcher_background);
        }

        holder.btnAdd.setOnClickListener(v -> {
            db.addToCart(food.getId());
            Toast.makeText(context, food.getName() + " Added to Cart", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvCategory;
        ImageView ivFood;
        Button btnAdd;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvFoodName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            ivFood = itemView.findViewById(R.id.ivFood);
            btnAdd = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}
