package com.example.hospitalmanagementsystem;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class Update_Doctor_Activity extends AppCompatActivity {

    private String docName;
    private String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
    private boolean[] checkedDays;
    private ArrayList<Integer> userDays = new ArrayList<>();
    private String selectedDaysString = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_doctor);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText etFee = findViewById(R.id.et_fee);
        Button btnSelectDays = findViewById(R.id.btn_select_days);
        TextView tvSelectedDays = findViewById(R.id.tv_selected_days);
        EditText etStartTime = findViewById(R.id.et_start_time);
        EditText etEndTime = findViewById(R.id.et_end_time);
        Button btnUpdate = findViewById(R.id.btn_update);
        Spinner sp1 = findViewById(R.id.sp1);

        DBHandler dbHandler = new DBHandler(this);
        checkedDays = new boolean[days.length];

        // Specialization Spinner Setup (Added missing spinner setup from previous logic)
        String[] specializations = {"Urology", "Dermatology", "Renal", "General", "Cardiology", "Neurology", "Pulmonology", "Sexology", "Food Nutritionist"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, specializations);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp1.setAdapter(adapter);

        // 1. Get Selected Doctor Name
        docId = getIntent().getStringExtra("DOC_NAME");
        docName = docId; 

        if (docName != null) {
            // Load Current Fee and basic info
            Cursor profileCursor = dbHandler.getDoctorProfileDetails(docName);
            if (profileCursor != null && profileCursor.moveToFirst()) {
                oldFName = profileCursor.getString(2);
                oldLName = profileCursor.getString(3);
                etFee.setText(profileCursor.getString(6));
                
                String spec = profileCursor.getString(4);
                for (int i = 0; i < specializations.length; i++) {
                    if (specializations[i].equals(spec)) {
                        sp1.setSelection(i);
                        break;
                    }
                }
                profileCursor.close();
            }

            // Load Current Schedule
            Cursor schedCursor = dbHandler.getDoctorSchedule(docName);
            if (schedCursor != null && schedCursor.moveToFirst()) {
                selectedDaysString = schedCursor.getString(2);
                tvSelectedDays.setText(selectedDaysString);
                
                String fullTime = schedCursor.getString(3);
                if (fullTime.contains(" - ")) {
                    String[] parts = fullTime.split(" - ");
                    etStartTime.setText(parts[0]);
                    etEndTime.setText(parts[1]);
                } else {
                    etStartTime.setText(fullTime);
                }
                
                for (int i = 0; i < days.length; i++) {
                    if (selectedDaysString.contains(days[i])) {
                        checkedDays[i] = true;
                        if (!userDays.contains(i)) userDays.add(i);
                    }
                }
                schedCursor.close();
            }
        }

        // 2. Multi-Day Selection Dialog
        btnSelectDays.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(Update_Doctor_Activity.this);
                builder.setTitle("Update Working Days");
                builder.setMultiChoiceItems(days, checkedDays, (dialog, which, isChecked) -> {
                    if (isChecked) {
                        if (!userDays.contains(which)) userDays.add(which);
                    } else {
                        userDays.remove(Integer.valueOf(which));
                    }
                });

                builder.setPositiveButton("OK", (dialog, which) -> {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < userDays.size(); i++) {
                        sb.append(days[userDays.get(i)]);
                        if (i != userDays.size() - 1) sb.append(", ");
                    }
                    selectedDaysString = sb.toString();
                    tvSelectedDays.setText(selectedDaysString);
                });
                builder.setNegativeButton("Cancel", null);
                builder.show();
            }
        });

        // 3. Update Button Logic
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newFee = etFee.getText().toString().trim();
                String startTime = etStartTime.getText().toString().trim();
                String endTime = etEndTime.getText().toString().trim();
                String fullTime = startTime + " - " + endTime;

                if (newFee.isEmpty() || selectedDaysString.isEmpty() || startTime.isEmpty() || endTime.isEmpty()) {
                    Toast.makeText(Update_Doctor_Activity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Update Fee in Profiles Table
                boolean feeUpdated = dbHandler.updateDoctorProfile(oldFName, oldLName, oldFName, oldLName, sp1.getSelectedItem().toString(), "", newFee);
                
                // Update Schedule in Schedules Table with missing "updated" argument
                boolean schedUpdated = dbHandler.updateDoctorSchedule(docName, selectedDaysString, fullTime, "updated");

                if (feeUpdated || schedUpdated) {
                    Toast.makeText(Update_Doctor_Activity.this, "Doctor Information Updated!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(Update_Doctor_Activity.this, "No changes were made", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    private String docId, oldFName, oldLName;
}
