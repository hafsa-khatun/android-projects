package com.example.studentattandance;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studentattandance.database.DBHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AttendanceActivity extends AppCompatActivity {

    DBHelper db;
    int studentId;
    String studentName;
    String date;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        db = new DBHelper(this);
        studentId = getIntent().getIntExtra("studentId", -1);
        studentName = getIntent().getStringExtra("studentName");
        date = getIntent().getStringExtra("date");

        if (date == null) {
            date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Mark Attendance");
            getSupportActionBar().setSubtitle(studentName + " (" + date + ")");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView txtName = findViewById(R.id.txtName);
        if (studentName != null) txtName.setText(studentName);

        Button btnPresent = findViewById(R.id.btnPresent);
        Button btnAbsent = findViewById(R.id.btnAbsent);

        btnPresent.setOnClickListener(v -> {
            db.markAttendance(studentId, date, "Present");
            Toast.makeText(this, "Marked as Present", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnAbsent.setOnClickListener(v -> {
            db.markAttendance(studentId, date, "Absent");
            Toast.makeText(this, "Marked as Absent", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}