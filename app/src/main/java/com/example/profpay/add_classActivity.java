package com.example.profpay;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;

public class add_classActivity extends AppCompatActivity {

    private TextInputEditText inputClassName, inputClassPrice, inputClassesN;
    private CheckBox checkboxMonthly;
    private Button btnAddClass,btnCancel,btnStat;
    private sqlitehelper db; // db here

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_class);

        //create (context is what view return (i guess) )
        db= new sqlitehelper(this);

        //get the info from the interface using id btw)
        inputClassName = findViewById(R.id.input_class_name);
        inputClassPrice = findViewById(R.id.input_class_price);
        inputClassesN = findViewById(R.id.input_classes_n);
        checkboxMonthly = findViewById(R.id.checkbox_monthly);
        btnAddClass = findViewById(R.id.btn_add_class);
        btnCancel = findViewById(R.id.btn_cancel_class);

        // Button listener
        btnAddClass.setOnClickListener(v -> {
            String name = inputClassName.getText().toString().trim();
            String priceStr = inputClassPrice.getText().toString().trim();
            String classesStr = inputClassesN.getText().toString().trim();
            boolean isMonthly = checkboxMonthly.isChecked();


            // Validation
            if (name.isEmpty() || priceStr.isEmpty() || classesStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            double price;
            int classesPerMonth;
            try {
                price = Double.parseDouble(priceStr);
                classesPerMonth = Integer.parseInt(classesStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
                return;
            }

            // Insert into DB
            boolean inserted = db.insertClass(name, price, classesPerMonth, isMonthly);

            if (inserted) {
                Toast.makeText(this, "Class added successfully....", Toast.LENGTH_SHORT).show();
                finish(); // go back to main activity
            } else {
                Toast.makeText(this, "Error adding class....", Toast.LENGTH_SHORT).show();
            }

        });
        btnCancel.setOnClickListener(v -> finish());
    }
}
