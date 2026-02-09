package com.example.hospitalmanagementsystem;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Notification_Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notification);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvStatusTitle = findViewById(R.id.tv_status_title);
        TextView tvDetails = findViewById(R.id.tv1);
        LinearLayout appointmentContainer = findViewById(R.id.appointment_container);
        TextView tvNoAppointments = findViewById(R.id.tv_appointments);

        DBHandler dbHandler = new DBHandler(this);

        String docId = getIntent().getStringExtra("DOC_ID");

        if (docId != null) {
            String profileName = dbHandler.getProfileFullNameById(docId);
            
            if (profileName != null) {
                // 1. Fetch Status Info (Schedule)
                Cursor schedCursor = dbHandler.getDoctorSchedule(profileName);
                Cursor profileCursor = dbHandler.getDoctorProfileDetails(profileName);

                String fee = "N/A";
                if (profileCursor != null && profileCursor.moveToFirst()) {
                    fee = profileCursor.getString(6);
                    profileCursor.close();
                }

                if (schedCursor != null && schedCursor.moveToFirst()) {
                    String days = schedCursor.getString(2);
                    String time = schedCursor.getString(3);
                    String actionType = schedCursor.getString(4);

                    if ("allotted".equals(actionType)) {
                        tvStatusTitle.setText("Added Successfully!");
                        tvDetails.setText("Congratulations Dr. " + profileName + ",\n\nYou have been officially added to the hospital panel.\n\n" +
                                "Schedule Details:\n" +
                                "• Days: " + days + "\n" +
                                "• Timing: " + time + "\n" +
                                "• Consultation Fee: " + fee);
                    } else {
                        tvStatusTitle.setText("Profile Updated");
                        tvDetails.setText("Admin just updated your info.\n\n" +
                                "Updated Details:\n" +
                                "• New Days: " + days + "\n" +
                                "• New Timing: " + time + "\n" +
                                "• Current Fee: " + fee);
                    }
                    schedCursor.close();
                }

                // 2. Fetch Appointments Info
                Cursor appCursor = dbHandler.getDoctorAppointments(profileName);
                if (appCursor != null && appCursor.getCount() > 0) {
                    tvNoAppointments.setVisibility(android.view.View.GONE);
                    int count = 1;
                    while (appCursor.moveToNext()) {
                        String patientName = appCursor.getString(2);
                        String day = appCursor.getString(3);
                        String time = appCursor.getString(4);

                        TextView tvApp = new TextView(this);
                        tvApp.setText(count + ". Patient: " + patientName + "\n   Day: " + day + " | Time: " + time + "\n");
                        tvApp.setTextColor(android.graphics.Color.BLACK);
                        tvApp.setTextSize(16);
                        tvApp.setPadding(0, 8, 0, 8);
                        appointmentContainer.addView(tvApp);
                        count++;
                    }
                    appCursor.close();
                }
            } else {
                tvStatusTitle.setText("Profile Incomplete");
                tvDetails.setText("Please complete your profile details first to receive updates.");
            }
        }
    }
}
