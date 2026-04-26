package com.example.tailormanagement;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tailormanagement.adapter.EmployeeAdapter;
import com.example.tailormanagement.database.DBHelper;
import com.example.tailormanagement.models.Employee;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class EmployeeActivity extends AppCompatActivity {

    TextInputEditText etName, etRole, etSalary;
    MaterialButton btnAdd;
    RecyclerView recyclerView;
    EmployeeAdapter adapter;
    List<Employee> employeeList;
    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etName = findViewById(R.id.etEmpName);
        etRole = findViewById(R.id.etEmpRole);
        etSalary = findViewById(R.id.etEmpSalary);
        btnAdd = findViewById(R.id.btnAddEmployee);
        recyclerView = findViewById(R.id.recyclerEmployee);

        dbHelper = new DBHelper(this);
        employeeList = new ArrayList<>();
        adapter = new EmployeeAdapter(this, employeeList);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadEmployees();

        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String role = etRole.getText().toString().trim();
            String salaryStr = etSalary.getText().toString().trim();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(role) || TextUtils.isEmpty(salaryStr)) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            double salary = Double.parseDouble(salaryStr);
            dbHelper.insertEmployee(name, role, salary);
            Toast.makeText(this, "Employee Added", Toast.LENGTH_SHORT).show();

            etName.setText("");
            etRole.setText("");
            etSalary.setText("");
            loadEmployees();
        });
    }

    private void loadEmployees() {
        employeeList.clear();
        employeeList.addAll(dbHelper.getAllEmployees());
        adapter.notifyDataSetChanged();
    }
}
