package com.example.hospitalmanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Doctor_Login_Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_doctor_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText et1 = findViewById(R.id.et1); // Doctor's ID
        EditText et2 = findViewById(R.id.et2); // Password
        Button btn1 = findViewById(R.id.btn1); // Login Button
        Button btnSignup = findViewById(R.id.btn_signup); // Signup Button

        DBHandler dbHandler = new DBHandler(this);

        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String did = et1.getText().toString().trim();
                String password = et2.getText().toString().trim();

                if (did.isEmpty() || password.isEmpty()) {
                    Toast.makeText(Doctor_Login_Activity.this, "Please enter all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (dbHandler.loginDoctor(did, password)) {
                    Toast.makeText(Doctor_Login_Activity.this, "Doctor Login Successful!", Toast.LENGTH_SHORT).show();
                    Intent i = new Intent(Doctor_Login_Activity.this, Doctor_Dashboard_Activity.class);
                    i.putExtra("DOC_ID", did); // Pass Doctor ID to Dashboard
                    startActivity(i);
                    finish();
                } else {
                    Toast.makeText(Doctor_Login_Activity.this, "Invalid Doctor ID or Password. Please retry.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Doctor_Login_Activity.this, DoctorActivity.class);
                startActivity(i);
            }
        });
    }
}
