package com.example.studentattandance.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentattandance.R;
import com.example.studentattandance.StudentListActivity;
import com.example.studentattandance.database.DBHelper;
import com.example.studentattandance.models.ClassModel;

import java.util.ArrayList;

public class ClassAdapter extends RecyclerView.Adapter<ClassAdapter.ViewHolder> {

    Context context;
    ArrayList<ClassModel> list;
    DBHelper db;
    int[] colors;
    int[] icons = {
            R.drawable.pasta,
            R.drawable.barger,
            R.drawable.nodlos,
            R.drawable.pakora,
            R.drawable.biryani,
            R.drawable.roshmalai
    };

    public ClassAdapter(Context context, ArrayList<ClassModel> list) {
        this.context = context;
        this.list = list;
        this.db = new DBHelper(context);
        
        // Load the colorful array
        colors = context.getResources().getIntArray(R.array.class_card_colors);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_class, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ClassModel model = list.get(position);
        holder.txtClassName.setText(model.name);
        holder.txtDepartment.setText(model.department);
        holder.txtPresentCount.setText("P: " + model.presentCount);
        holder.txtAbsentCount.setText("A: " + model.absentCount);

        // Apply colorful background based on position
        int color = colors[position % colors.length];
        holder.cardView.setCardBackgroundColor(color);
        
        // Set dynamic food icon
        holder.imgClassIcon.setImageResource(icons[position % icons.length]);

        // Change text colors to white for better contrast on colored backgrounds
        holder.txtClassName.setTextColor(Color.WHITE);
        holder.txtDepartment.setTextColor(Color.parseColor("#EEEEEE"));
        holder.btnOptions.setColorFilter(Color.WHITE);
        holder.btnReport.setTextColor(Color.WHITE);
        holder.txtSummaryLabel.setTextColor(Color.parseColor("#EEEEEE"));
        holder.divider.setBackgroundColor(Color.WHITE);
        holder.divider.setAlpha(0.3f);

        holder.itemView.setOnClickListener(v -> {
            Intent i = new Intent(context, StudentListActivity.class);
            i.putExtra("classId", model.id);
            i.putExtra("className", model.name);
            context.startActivity(i);
        });

        holder.btnReport.setOnClickListener(v -> {
            Intent i = new Intent(context, StudentListActivity.class);
            i.putExtra("classId", model.id);
            i.putExtra("className", model.name);
            context.startActivity(i);
        });

        holder.btnOptions.setOnClickListener(v -> showPopupMenu(v, model, position));
    }

    private void showPopupMenu(View view, ClassModel model, int position) {
        PopupMenu popup = new PopupMenu(context, view);
        popup.getMenu().add("Edit");
        popup.getMenu().add("Delete");
        popup.setOnMenuItemClickListener(item -> {
            if (item.getTitle().equals("Edit")) {
                showEditDialog(model, position);
            } else if (item.getTitle().equals("Delete")) {
                showDeleteConfirmDialog(model, position);
            }
            return true;
        });
        popup.show();
    }

    private void showEditDialog(ClassModel model, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Edit Class");
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        final EditText inputName = new EditText(context);
        inputName.setText(model.name);
        layout.addView(inputName);

        final EditText inputDept = new EditText(context);
        inputDept.setText(model.department);
        layout.addView(inputDept);

        builder.setView(layout);
        builder.setPositiveButton("Update", (dialog, which) -> {
            String name = inputName.getText().toString();
            String dept = inputDept.getText().toString();
            if (!name.isEmpty()) {
                db.updateClass(model.id, name, dept);
                model.name = name;
                model.department = dept;
                notifyItemChanged(position);
                Toast.makeText(context, "Class updated", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showDeleteConfirmDialog(ClassModel model, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Delete Class")
                .setMessage("Delete " + model.name + " and all its data?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.deleteClass(model.id);
                    list.remove(position);
                    notifyItemRemoved(position);
                    Toast.makeText(context, "Class deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtClassName, txtDepartment, txtPresentCount, txtAbsentCount, txtSummaryLabel;
        TextView btnReport;
        ImageButton btnOptions;
        ImageView imgClassIcon;
        CardView cardView;
        View divider;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            txtClassName = itemView.findViewById(R.id.txtClassName);
            txtDepartment = itemView.findViewById(R.id.txtDepartment);
            txtPresentCount = itemView.findViewById(R.id.txtPresentCount);
            txtAbsentCount = itemView.findViewById(R.id.txtAbsentCount);
            btnReport = itemView.findViewById(R.id.btnReport);
            btnOptions = itemView.findViewById(R.id.btnOptions);
            imgClassIcon = itemView.findViewById(R.id.imgClassIcon);
            txtSummaryLabel = itemView.findViewById(R.id.txtSummaryLabel);
            divider = itemView.findViewById(R.id.divider);
        }
    }
}
