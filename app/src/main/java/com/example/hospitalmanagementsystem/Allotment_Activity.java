package com.example.hospitalmanagementsystem;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class Allotment_Activity extends AppCompatActivity {

    private String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
    private boolean[] checkedDays;
    private ArrayList<Integer> userDays = new ArrayList<>();
    private String selectedDaysString = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_allotment);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvDocInfo = findViewById(R.id.tv_doc_info);
        TextView tvSelectedDays = findViewById(R.id.tv_selected_days);
        Button btnSelectDays = findViewById(R.id.btn_select_days);
        EditText etTime = findViewById(R.id.et_time);
        Button btnSave = findViewById(R.id.btn_save_allotment);

        DBHandler dbHandler = new DBHandler(this);
        checkedDays = new boolean[days.length];

        String docName = getIntent().getStringExtra("DOC_NAME");
        if (docName != null) {
            Cursor cursor = dbHandler.getDoctorProfileDetails(docName);
            if (cursor != null && cursor.moveToFirst()) {
                String info = "Name: Dr. " + docName + "\n" +
                             "Specialization: " + cursor.getString(4) + "\n" +
                             "Qualification: " + cursor.getString(5) + "\n" +
                             "Consultation Fee: " + cursor.getString(6);
                tvDocInfo.setText(info);
                cursor.close();
            }
        }

        btnSelectDays.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(Allotment_Activity.this);
            builder.setTitle("Select Available Days");
            builder.setMultiChoiceItems(days, checkedDays, (dialog, which, isChecked) -> {
                if (isChecked) userDays.add(which);
                else userDays.remove(Integer.valueOf(which));
            });

            builder.setCancelable(false);
            builder.setPositiveButton("OK", (dialog, which) -> {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < userDays.size(); i++) {
                    sb.append(days[userDays.get(i)]);
                    if (i != userDays.size() - 1) sb.append(", ");
                }
                selectedDaysString = sb.toString();
                tvSelectedDays.setText(selectedDaysString);
            });
            builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
            builder.setNeutralButton("Clear All", (dialog, which) -> {
                for (int i = 0; i < checkedDays.length; i++) checkedDays[i] = false;
                userDays.clear();
                selectedDaysString = "";
                tvSelectedDays.setText("No days selected");
            });
            builder.create().show();
        });

        btnSave.setOnClickListener(v -> {
            String time = etTime.getText().toString().trim();
            if (selectedDaysString.isEmpty() || time.isEmpty()) {
                Toast.makeText(Allotment_Activity.this, "Please select days and enter time", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHandler.saveSchedule(docName, selectedDaysString, time, "allotted")) {
                Toast.makeText(Allotment_Activity.this, "Schedule Allotted Successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(Allotment_Activity.this, "Error saving schedule", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
