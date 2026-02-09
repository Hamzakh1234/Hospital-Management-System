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

public class DoctorActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_doctor);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText et1 = findViewById(R.id.et1); // Name
        EditText et2 = findViewById(R.id.et2); // Doctor ID
        EditText et3 = findViewById(R.id.et3); // Password
        Spinner sp1 = findViewById(R.id.sp1); // Gender
        Button btn1 = findViewById(R.id.btn1); // Signup
        Button btn2 = findViewById(R.id.btn2); // Go to Login

        DBHandler dbHandler = new DBHandler(this);

        // Spinner Setup
        String[] genders = {"Male", "Female", "Others"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genders);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp1.setAdapter(adapter);

        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = et1.getText().toString().trim();
                String did = et2.getText().toString().trim();
                String gender = sp1.getSelectedItem().toString();
                String password = et3.getText().toString().trim();

                if (name.isEmpty() || did.isEmpty() || password.isEmpty()) {
                    Toast.makeText(DoctorActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (dbHandler.checkDoctorExists(did)) {
                    Toast.makeText(DoctorActivity.this, "Doctor ID already exists!", Toast.LENGTH_SHORT).show();
                } else {
                    boolean success = dbHandler.addDoctor(did, name, gender, password);
                    if (success) {
                        Toast.makeText(DoctorActivity.this, "Signup Successful!", Toast.LENGTH_SHORT).show();
                        Intent i = new Intent(DoctorActivity.this, Doctor_Login_Activity.class);
                        startActivity(i);
                        finish();
                    } else {
                        Toast.makeText(DoctorActivity.this, "Signup Failed!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(DoctorActivity.this, Doctor_Login_Activity.class);
                startActivity(i);
            }
        });
    }
}
