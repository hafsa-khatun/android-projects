package com.example.studentattandance;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.*;

import com.example.studentattandance.adapters.ClassAdapter;
import com.example.studentattandance.database.DBHelper;
import com.example.studentattandance.models.ClassModel;

import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    DBHelper db;
    ArrayList<ClassModel> list;
    ClassAdapter adapter;
    TextView txtTotalClasses, txtTotalStudents, txtOverallPresent, txtOverallAbsent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Check Login Session
        SharedPreferences sp = getSharedPreferences("session", MODE_PRIVATE);
        if (!sp.getBoolean("isLoggedIn", false)) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Dashboard Views
        txtTotalClasses = findViewById(R.id.txtTotalClasses);
        txtTotalStudents = findViewById(R.id.txtTotalStudents);
        txtOverallPresent = findViewById(R.id.txtOverallPresent);
        txtOverallAbsent = findViewById(R.id.txtOverallAbsent);

        recyclerView = findViewById(R.id.recyclerView);
        View btnAdd = findViewById(R.id.btnAdd);

        db = new DBHelper(this);
        list = new ArrayList<>();

        adapter = new ClassAdapter(this, list);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadData();

        btnAdd.setOnClickListener(v -> showAddClassDialog());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            showLogoutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    SharedPreferences sp = getSharedPreferences("session", MODE_PRIVATE);
                    sp.edit().putBoolean("isLoggedIn", false).apply();
                    
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (d, w) -> {
                    SharedPreferences session = getSharedPreferences("session", MODE_PRIVATE);
                    session.edit().putBoolean("isLoggedIn", false).apply();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddClassDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Class");
        
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 40, 60, 10);

        final EditText inputName = new EditText(this);
        inputName.setHint("Class Name (e.g. Class 10)");
        inputName.setBackgroundResource(R.drawable.edit_text_bg);
        inputName.setPadding(40, 30, 40, 30);
        layout.addView(inputName);

        View space = new View(this);
        space.setLayoutParams(new LinearLayout.LayoutParams(1, 30));
        layout.addView(space);

        final EditText inputDept = new EditText(this);
        inputDept.setHint("Department (e.g. Science)");
        inputDept.setBackgroundResource(R.drawable.edit_text_bg);
        inputDept.setPadding(40, 30, 40, 30);
        layout.addView(inputDept);

        builder.setView(layout);
        builder.setPositiveButton("Add", (dialog, which) -> {
            String name = inputName.getText().toString().trim();
            String dept = inputDept.getText().toString().trim();
            if (!name.isEmpty()) {
                db.addClass(name, dept);
                loadData();
                Toast.makeText(this, "Class added!", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    void loadData() {
        list.clear();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        // Update Dashboard Stats
        txtTotalClasses.setText(String.valueOf(db.getTotalClassesCount()));
        txtTotalStudents.setText(String.valueOf(db.getTotalStudentsCount()));
        txtOverallPresent.setText(String.valueOf(db.getOverallAttendanceCount("Present", today)));
        txtOverallAbsent.setText(String.valueOf(db.getOverallAttendanceCount("Absent", today)));

        Cursor c = db.getClasses();
        if (c != null) {
            while (c.moveToNext()) {
                int id = c.getInt(0);
                String name = c.getString(1);
                String dept = c.getString(2);
                
                int present = db.getAttendanceCount(id, "Present", today);
                int absent = db.getAttendanceCount(id, "Absent", today);
                
                list.add(new ClassModel(id, name, dept, present, absent));
            }
            c.close();
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }
}
