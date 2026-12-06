package com.example.testing;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.testing.models.HelperClass;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class adminDashboard extends AppCompatActivity {

    Button Approve_Acount, Log_Out;
    TextView name;
    String userID;
    DatabaseReference db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        Approve_Acount = findViewById(R.id.approveAc);
        name = findViewById(R.id.adminName);
        Log_Out = findViewById(R.id.logOut);

        db = FirebaseDatabase.getInstance().getReference();

        String email = getIntent().getStringExtra("email");
        name.setText("Ashar");
        if (email != null) {
            if (email.contains("@")) {
                String[] parts = email.split("@");
                userID = parts[0];
            }
            db.child("admin").child("adminsAccounts").orderByChild("email").equalTo(email).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        String userName = snapshot.child(userID).child("name").getValue(String.class);
                        if (userName != null) {
                            name.setText(userName);
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                }
            });
        }
        Approve_Acount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent approve = new Intent(adminDashboard.this, accountApproval.class);
                startActivity(approve);
            }
        });
        Log_Out.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent logout = new Intent(adminDashboard.this, MainActivity.class);
                startActivity(logout);
                finish();
            }
        });
    }
}