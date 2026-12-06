package com.example.testing.companyActivities;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.testing.MainActivity;
import com.example.testing.R;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class companyLogin extends AppCompatActivity {

    TextInputLayout email, password;
    TextView forget, register;
    Button asUser, login;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_login);

        //Firebase Connection
        DatabaseReference db = FirebaseDatabase.getInstance().getReference().child("company");

        email = findViewById(R.id.lemail);
        password = findViewById(R.id.lpassword);
        register = findViewById(R.id.register);
        forget = findViewById(R.id.forget);
        asUser = findViewById(R.id.user);
        login = findViewById(R.id.login);
        login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nemail = email.getEditText().getText().toString();
                String npassword = password.getEditText().getText().toString();
                db.child(nemail).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            // Email found, now check for the password
                            String rPassword = snapshot.child("password").getValue(String.class);
                            Log.d("Company SnapShot", "Password: " + rPassword);
                            if (rPassword != null && rPassword.equals(npassword)) {
                                String name = snapshot.child("name").getValue(String.class);
                                String email = snapshot.child("email").getValue(String.class);
                                Log.d("Company SnapShot", "Name: " + name);
                                Toast.makeText(companyLogin.this, "Login successful", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(companyLogin.this, companyDashboard.class);
                                intent.putExtra("name", name);
                                intent.putExtra("email", email);
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(companyLogin.this, "Incorrect password", Toast.LENGTH_SHORT).show();
                            }

                        } else {
                            Toast.makeText(companyLogin.this, "Company not found", Toast.LENGTH_SHORT).show();
                        }

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.d("FirebaseLoginEmail", error.getMessage());
                    }
                });
            }
        });

        asUser.setOnClickListener(new View.OnClickListener()

            {
                @Override
                public void onClick (View v){
                Intent user_login = new Intent(companyLogin.this, MainActivity.class);
                startActivity(user_login);
                finish();
            }
            });

        register.setOnClickListener(new View.OnClickListener()

            {
                @Override
                public void onClick (View v){
                Intent regis = new Intent(companyLogin.this, com.example.testing.register.class);
                startActivity(regis);
                finish();
            }
            });

        forget.setOnClickListener(new View.OnClickListener()

            {
                @Override
                public void onClick (View v){
                Intent forgetScreen = new Intent(companyLogin.this, com.example.testing.forget.class);
                startActivity(forgetScreen);
            }
            });
        }
    }