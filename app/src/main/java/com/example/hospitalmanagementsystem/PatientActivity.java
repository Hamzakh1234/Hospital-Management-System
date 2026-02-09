package com.example.hospitalmanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PatientActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_patient);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText et1 = findViewById(R.id.et1);
        EditText et2 = findViewById(R.id.et2);
        EditText et3 = findViewById(R.id.et3);
        EditText et4 = findViewById(R.id.et4);
        EditText et5 = findViewById(R.id.et5);
        EditText et6 = findViewById(R.id.et6);
        EditText et7 = findViewById(R.id.et7);
        Button btn1 = findViewById(R.id.btn1);
        Button btn2 = findViewById(R.id.btn2);
        Spinner sp1 = findViewById(R.id.sp1);

        DBHandler dbHandler = new DBHandler(this);

        // Spinner Setup
        String[] genders = {"Male", "Female", "Others"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genders);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp1.setAdapter(adapter);

        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String pid = et1.getText().toString().trim();
                String fname = et2.getText().toString().trim();
                String lname = et3.getText().toString().trim();
                String age = et4.getText().toString().trim();
                String gender = sp1.getSelectedItem().toString();
                String phone = et5.getText().toString().trim();
                String username = et6.getText().toString().trim();
                String password = et7.getText().toString().trim();

                // Validation: Har field laazmi honi chahiye
                if (pid.isEmpty() || fname.isEmpty() || lname.isEmpty() || age.isEmpty() || phone.isEmpty() || username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(PatientActivity.this, "All fields are required!", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Check if Patient ID already exists
                if (dbHandler.checkPatientExists(pid)) {
                    Toast.makeText(PatientActivity.this, "Patient ID already registered!", Toast.LENGTH_SHORT).show();
                } else {
                    boolean success = dbHandler.addPatient(pid, fname, lname, age, gender, phone, username, password);
                    if (success) {
                        Toast.makeText(PatientActivity.this, "Signup Successful!", Toast.LENGTH_SHORT).show();
                        Intent i = new Intent(PatientActivity.this, Patient_Login_Activity.class);
                        startActivity(i);
                        finish();
                    } else {
                        Toast.makeText(PatientActivity.this, "Signup Failed. Try again.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(PatientActivity.this, Patient_Login_Activity.class);
                startActivity(i);
            }
        });
    }
}
