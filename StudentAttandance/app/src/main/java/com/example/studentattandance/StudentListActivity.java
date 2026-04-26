package com.example.studentattandance;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Environment;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.*;

import com.example.studentattandance.adapters.StudentAdapter;
import com.example.studentattandance.database.DBHelper;
import com.example.studentattandance.models.StudentModel;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.*;

public class StudentListActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    DBHelper db;
    ArrayList<StudentModel> list;
    StudentAdapter adapter;
    int classId;
    String className;
    String selectedDate;
    TextView txtDate, txtTotalCount, txtPresentCountSummary, txtAbsentCountSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student);

        classId = getIntent().getIntExtra("classId", -1);
        className = getIntent().getStringExtra("className");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(className != null ? className : "Students");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        txtDate = findViewById(R.id.txtDate);
        txtTotalCount = findViewById(R.id.txtTotalCount);
        txtPresentCountSummary = findViewById(R.id.txtPresentCountSummary);
        txtAbsentCountSummary = findViewById(R.id.txtAbsentCountSummary);
        
        View btnPickDate = findViewById(R.id.btnPickDate);
        View btnMonthlyReport = findViewById(R.id.btnMonthlyReport);
        recyclerView = findViewById(R.id.recyclerView);
        View btnAdd = findViewById(R.id.btnAdd);

        selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        txtDate.setText("Date: " + selectedDate);

        db = new DBHelper(this);
        list = new ArrayList<>();

        adapter = new StudentAdapter(this, list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnMonthlyReport.setOnClickListener(v -> showMonthPicker());
        btnAdd.setOnClickListener(v -> showAddStudentDialog());
        
        loadData();
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar c = Calendar.getInstance();
            c.set(year, month, dayOfMonth);
            selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(c.getTime());
            txtDate.setText("Date: " + selectedDate);
            loadData();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void showMonthPicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String monthYear = year + "-" + String.format(Locale.getDefault(), "%02d", (month + 1));
            showMonthlyReportDialog(monthYear);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), 1);
        datePickerDialog.setTitle("Select Month for Report");
        datePickerDialog.show();
    }

    private void showMonthlyReportDialog(String monthYear) {
        Cursor c = db.getMonthlyReport(classId, monthYear);
        StringBuilder report = new StringBuilder();
        report.append("Class: ").append(className).append("\n");
        report.append("Month: ").append(monthYear).append("\n\n");
        report.append(String.format(Locale.getDefault(), "%-5s %-15s %-4s %-4s\n", "Roll", "Name", "Pre", "Abs"));
        report.append("------------------------------------\n");

        while (c.moveToNext()) {
            report.append(String.format(Locale.getDefault(), "%-5s %-15s %-4d %-4d\n", 
                    c.getString(0), c.getString(1), c.getInt(2), c.getInt(3)));
        }
        c.close();

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Monthly Summary");
        TextView textView = new TextView(this);
        textView.setText(report.toString());
        textView.setPadding(40, 40, 40, 40);
        textView.setTypeface(Typeface.MONOSPACE);
        textView.setTextSize(14);
        textView.setTextColor(getResources().getColor(R.color.text_primary));
        
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(textView);
        builder.setView(scrollView);
        
        builder.setPositiveButton("Close", null);
        builder.setNeutralButton("Save Report", (dialog, which) -> saveReportToFile(monthYear, report.toString()));
        builder.show();
    }

    private void saveReportToFile(String monthYear, String content) {
        try {
            File path = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            File file = new File(path, "Report_" + className + "_" + monthYear + ".txt");
            FileOutputStream writer = new FileOutputStream(file);
            writer.write(content.getBytes());
            writer.close();
            Toast.makeText(this, "Report saved to: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error saving report", Toast.LENGTH_SHORT).show();
        }
    }

    private void showAddStudentDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Student");
        
        ScrollView scrollView = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 40, 60, 20);

        final EditText inputRoll = new EditText(this);
        inputRoll.setHint("Roll No");
        inputRoll.setBackgroundResource(R.drawable.edit_text_bg);
        inputRoll.setPadding(40, 30, 40, 30);
        layout.addView(inputRoll);

        layout.addView(createSpace());

        final EditText inputName = new EditText(this);
        inputName.setHint("Full Name");
        inputName.setBackgroundResource(R.drawable.edit_text_bg);
        inputName.setPadding(40, 30, 40, 30);
        layout.addView(inputName);

        layout.addView(createSpace());

        final EditText inputSession = new EditText(this);
        inputSession.setHint("Session");
        inputSession.setBackgroundResource(R.drawable.edit_text_bg);
        inputSession.setPadding(40, 30, 40, 30);
        layout.addView(inputSession);

        layout.addView(createSpace());

        final EditText inputGender = new EditText(this);
        inputGender.setHint("Gender");
        inputGender.setBackgroundResource(R.drawable.edit_text_bg);
        inputGender.setPadding(40, 30, 40, 30);
        layout.addView(inputGender);

        layout.addView(createSpace());

        final EditText inputAddress = new EditText(this);
        inputAddress.setHint("Address");
        inputAddress.setBackgroundResource(R.drawable.edit_text_bg);
        inputAddress.setPadding(40, 30, 40, 30);
        layout.addView(inputAddress);

        scrollView.addView(layout);
        builder.setView(scrollView);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String roll = inputRoll.getText().toString().trim();
            String name = inputName.getText().toString().trim();
            String session = inputSession.getText().toString().trim();
            String gender = inputGender.getText().toString().trim();
            String address = inputAddress.getText().toString().trim();

            if (!name.isEmpty() && !roll.isEmpty()) {
                db.addStudent(roll, name, session, gender, address, classId);
                loadData();
                Toast.makeText(this, "Student added!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Name and Roll No are required", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private View createSpace() {
        View space = new View(this);
        space.setLayoutParams(new LinearLayout.LayoutParams(1, 30));
        return space;
    }

    void loadData() {
        list.clear();
        int p = 0, a = 0;
        Cursor c = db.getStudentsWithAttendance(classId, selectedDate);
        if (c != null) {
            while (c.moveToNext()) {
                String status = c.getString(7);
                if ("Present".equalsIgnoreCase(status)) p++;
                else if ("Absent".equalsIgnoreCase(status)) a++;
                list.add(new StudentModel(c.getInt(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4), c.getString(5), c.getInt(6), status));
            }
            c.close();
        }
        txtTotalCount.setText(String.valueOf(list.size()));
        txtPresentCountSummary.setText(String.valueOf(p));
        txtAbsentCountSummary.setText(String.valueOf(a));
        adapter.notifyDataSetChanged();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() { super.onResume(); loadData(); }

    public String getSelectedDate() { return selectedDate; }
}
