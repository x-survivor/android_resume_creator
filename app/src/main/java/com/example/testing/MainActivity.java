package com.example.testing;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.testing.companyActivities.companyLogin;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {
    TextInputLayout email, password;
    TextView forget, register;
    Button asCompany, login;
    String userID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //Firebase Connection
        DatabaseReference db = FirebaseDatabase.getInstance().getReference().child("users");

        email = findViewById(R.id.lemail);
        password = findViewById(R.id.lpassword);
        register = findViewById(R.id.register);
        forget = findViewById(R.id.forget);
        asCompany = findViewById(R.id.ascompany);
        login = findViewById(R.id.login);
        login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nemail = email.getEditText().getText().toString();
                String npassword = password.getEditText().getText().toString();
                if (!nemail.isEmpty()) {
                    if (nemail.contains("@")) {
                        String[] parts = nemail.split("@");
                        userID = parts[0];
                    }
                }
                if (nemail.equals("admin183@gmail.com") && npassword.equals("Admin@112")) {
                    Intent admin = new Intent(MainActivity.this, adminDashboard.class);
                    admin.putExtra("email", nemail);
                    startActivity(admin);
                    finish();
                } else if (nemail.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter Email", Toast.LENGTH_SHORT).show();
                }
                else if (!isValidEmail(nemail)){
                    Toast.makeText(MainActivity.this, "Enter a valid Email", Toast.LENGTH_SHORT).show();
                }else if (npassword.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter Password", Toast.LENGTH_SHORT).show();
                } else {
                    db.orderByChild("email").equalTo(nemail).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                String dPassword = snapshot.child(userID).child("password").getValue(String.class);
                                if (dPassword != null) {
                                    if (dPassword.equals(npassword)) {
                                        if (nemail.contains("@")) {
                                            String[] parts = nemail.split("@");
                                            String userid = parts[0];
                                            String name = snapshot.child(userid).child("name").getValue(String.class);
                                            String user_email = snapshot.child(userid).child("email").getValue(String.class);
                                            String user_password = snapshot.child(userid).child("password").getValue(String.class);

                                            Toast.makeText(MainActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();

                                            // Redirect to UserDashboard
                                            Intent intent = new Intent(MainActivity.this, UserDashboard.class);
                                            intent.putExtra("name", name);
                                            intent.putExtra("email", user_email);
                                            intent.putExtra("password", user_password);
                                            startActivity(intent);
                                            finish(); // This finishes the MainActivity

                                        } else {
                                            Toast.makeText(MainActivity.this, "Please Correct Email", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                    else {
                                        Toast.makeText(MainActivity.this, "Incorrect Password", Toast.LENGTH_SHORT).show();
                                    }
                                } else {
                                    Toast.makeText(MainActivity.this, "Password is null", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(MainActivity.this, "Email not found", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Log.d("FirebaseLoginEmail", error.getMessage());
                        }
                    });
                }

            }
        });
        asCompany.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent company_login = new Intent(MainActivity.this, companyLogin.class);
                startActivity(company_login);
                finish();
            }
        });
        register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent regis = new Intent(MainActivity.this, register.class);
                startActivity(regis);
                finish();
            }
        });
        forget.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent foregetScreen = new Intent(MainActivity.this, com.example.testing.forget.class);
                startActivity(foregetScreen);
            }
        });
    }
    private boolean isValidEmail(String email) {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
}