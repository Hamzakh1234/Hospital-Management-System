package com.example.hospitalmanagementsystem;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class Proceed_With_Doctor_Activity extends AppCompatActivity {

    private String selectedDoctorName = "";
    private View lastSelectedView = null;
    private String patientId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_proceed_with_doctor);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvSpecLabel = findViewById(R.id.tv_spec_label);
        LinearLayout doctorContainer = findViewById(R.id.doctor_container);
        Button btnBook = findViewById(R.id.btn_book);

        DBHandler dbHandler = new DBHandler(this);

        // Get Data from Intent
        String selectedSpec = getIntent().getStringExtra("SELECTED_SPEC");
        patientId = getIntent().getStringExtra("PATIENT_ID");

        if (selectedSpec != null) {
            tvSpecLabel.setText("Specialization: " + selectedSpec);
            List<String> doctors = dbHandler.getAllottedDoctorsBySpec(selectedSpec);

            if (doctors.isEmpty()) {
                TextView tvEmpty = new TextView(this);
                tvEmpty.setText("No allotted doctors found for " + selectedSpec + " yet.");
                tvEmpty.setGravity(View.TEXT_ALIGNMENT_CENTER);
                tvEmpty.setPadding(0, 100, 0, 0);
                doctorContainer.addView(tvEmpty);
            } else {
                for (String doctorName : doctors) {
                    addDoctorItem(doctorContainer, doctorName);
                }
            }
        }

        btnBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedDoctorName.isEmpty()) {
                    Toast.makeText(Proceed_With_Doctor_Activity.this, "Please select a doctor", Toast.LENGTH_SHORT).show();
                } else {
                    Intent i = new Intent(Proceed_With_Doctor_Activity.this, Book_Appointment_Activity.class);
                    i.putExtra("SELECTED_DOC_NAME", selectedDoctorName);
                    i.putExtra("PATIENT_ID", patientId);
                    startActivity(i);
                }
            }
        });
    }

    private void addDoctorItem(LinearLayout container, String name) {
        LinearLayout item = new LinearLayout(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 32);
        item.setLayoutParams(params);
        item.setPadding(60, 60, 60, 60);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setBackgroundResource(R.drawable.doctor_item_bg);
        item.setClickable(true);
        item.setFocusable(true);

        TextView tvName = new TextView(this);
        tvName.setText("Dr. " + name);
        tvName.setTextColor(Color.BLACK);
        tvName.setTextSize(20);
        tvName.setTypeface(null, Typeface.BOLD);

        item.addView(tvName);

        item.setOnClickListener(v -> {
            if (lastSelectedView != null) lastSelectedView.setSelected(false);
            v.setSelected(true);
            lastSelectedView = v;
            selectedDoctorName = name;
            Toast.makeText(Proceed_With_Doctor_Activity.this, "Selected: Dr. " + name, Toast.LENGTH_SHORT).show();
        });

        container.addView(item);
    }
}
