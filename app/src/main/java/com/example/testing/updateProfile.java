package com.example.testing;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;

public class updateProfile extends AppCompatActivity {

    TextInputLayout name, email, password, hr;
    Button update;

    DatabaseReference uDB;

    int sValue;

    String sname, semail, spassword, hrName;

    String referenceChild = "users";
    HashMap hashMap;
    String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_profile);

        uDB = FirebaseDatabase.getInstance().getReference();


        name = findViewById(R.id.nameField);
        email = findViewById(R.id.emailField);
        password = findViewById(R.id.passwordField);
        update = findViewById(R.id.updateBtn);
        hr = findViewById(R.id.hr);

        Intent info = getIntent();
        String iEmail = info.getStringExtra("email");
        String root = info.getStringExtra("email");
        String companyName = info.getStringExtra("name");
        sValue = info.getIntExtra("company", 0);

        if (iEmail != null && iEmail.contains("@")) {
            String[] parts = iEmail.split("@");
            userId = parts[0];
        }

        if (sValue == 1) {
            hr.setVisibility(View.VISIBLE);
            referenceChild = "company";
        } else {
            hr.setVisibility(View.GONE);
            referenceChild = "users";
        }
        email.getEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                email.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        uDB.orderByChild("email").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (referenceChild.equals("users")) {
                    sname = snapshot.child(referenceChild).child(userId).child("name").getValue(String.class);
                    semail = snapshot.child(referenceChild).child(userId).child("email").getValue(String.class);
                    spassword = snapshot.child(referenceChild).child(userId).child("password").getValue(String.class);
                } else {
                    assert companyName != null;
                    sname = snapshot.child(referenceChild).child(companyName).child("name").getValue(String.class);
                    semail = snapshot.child(referenceChild).child(companyName).child("email").getValue(String.class);
                    spassword = snapshot.child(referenceChild).child(companyName).child("password").getValue(String.class);
                    hrName = snapshot.child(referenceChild).child(companyName).child("hrName").getValue(String.class);
                }
                name.getEditText().setText(sname);
                email.getEditText().setText(semail);
                password.getEditText().setText(spassword);
                hr.getEditText().setText(hrName);

                update.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String nName = name.getEditText().getText().toString();
                        String nEmail = email.getEditText().getText().toString();
                        String nPassword = password.getEditText().getText().toString();
                        String nhrName = hr.getEditText().getText().toString();

                        if (!isValidEmail(nEmail)) {
                            email.setError("Enter a Valid Email");
                        } else {
                            uDB.orderByChild("email").addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot snapshot) {
                                    if (snapshot.exists()) {

                                        if (sValue == 1) {
                                            hashMap = new HashMap<>();
                                            hashMap.put("name", nName);
                                            hashMap.put("email", nEmail);
                                            hashMap.put("password", nPassword);
                                            hashMap.put("hrName", nhrName);
                                            uDB.child(referenceChild).child(companyName).updateChildren(hashMap).addOnCompleteListener(new OnCompleteListener() {
                                                @Override
                                                public void onComplete(@NonNull Task task) {
                                                    Toast.makeText(updateProfile.this, "Data has been Updated", Toast.LENGTH_SHORT).show();
                                                    getCurrentFocus().clearFocus();
                                                }
                                            });


                                        } else {
                                            if (root != null && root.contains("@")) {
                                                String[] parts = root.split("@");
                                                String root1 = parts[0];
                                                hashMap = new HashMap<>();
                                                hashMap.put("name", nName);
                                                hashMap.put("email", nEmail);
                                                hashMap.put("password", nPassword);
                                                uDB.child(referenceChild).child(root1).updateChildren(hashMap).addOnCompleteListener(new OnCompleteListener() {
                                                    @Override
                                                    public void onComplete(@NonNull Task task) {
                                                        Toast.makeText(updateProfile.this, "Data has been Updated", Toast.LENGTH_SHORT).show();
                                                        getCurrentFocus().clearFocus();
                                                    }
                                                });
                                            }
                                        }
                                    }
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {
                                }
                            });
                            email.setError(null);
                        }

                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }

    private boolean isValidEmail(String email) {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
}