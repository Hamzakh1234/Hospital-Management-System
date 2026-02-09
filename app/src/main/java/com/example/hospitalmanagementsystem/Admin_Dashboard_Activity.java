package com.example.hospitalmanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class Admin_Dashboard_Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Spinner sp1 = findViewById(R.id.sp1); // Specialization Spinner
        Spinner sp2 = findViewById(R.id.sp2); // Doctor Name Spinner
        Button btn1 = findViewById(R.id.btn1); // Go to Allotment
        Button btn2 = findViewById(R.id.btn2); // Update Doctor Info

        DBHandler dbHandler = new DBHandler(this);

        // Load Specializations from DB
        List<String> specializations = dbHandler.getAllSpecializations();
        if (specializations.isEmpty()) {
            Toast.makeText(this, "No doctor profiles found", Toast.LENGTH_SHORT).show();
        } else {
            ArrayAdapter<String> specAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, specializations);
            specAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            sp1.setAdapter(specAdapter);
        }

        // Listener for Specialization Spinner
        sp1.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedSpec = parent.getItemAtPosition(position).toString();
                List<String> doctors = dbHandler.getDoctorsBySpec(selectedSpec);
                ArrayAdapter<String> docAdapter = new ArrayAdapter<>(Admin_Dashboard_Activity.this, android.R.layout.simple_spinner_item, doctors);
                docAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                sp2.setAdapter(docAdapter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (sp2.getSelectedItem() != null) {
                    String selectedDoc = sp2.getSelectedItem().toString();
                    Intent i = new Intent(Admin_Dashboard_Activity.this, Allotment_Activity.class);
                    i.putExtra("DOC_NAME", selectedDoc);
                    startActivity(i);
                } else {
                    Toast.makeText(Admin_Dashboard_Activity.this, "Please select a doctor", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (sp2.getSelectedItem() != null) {
                    String selectedDoc = sp2.getSelectedItem().toString();
                    Intent i = new Intent(Admin_Dashboard_Activity.this, Update_Doctor_Activity.class);
                    i.putExtra("DOC_NAME", selectedDoc);
                    startActivity(i);
                } else {
                    Toast.makeText(Admin_Dashboard_Activity.this, "Please select a doctor to update", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
