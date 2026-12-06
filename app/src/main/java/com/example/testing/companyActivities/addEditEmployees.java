package com.example.testing.companyActivities;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.testing.R;
import com.example.testing.models.employeeModel;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.squareup.picasso.Picasso;

import java.io.Serializable;

public class addEditEmployees extends AppCompatActivity {
    ActivityResultLauncher<String> launcher;
    TextInputLayout name, contact, dob, email, cnic, status;
    ImageView profileImage;
    Button submit, cancel;
    DatabaseReference db;
    StorageReference storage;
    String image, userID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_edit_employee);

        name = findViewById(R.id.name);
        contact = findViewById(R.id.contact);
        dob = findViewById(R.id.dob);
        email = findViewById(R.id.email);
        cnic = findViewById(R.id.cnic);
        status = findViewById(R.id.status);
        submit = findViewById(R.id.submit);
        cancel = findViewById(R.id.cancel);
        profileImage = findViewById(R.id.profileImage);
        String companyName = getIntent().getStringExtra("companyName");
        String context = getIntent().getStringExtra("context");
        String edit = getIntent().getStringExtra("edit");
        userID = getIntent().getStringExtra("userID");
        assert context != null;
//        switch (context) {
//            case "working":
//                status.getEditText().setText("working");
//                status.setEnabled(false);
//                break;
//            case "former":
//                status.getEditText().setText("former");
//                status.setEnabled(false);
//                break;
//            case "interns":
//                status.getEditText().setText("interns");
//                status.setEnabled(false);
//                break;
//            case "illiterate":
//                status.getEditText().setText("illiterate");
//                status.setEnabled(false);
//                break;
//            default:
//                status.setEnabled(true);
//                break;
//        }

        assert companyName != null;
        db = FirebaseDatabase.getInstance().getReference().child("company").child(companyName);

        storage = FirebaseStorage.getInstance().getReference();

        if (edit != null && !edit.isEmpty()) {
            assert context != null;
            db.child(context).child(userID).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String pname = snapshot.child("name").getValue(String.class);
                        String pcontact = snapshot.child("contact").getValue(String.class);
                        String pdob = snapshot.child("dob").getValue(String.class);
                        String pemail = snapshot.child("email").getValue(String.class);
                        String pcnic = snapshot.child("cnic").getValue(String.class);
                        String pstatus = snapshot.child("status").getValue(String.class);
                        image = snapshot.child("image").getValue(String.class);

                    if (pname != null && !pname.isEmpty()) {
                        name.getEditText().setText(pname);
                    }


                    contact.getEditText().setText(pcontact);
                        dob.getEditText().setText(pdob);
                        email.getEditText().setText(pemail);
                        cnic.getEditText().setText(pcnic);
                        status.getEditText().setText(pstatus);
                       if (image != null){
                           Picasso.get().load(image).into(profileImage);
                       }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                }
            });
        }

        launcher = registerForActivityResult(new ActivityResultContracts.GetContent(), new ActivityResultCallback<Uri>() {
                @Override
                public void onActivityResult(Uri result) {
                    if (result != null) {
                        profileImage.setImageURI(result);

                        submit.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String uemail = email.getEditText().getText().toString();
                                if (!uemail.isEmpty()){
                                    if (uemail.contains("@")){
                                        String[] parts = uemail.split("@");
                                        userID = parts[0];
                                    }
                                    storage.child(companyName).child(userID).putFile(result).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                                        @Override
                                        public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                                            storage.child(companyName).child(userID).getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                                @Override
                                                public void onSuccess(Uri uri) {
                                                    image = uri.toString();
                                                    String newName = name.getEditText().getText().toString();
                                                    String newContact = contact.getEditText().getText().toString();
                                                    String newDob = dob.getEditText().getText().toString();
                                                    String newEmail = email.getEditText().getText().toString();
                                                    String newCnic = cnic.getEditText().getText().toString();
                                                    String newStatus = status.getEditText().getText().toString().toLowerCase();
                                                    String newImage = image;

                                                    employeeModel employee = new employeeModel(newName, newEmail, newImage, newContact, newStatus, newCnic, newDob);
                                                    if (!newName.isEmpty() && !newContact.isEmpty() && !newDob.isEmpty() && !newEmail.isEmpty() && !newCnic.isEmpty() && !newStatus.isEmpty()){

                                                        if (!newImage.isEmpty()){
                                                            assert context != null;
                                                            db.child(context).child(userID).setValue(null);
                                                            db.child(newStatus).child(userID).setValue(employee).addOnSuccessListener(new OnSuccessListener<Void>() {
                                                                @Override
                                                                public void onSuccess(Void unused) {
                                                                    Toast.makeText(addEditEmployees.this, "Success", Toast.LENGTH_SHORT).show();
                                                                    finish();
                                                                }
                                                            }).addOnFailureListener(new OnFailureListener() {
                                                                @Override
                                                                public void onFailure(@NonNull Exception e) {
                                                                    Toast.makeText(addEditEmployees.this, "Failed", Toast.LENGTH_SHORT).show();
                                                                }
                                                            });
                                                        }
                                                        else {
                                                            Toast.makeText(addEditEmployees.this, "Select an Image", Toast.LENGTH_SHORT).show();
                                                        }
                                                    }
                                                    else {
                                                        Toast.makeText(addEditEmployees.this, "Fill all Fields", Toast.LENGTH_SHORT).show();
                                                    }
                                                }
                                            });
                                        }
                                    }).addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            Toast.makeText(addEditEmployees.this, "Failed to upload image to Storage", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                }
                                else {
                                    email.setError("Email required to upload image");
                                }

                            }
                        });
                    } else {
                        Toast.makeText(addEditEmployees.this, "Failed to Select Image", Toast.LENGTH_SHORT).show();
                    }
                }
            });

        profileImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGallery();
            }
        });

        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newName = name.getEditText().getText().toString();
                String newContact = contact.getEditText().getText().toString();
                String newDob = dob.getEditText().getText().toString();
                String newEmail = email.getEditText().getText().toString();
                String newCnic = cnic.getEditText().getText().toString();
                String newStatus = status.getEditText().getText().toString();
                String newImage = image;

                employeeModel employee = new employeeModel(newName, newEmail, newImage, newContact, newStatus, newCnic, newDob);
                if (!newName.isEmpty() && !newContact.isEmpty() && !newDob.isEmpty() && !newEmail.isEmpty() && !newCnic.isEmpty() && !newStatus.isEmpty()){

                    if (newImage != null){
                        assert context != null;
                        db.child(context).child(userID).setValue(null);
                        db.child(newStatus).child(userID).setValue(employee).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                Toast.makeText(addEditEmployees.this, "Inserted", Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Toast.makeText(addEditEmployees.this, "Failed", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                    else {
                        Toast.makeText(addEditEmployees.this, "Select an Image", Toast.LENGTH_SHORT).show();
                    }
                }
                else {
                    Toast.makeText(addEditEmployees.this, "Fill all Fields", Toast.LENGTH_SHORT).show();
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

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        launcher.launch("image/*");
    }
}
