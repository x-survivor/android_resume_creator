package com.example.testing;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.example.testing.models.skillsModel;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class editSkill extends AppCompatActivity {

    TextInputLayout skill, progress;
    Button update, cancel;
    String pSkill, pProgress, userID, ref;
    DatabaseReference db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_skill);
        db = FirebaseDatabase.getInstance().getReference("users");

        skill = findViewById(R.id.newSkill);
        progress = findViewById(R.id.newProgress);

        update = findViewById(R.id.addNewSKill);
        cancel = findViewById(R.id.cancel);

        pSkill = getIntent().getStringExtra("skill");
        pProgress = getIntent().getStringExtra("progress");
        userID = getIntent().getStringExtra("userID");
        ref = getIntent().getStringExtra("ref");

        skill.getEditText().setText(pSkill);
        progress.getEditText().setText(pProgress);

        update.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newSkill = skill.getEditText().getText().toString();
                String newProgress = progress.getEditText().getText().toString();

                progress.getEditText().addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        progress.setError(null);
                    }

                    @Override
                    public void afterTextChanged(Editable s) {

                    }
                });

                if (Integer.parseInt(newProgress) <= 100){
                    skillsModel d = new skillsModel(newSkill, newProgress);
                    db.child(userID).child("resume").child("skills").child(ref).setValue(d).addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            Toast.makeText(editSkill.this, "Skill Updated", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Toast.makeText(editSkill.this, "Failed to Update Skill", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                else {
                    progress.setError("Percentage cannot exceed 100");
                }
            }
        });

        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

    }
}