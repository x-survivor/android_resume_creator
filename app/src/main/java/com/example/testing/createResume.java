package com.example.testing;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.testing.models.createResumeModel;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;


public class createResume extends AppCompatActivity {

    TextInputLayout contact, address, userName, userEmail, description, designation, cnic, dob;
    Button submit, cCancel;
    ImageView imageView;

    String userId, context, imageUri;

    DatabaseReference sDB;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.create_resume);

        userName = findViewById(R.id. userName);
        userEmail = findViewById(R.id.userEmail);
        contact = findViewById(R.id.contact);
        address = findViewById(R.id.address);
        description = findViewById(R.id.descript);
        designation = findViewById(R.id.designation);
        cnic = findViewById(R.id.cnic);
        dob = findViewById(R.id.dob);

        submit = findViewById(R.id.submit);
        cCancel = findViewById(R.id.cancel);
        imageView = findViewById(R.id.imageView);

        userId = getIntent().getStringExtra("userId");
        context = getIntent().getStringExtra("context");

        sDB = FirebaseDatabase.getInstance().getReference(context);
        DatabaseReference resumeRef = sDB.child(userId).child("resume");

        resumeRef.child("info").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()){
                    contact.getEditText().setText(snapshot.child("contact").getValue(String.class));
                    address.getEditText().setText(snapshot.child("address").getValue(String.class));
                    description.getEditText().setText(snapshot.child("description").getValue(String.class));
                    designation.getEditText().setText(snapshot.child("designation").getValue(String.class));
                    cnic.getEditText().setText(snapshot.child("cnic").getValue(String.class));
                    dob.getEditText().setText(snapshot.child("dob").getValue(String.class));
                    imageUri = snapshot.child("image").getValue(String.class);
                    Picasso.get().load(imageUri).into(imageView);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        sDB.child(userId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String name = snapshot.child("name").getValue(String.class);
                String email = snapshot.child("email").getValue(String.class);
                userName.getEditText().setText(name);
                userEmail.getEditText().setText(email);
                if (context.equals("users")){
                    userEmail.setEnabled(false);
                    userEmail.getEditText().setEnabled(false);
                }

                submit.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String name = userName.getEditText().getText().toString();
                        String email = userEmail.getEditText().getText().toString();
                        String userContact = contact.getEditText().getText().toString();
                        String userAddress = address.getEditText().getText().toString();
                        String descript = description.getEditText().getText().toString();
                        String desig = designation.getEditText().getText().toString();
                        String uCNIC = cnic.getEditText().getText().toString();
                        String uDOB = dob.getEditText().getText().toString();

                        description.getEditText().addTextChangedListener(new TextWatcher() {
                            @Override
                            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                            }

                            @Override
                            public void onTextChanged(CharSequence s, int start, int before, int count) {
                                description.setError(null);
                            }

                            @Override
                            public void afterTextChanged(Editable s) {

                            }
                        });
                        contact.getEditText().addTextChangedListener(new TextWatcher() {
                            @Override
                            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                            }

                            @Override
                            public void onTextChanged(CharSequence s, int start, int before, int count) {
                                contact.setError(null);
                            }

                            @Override
                            public void afterTextChanged(Editable s) {

                            }
                        });
                        if (!name.isEmpty() && !email.isEmpty() && !userContact.isEmpty() && !userAddress.isEmpty() && !descript.isEmpty() && !desig.isEmpty() && !uCNIC.isEmpty() && !uDOB.isEmpty()) {
                            if (context.equals("users")){

                                if (Integer.parseInt(String.valueOf(descript.length())) < 20 ){
                                    description.setError("Description should be longer than 20 letters & shorter than 200 letters");
                                }
                                else if (Integer.parseInt(String.valueOf(descript.length())) > 200 ){
                                    description.setError("Description should be longer than 20 letters & shorter than 200 letters");
                                }
                                else if (Integer.parseInt(String.valueOf(userContact.length())) < 11){
                                    contact.setError("Enter correct Contact");
                                }
                                else if (Integer.parseInt(String.valueOf(userContact.length())) > 13){
                                    contact.setError("Enter correct Contact");
                                }
                                else {
                                    createResumeModel data = new createResumeModel(userContact, userAddress, desig, descript, imageUri, uCNIC, uDOB);
                                    sDB.child(userId).child("resume").child("info").setValue(data);
                                    sDB.child(userId).child("name").setValue(name);
                                    Toast.makeText(createResume.this, "Data Inserted", Toast.LENGTH_SHORT).show();
                                    finish();
                                }




                            }
                        } else {
                            Toast.makeText(createResume.this, "Fill all fields", Toast.LENGTH_SHORT).show();
                        }

                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent upload = new Intent(createResume.this, upload.class);
                upload.putExtra("userid", userId);
                startActivity(upload);
            }
        });
//        submit.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                String name = userName.getEditText().getText().toString();
//                String email = userEmail.getEditText().getText().toString();
//                String userContact = contact.getEditText().getText().toString();
//                String userAddress = address.getEditText().getText().toString();
//                String descript = description.getEditText().getText().toString();
//                String desig = designation.getEditText().getText().toString();
//
//                description.getEditText().addTextChangedListener(new TextWatcher() {
//                    @Override
//                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
//
//                    }
//
//                    @Override
//                    public void onTextChanged(CharSequence s, int start, int before, int count) {
//                        description.setError(null);
//                    }
//
//                    @Override
//                    public void afterTextChanged(Editable s) {
//
//                    }
//                });
//                if (!name.isEmpty() && !email.isEmpty() && !userContact.isEmpty() && !userAddress.isEmpty() && !descript.isEmpty() && !desig.isEmpty()) {
//                    if (context.equals("users")){
//
//                        if (Integer.parseInt(String.valueOf(descript.length())) < 20 ){
//                            description.setError("Description should be longer than 20 letters & shorter than 200 letters");
//                            return;
//                        }
//                        else if (Integer.parseInt(String.valueOf(descript.length())) > 200 ){
//                            description.setError("Description should be longer than 20 letters & shorter than 200 letters");
//                            return;
//                        }
//                        else {
//                            createResumeModel data = new createResumeModel(userContact, userAddress, desig, descript);
//                            sDB.child(userId).child("resume").child("info").setValue(data);
//                            sDB.child(userId).child("name").setValue(name);
//                        }
//
//
//
//
//                    }
//                } else {
//                    Toast.makeText(createResume.this, "Fill all fields", Toast.LENGTH_SHORT).show();
//                }
//
//            }
//        });
        cCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}
