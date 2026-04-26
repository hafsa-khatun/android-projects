package com.example.tailormanagement.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tailormanagement.R;
import com.example.tailormanagement.database.DBHelper;
import com.example.tailormanagement.models.Employee;

import java.util.List;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.ViewHolder> {

    private List<Employee> employeeList;
    private Context context;
    private DBHelper dbHelper;

    public EmployeeAdapter(Context context, List<Employee> employeeList) {
        this.context = context;
        this.employeeList = employeeList;
        this.dbHelper = new DBHelper(context);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRole, tvSalary;
        ImageButton btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvEmpName);
            tvRole = itemView.findViewById(R.id.tvEmpRole);
            tvSalary = itemView.findViewById(R.id.tvEmpSalary);
            btnDelete = itemView.findViewById(R.id.btnDeleteEmployee);
        }
    }

    @Override
    public EmployeeAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_employee, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(EmployeeAdapter.ViewHolder holder, int position) {
        Employee emp = employeeList.get(position);

        holder.tvName.setText(emp.getName());
        holder.tvRole.setText("Role: " + emp.getRole());
        holder.tvSalary.setText("Salary: " + emp.getSalary());

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete")
                    .setMessage("Are you sure you want to delete this employee?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        dbHelper.deleteEmployee(emp.getId());
                        employeeList.remove(holder.getAdapterPosition());
                        notifyItemRemoved(holder.getAdapterPosition());
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return employeeList.size();
    }
}
