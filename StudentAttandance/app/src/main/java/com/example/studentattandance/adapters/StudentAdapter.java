package com.example.studentattandance.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentattandance.AttendanceActivity;
import com.example.studentattandance.R;
import com.example.studentattandance.StudentListActivity;
import com.example.studentattandance.database.DBHelper;
import com.example.studentattandance.models.StudentModel;

import java.util.ArrayList;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder> {

    Context context;
    ArrayList<StudentModel> list;
    DBHelper db;
    int[] colors;

    public StudentAdapter(Context context, ArrayList<StudentModel> list) {
        this.context = context;
        this.list = list;
        this.db = new DBHelper(context);
        colors = context.getResources().getIntArray(R.array.class_card_colors);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_student, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StudentModel model = list.get(position);
        holder.txtStudentName.setText(model.name);
        holder.txtRoll.setText("Roll: " + model.studentId);
        holder.txtDetails.setText(model.gender + " | Session: " + model.session);
        
        // Set Address
        if (model.address != null && !model.address.isEmpty()) {
            holder.txtAddress.setVisibility(View.VISIBLE);
            holder.txtAddress.setText("Address: " + model.address);
        } else {
            holder.txtAddress.setVisibility(View.GONE);
        }

        // Apply colorful background
        int color = colors[position % colors.length];
        holder.cardView.setCardBackgroundColor(color);

        // Update text colors for contrast
        holder.txtStudentName.setTextColor(Color.WHITE);
        holder.txtRoll.setTextColor(Color.WHITE);
        holder.txtAddress.setTextColor(Color.parseColor("#EEEEEE"));
        holder.txtDetails.setTextColor(Color.parseColor("#EEEEEE"));
        holder.btnOptions.setColorFilter(Color.WHITE);
        holder.divider.setBackgroundColor(Color.WHITE);
        holder.divider.setAlpha(0.3f);

        if (model.status != null && !model.status.isEmpty()) {
            holder.txtStatus.setVisibility(View.VISIBLE);
            holder.txtStatus.setText(model.status.toUpperCase());
            if (model.status.equalsIgnoreCase("Present")) {
                holder.txtStatus.setBackgroundResource(R.drawable.bg_present);
                holder.txtStatus.setTextColor(Color.parseColor("#2E7D32"));
            } else {
                holder.txtStatus.setBackgroundResource(R.drawable.bg_absent);
                holder.txtStatus.setTextColor(Color.parseColor("#C62828"));
            }
        } else {
            holder.txtStatus.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent i = new Intent(context, AttendanceActivity.class);
            i.putExtra("studentId", model.id);
            i.putExtra("studentName", model.name);
            if (context instanceof StudentListActivity) {
                i.putExtra("date", ((StudentListActivity) context).getSelectedDate());
            }
            context.startActivity(i);
        });

        holder.btnOptions.setOnClickListener(v -> showPopupMenu(v, model, position));
    }

    private void showPopupMenu(View view, StudentModel model, int position) {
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

    private void showEditDialog(StudentModel model, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Edit Student");
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        final EditText inputRoll = new EditText(context);
        inputRoll.setText(model.studentId);
        inputRoll.setHint("Roll/ID");
        layout.addView(inputRoll);

        final EditText inputName = new EditText(context);
        inputName.setText(model.name);
        inputName.setHint("Name");
        layout.addView(inputName);

        final EditText inputAddress = new EditText(context);
        inputAddress.setText(model.address);
        inputAddress.setHint("Address");
        layout.addView(inputAddress);

        builder.setView(layout);
        builder.setPositiveButton("Update", (dialog, which) -> {
            String roll = inputRoll.getText().toString();
            String name = inputName.getText().toString();
            String address = inputAddress.getText().toString();
            if (!name.isEmpty() && !roll.isEmpty()) {
                db.updateStudent(model.id, roll, name, model.session, model.gender, address);
                model.studentId = roll;
                model.name = name;
                model.address = address;
                notifyItemChanged(position);
                Toast.makeText(context, "Student updated", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showDeleteConfirmDialog(StudentModel model, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete " + model.name + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.deleteStudent(model.id);
                    list.remove(position);
                    notifyItemRemoved(position);
                    Toast.makeText(context, "Student deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtStudentName, txtRoll, txtDetails, txtStatus, txtAddress;
        ImageButton btnOptions;
        CardView cardView;
        View divider;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            txtStudentName = itemView.findViewById(R.id.txtStudentName);
            txtRoll = itemView.findViewById(R.id.txtRoll);
            txtAddress = itemView.findViewById(R.id.txtAddress);
            txtDetails = itemView.findViewById(R.id.txtDetails);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            btnOptions = itemView.findViewById(R.id.btnOptions);
            divider = itemView.findViewById(R.id.divider);
        }
    }
}
