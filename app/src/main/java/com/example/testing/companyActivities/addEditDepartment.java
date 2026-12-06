package com.example.testing.companyActivities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.example.testing.R;
import com.example.testing.models.departmentModel;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class addEditDepartment extends AppCompatActivity {

    TextInputLayout name, type, numberOfEmployees;
    Button submit, cancel;
    DatabaseReference db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_department);

        name = findViewById(R.id.name);
        type = findViewById(R.id.type);
        numberOfEmployees = findViewById(R.id.numberOfEmployees);
        submit = findViewById(R.id.submit);
        cancel = findViewById(R.id.cancel);

        db = FirebaseDatabase.getInstance().getReference();

        String companyName = getIntent().getStringExtra("companyName");
        String departmentName = getIntent().getStringExtra("departmentName");
        String edit = getIntent().getStringExtra("edit");

        if(edit != null && !edit.isEmpty()){
            assert companyName != null;
            assert departmentName != null;
            db.child("company").child(companyName).child("departments").child(departmentName).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()){
                        name.getEditText().setText(snapshot.child("name").getValue(String.class));
                        type.getEditText().setText(snapshot.child("type").getValue(String.class));
                        numberOfEmployees.getEditText().setText(snapshot.child("numberOfEmployees").getValue(String.class));
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                }
            });
        }
        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String dName = name.getEditText().getText().toString();
                String dType = type.getEditText().getText().toString();
                String dnumberOfEmployee = numberOfEmployees.getEditText().getText().toString();

                if (!dName.isEmpty() && !dType.isEmpty() && !dnumberOfEmployee.isEmpty()){
                    departmentModel model = new departmentModel(dName, dType, dnumberOfEmployee);
                    assert companyName != null;
                    db.child("company").child(companyName).child("departments").orderByChild("name").equalTo(dName).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()){
                                Toast.makeText(addEditDepartment.this, "Department with this name already Exists", Toast.LENGTH_SHORT).show();
                            }
                            else {
                                String key = db.child("company").child(companyName).child("departments").push().getKey();
                                assert key != null;
                                db.child("company").child(companyName).child("departments").child(key).setValue(model).addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void unused) {
                                        Toast.makeText(addEditDepartment.this, "Success", Toast.LENGTH_SHORT).show();
                                        finish();
                                    }
                                }).addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        Toast.makeText(addEditDepartment.this, "Failed", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {

                        }
                    });
                }
                else {
                    Toast.makeText(addEditDepartment.this, "Fill all fields", Toast.LENGTH_SHORT).show();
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