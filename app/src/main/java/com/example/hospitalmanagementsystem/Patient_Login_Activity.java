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

public class Patient_Login_Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_patient_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText et1 = findViewById(R.id.et1);
        EditText et2 = findViewById(R.id.et2);
        EditText et3 = findViewById(R.id.et3);
        Button btn1 = findViewById(R.id.btn1);
        Button btn2 = findViewById(R.id.btn2);

        DBHandler dbHandler = new DBHandler(this);

        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String pid = et1.getText().toString().trim();
                String username = et2.getText().toString().trim();
                String password = et3.getText().toString().trim();

                if (pid.isEmpty() || username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(Patient_Login_Activity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (dbHandler.loginPatient(pid, username, password)) {
                    Toast.makeText(Patient_Login_Activity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                    Intent i = new Intent(Patient_Login_Activity.this, Patient_Dashboard_Activity.class);
                    i.putExtra("PATIENT_ID", pid); // Pass Patient ID to Dashboard
                    startActivity(i);
                    finish();
                } else {
                    Toast.makeText(Patient_Login_Activity.this, "Invalid Credentials. Please try again.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Patient_Login_Activity.this, PatientActivity.class);
                startActivity(i);
            }
        });
    }
}
