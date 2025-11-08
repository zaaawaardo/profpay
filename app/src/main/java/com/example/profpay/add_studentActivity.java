package com.example.profpay;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class add_studentActivity extends AppCompatActivity {

    private EditText inputFirstName, inputLastName, inputPhone;
    private Button btnSaveStudent, btnExistingStudent;
    private TextView title;
    private sqlitehelper db;
    private long classId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        // Initialize DB
        db = new sqlitehelper(this);

        // Get classId from intent
        classId = getIntent().getIntExtra("class_id", -1);
        if (classId == -1) {
            Toast.makeText(this, "Invalid class ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Link UI
        inputFirstName = findViewById(R.id.inputFirstName);
        inputLastName = findViewById(R.id.inputLastName);
        inputPhone = findViewById(R.id.inputPhone);
        btnSaveStudent = findViewById(R.id.btnSaveStudent);

        title = findViewById(R.id.addStudentTitle);


        // Add new student
        btnSaveStudent.setOnClickListener(v -> {
            String firstName = inputFirstName.getText().toString().trim();
            String lastName = inputLastName.getText().toString().trim();
            String phone = inputPhone.getText().toString().trim();

            if (firstName.isEmpty() || lastName.isEmpty()) {
                Toast.makeText(this, "Please enter first and last name", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                Log.d("DEBUG", "insertStudent: classId = " + classId);
                db.insertStudent(firstName, lastName, phone, (int) classId);
                Toast.makeText(this, "Student added successfully", Toast.LENGTH_SHORT).show();
                inputFirstName.setText(String.valueOf(""));
                inputLastName.setText(String.valueOf(""));
                inputPhone.setText(String.valueOf(""));
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error adding student", Toast.LENGTH_SHORT).show();
            }
        });




    }
}
