package com.example.testing;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class resetPassword extends AppCompatActivity {

    TextInputLayout password, confirmPassword;
    Button resetBtn;

    DatabaseReference db;
    String userID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        db = FirebaseDatabase.getInstance().getReference();
        password = findViewById(R.id.resetPass);
        confirmPassword = findViewById(R.id.cfmResetPass);
        resetBtn = findViewById(R.id.resetPassBtn);

        Intent reference = getIntent();
        String childReference = reference.getStringExtra("chidReference");
        userID = reference.getStringExtra("userID");

        resetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newPassword = password.getEditText().getText().toString();
                String newConfirmePassword = confirmPassword.getEditText().getText().toString();

                if (!newPassword.isEmpty()){
                    if(!newConfirmePassword.isEmpty()){
                        if (newPassword.equals(newConfirmePassword)){
                            db.child(childReference).child(userID).child("password").setValue(newPassword);
                            Toast.makeText(resetPassword.this, "Success", Toast.LENGTH_SHORT).show();
                            Intent login = new Intent(resetPassword.this, MainActivity.class);
                            startActivity(login);
                            finish();
                        }
                    }
                    else{
                        Toast.makeText(resetPassword.this, "Fill Confirm Password", Toast.LENGTH_SHORT).show();
                    }
                }
                else {
                    Toast.makeText(resetPassword.this, "Enter New Password", Toast.LENGTH_SHORT).show();
                }

            }
        });

    }
}