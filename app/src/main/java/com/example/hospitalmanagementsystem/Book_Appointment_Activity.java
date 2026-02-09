package com.example.hospitalmanagementsystem;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Book_Appointment_Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_book_appointment);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvDocInfo = findViewById(R.id.tv1);
        Spinner spDays = findViewById(R.id.sp1);
        Button btnConfirm = findViewById(R.id.btn1);

        DBHandler dbHandler = new DBHandler(this);

        // Get Data from Intent
        String docName = getIntent().getStringExtra("SELECTED_DOC_NAME");
        String patientId = getIntent().getStringExtra("PATIENT_ID");

        if (docName != null) {
            // 1. Fetch and Display Doctor Info
            Cursor profileCursor = dbHandler.getDoctorProfileDetails(docName);
            Cursor schedCursor = dbHandler.getDoctorSchedule(docName);

            String info = "Doctor: Dr. " + docName + "\n";
            String scheduleTime = "";

            if (profileCursor != null && profileCursor.moveToFirst()) {
                info += "Specialization: " + profileCursor.getString(4) + "\n" +
                        "Qualification: " + profileCursor.getString(5) + "\n" +
                        "Fee: Rs. " + profileCursor.getString(6) + "\n";
                profileCursor.close();
            }

            if (schedCursor != null && schedCursor.moveToFirst()) {
                String days = schedCursor.getString(2);
                scheduleTime = schedCursor.getString(3);
                info += "Available Days: " + days + "\n" +
                        "Timings: " + scheduleTime;

                // Populate Spinner with available days
                String[] daysArray = days.split(", ");
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, daysArray);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spDays.setAdapter(adapter);
                
                schedCursor.close();
            }
            tvDocInfo.setText(info);

            // 2. Book Appointment Logic
            String finalScheduleTime = scheduleTime;
            btnConfirm.setOnClickListener(v -> {
                if (spDays.getSelectedItem() == null) {
                    Toast.makeText(this, "No available days found", Toast.LENGTH_SHORT).show();
                    return;
                }

                String selectedDay = spDays.getSelectedItem().toString();
                String patientName = dbHandler.getPatientName(patientId);

                if (dbHandler.bookAppointment(docName, patientName, selectedDay, finalScheduleTime)) {
                    Toast.makeText(Book_Appointment_Activity.this, "Appointment Booked Successfully with Dr. " + docName, Toast.LENGTH_LONG).show();
                    
                    // Navigate back to Patient Dashboard
                    Intent i = new Intent(Book_Appointment_Activity.this, Patient_Dashboard_Activity.class);
                    i.putExtra("PATIENT_ID", patientId);
                    i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(i);
                    finish();
                } else {
                    Toast.makeText(Book_Appointment_Activity.this, "Failed to book appointment", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
