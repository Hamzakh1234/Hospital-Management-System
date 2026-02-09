package com.example.hospitalmanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Doctor_Dashboard_Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_doctor_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvWelcome = findViewById(R.id.tv1);
        EditText etFirstName = findViewById(R.id.et1);
        EditText etLastName = findViewById(R.id.et2);
        EditText etQual = findViewById(R.id.et3);
        EditText etFee = findViewById(R.id.et4);
        Spinner spSpec = findViewById(R.id.spinner);
        Button btnSave = findViewById(R.id.btn1);
        Button btnClear = findViewById(R.id.btn2);
        Button btn3 = findViewById(R.id.btn3);

        DBHandler dbHandler = new DBHandler(this);

        // Get Doctor ID from Intent
        String docId = getIntent().getStringExtra("DOC_ID");
        final String[] doctorName = {""};
        if (docId != null) {
            doctorName[0] = dbHandler.getDoctorName(docId);
            tvWelcome.setText("Welcome, Dr. " + doctorName[0]);
        }

        // Specialization Spinner Setup
        String[] specializations = {"Urology", "Dermatology", "Renal", "General", "Cardiology", "Neurology", "Pulmonology", "Sexology", "Food Nutritionist"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, specializations);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSpec.setAdapter(adapter);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String fname = etFirstName.getText().toString().trim();
                String lname = etLastName.getText().toString().trim();
                String spec = spSpec.getSelectedItem().toString();
                String qual = etQual.getText().toString().trim();
                String fee = etFee.getText().toString().trim();

                if (fname.isEmpty() || lname.isEmpty() || qual.isEmpty() || fee.isEmpty()) {
                    Toast.makeText(Doctor_Dashboard_Activity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean success = dbHandler.saveDoctorProfile(docId, fname, lname, spec, qual, fee);
                if (success) {
                    Toast.makeText(Doctor_Dashboard_Activity.this, "Profile sent for confirmation!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(Doctor_Dashboard_Activity.this, "Error saving profile", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etFirstName.setText("");
                etLastName.setText("");
                etQual.setText("");
                etFee.setText("");
                spSpec.setSelection(0);
            }
        });
        
        btn3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext() , Notification_Activity.class);
                i.putExtra("DOC_ID", docId);
                i.putExtra("DOC_NAME", doctorName[0]); // Need this to find profile info in DB
                startActivity(i);
            }
        });
    }
}
