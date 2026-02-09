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

public class Admin_Login_Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText et1 = findViewById(R.id.et1);
        EditText et2 = findViewById(R.id.et2);
        Button btn1 = findViewById(R.id.btn1);

        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String adminId = et1.getText().toString().trim();
                String password = et2.getText().toString().trim();

                // Admin credentials check
                if (adminId.equals("15051") && password.equals("123")) {
                    Toast.makeText(Admin_Login_Activity.this, "Admin Login Successful!", Toast.LENGTH_SHORT).show();
                    Intent i = new Intent(Admin_Login_Activity.this, Admin_Dashboard_Activity.class);
                    startActivity(i);
                    finish(); // User dashboard par jane ke baad wapas login par na aa sake
                } else {
                    Toast.makeText(Admin_Login_Activity.this, "Invalid Admin ID or Password", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
