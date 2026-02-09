package com.example.hospitalmanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.widget.SearchView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Patient_Dashboard_Activity extends AppCompatActivity {

    private String selectedSpec = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_patient_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvWelcome = findViewById(R.id.tv1);
        SearchView searchView = findViewById(R.id.search_view);
        Button btnProceed = findViewById(R.id.btn_proceed);

        DBHandler dbHandler = new DBHandler(this);

        // Get Patient ID from Intent
        String patientId = getIntent().getStringExtra("PATIENT_ID");
        if (patientId != null) {
            String patientName = dbHandler.getPatientName(patientId);
            if (!patientName.isEmpty()) {
                tvWelcome.setText("Welcome, " + patientName);
            }
        }

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                selectedSpec = query.trim();
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                selectedSpec = newText.trim();
                return false;
            }
        });

        btnProceed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedSpec.isEmpty()) {
                    Toast.makeText(Patient_Dashboard_Activity.this, "Please search or type a specialization", Toast.LENGTH_SHORT).show();
                } else {
                    Intent i = new Intent(Patient_Dashboard_Activity.this, Proceed_With_Doctor_Activity.class);
                    i.putExtra("SELECTED_SPEC", selectedSpec);
                    i.putExtra("PATIENT_ID", patientId); // PASSING ID HERE
                    startActivity(i);
                }
            }
        });
    }
}
