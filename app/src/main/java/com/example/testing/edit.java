package com.example.testing;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.example.testing.models.detailsClass;
import com.example.testing.models.expApprovalModel;
import com.example.testing.models.expModel;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class edit extends AppCompatActivity {

    String userID,org, acomp, from, to;

    TextInputLayout editOrg, editAccomp, editFrom, editTo;
    Button addData, cancel;

    DatabaseReference db, compDB;
    String ref, parent, name, email;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit);

        db = FirebaseDatabase.getInstance().getReference("users");
        compDB = FirebaseDatabase.getInstance().getReference("company");

        userID = getIntent().getStringExtra("userID");

        name = getIntent().getStringExtra("name");
        email = getIntent().getStringExtra("email");

        org = getIntent().getStringExtra("org");
        acomp = getIntent().getStringExtra("acomp");
        from = getIntent().getStringExtra("from");
        to = getIntent().getStringExtra("to");

        ref = getIntent().getStringExtra("ref");
        parent = getIntent().getStringExtra("Parent");

        editOrg = findViewById(R.id.editOrg);
        editAccomp = findViewById(R.id.editAccomp);
        editFrom = findViewById(R.id.editFrom);
        editTo = findViewById(R.id.editTo);

        addData = findViewById(R.id.addData);
        cancel = findViewById(R.id.cancel);

        editOrg.getEditText().setText(org);
        editAccomp.getEditText().setText(acomp);
        editFrom.getEditText().setText(from);
        editTo.getEditText().setText(to);


        addData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newOrg = editOrg.getEditText().getText().toString();
                String newAccomp = editAccomp.getEditText().getText().toString();
                String newFrom = editFrom.getEditText().getText().toString();
                String newTo = editTo.getEditText().getText().toString();
                if (isValidInput(newOrg) && isValidInput(newAccomp) && isValidInput(newFrom) && isValidInput(newTo)){
                    detailsClass d = new detailsClass(newOrg, newAccomp, newFrom, newTo);
                    if (parent.equals("experience")){
                        expModel e = new expModel(newOrg, newAccomp, newFrom, newTo, false);
                        expApprovalModel exp = new expApprovalModel(name, email, e);
                        compDB.child(newOrg).child("experience approval").child(ref).setValue(exp);
                    }
                    db.child(userID).child("resume").child(parent).child(ref).setValue(d).addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            Toast.makeText(edit.this, "Update Success", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Toast.makeText(edit.this, "Failed to Update Data", Toast.LENGTH_SHORT).show();
                        }
                    });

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
    private boolean isValidInput(String input) {

        return !TextUtils.isEmpty(input);
    }
}