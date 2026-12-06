package com.example.testing;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.testing.models.productModel;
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

public class addEditProducts extends AppCompatActivity {
    ActivityResultLauncher<String> launcher;
    ImageView productImage;
    TextInputLayout name, description;
    CheckBox product, service;
    Button submit, cancel;
    String type, imageURL;
    DatabaseReference db, context;
    StorageReference storage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_products);

        productImage = findViewById(R.id.productImage);
        name = findViewById(R.id.name);
        description = findViewById(R.id.description);
        product = findViewById(R.id.products);
        service = findViewById(R.id.service);
        submit = findViewById(R.id.submit);
        cancel = findViewById(R.id.cancel);

        db = FirebaseDatabase.getInstance().getReference();
        storage = FirebaseStorage.getInstance().getReference();

        String companyName = getIntent().getStringExtra("companyName");
        String edit = getIntent().getStringExtra("edit");
        String key = getIntent().getStringExtra("key");

        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        product.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (product.isChecked()) {
                    type = "Product";
                    service.setChecked(false);
                }
            }
        });
        service.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                type = "Service";
                product.setChecked(false);
            }
        });


        if (edit != null && !edit.isEmpty()) {
            assert companyName != null;
            assert key != null;
            db.child("company").child(companyName).child("products").child(key).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        imageURL = snapshot.child("imageUrl").getValue(String.class);
                        name.getEditText().setText(snapshot.child("name").getValue(String.class));
                        description.getEditText().setText(snapshot.child("description").getValue(String.class));
                        type = snapshot.child("type").getValue(String.class);
                        assert type != null;
                        if (type.equals("Product")) {
                            product.setChecked(true);
                        } else if (type.equals("Service")) {
                            service.setChecked(true);
                        }
                        if (imageURL != null) {
                            productImage.setImageTintList(null);
                            Picasso.get().load(imageURL).into(productImage);
                        }
                        else {
                            Toast.makeText(addEditProducts.this, "ImageURL is null", Toast.LENGTH_SHORT).show();
                        }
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
                    productImage.setImageURI(result);
                    productImage.setImageTintList(null);
                    submit.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            Toast.makeText(addEditProducts.this, "Wait", Toast.LENGTH_SHORT).show();
                            assert companyName != null;
                            String key = db.push().getKey();
                            assert key != null;
                            storage.child(companyName).child("products").child(key).putFile(result).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                                @Override
                                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                                    storage.child(companyName).child("products").child(key).getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                        @Override
                                        public void onSuccess(Uri uri) {
                                            imageURL = uri.toString();
                                            String nName = name.getEditText().getText().toString();
                                            String dType = description.getEditText().getText().toString();
                                            String newImage = imageURL;
                                            context = db.child("company").child(companyName).child("products").child(key);

                                            productModel model = new productModel(nName, dType, type, newImage);
                                            if (!nName.isEmpty() && !dType.isEmpty()) {

                                                if (!newImage.isEmpty()) {
                                                    context.setValue(model).addOnSuccessListener(new OnSuccessListener<Void>() {
                                                        @Override
                                                        public void onSuccess(Void unused) {
                                                            Toast.makeText(addEditProducts.this, "Inserted", Toast.LENGTH_SHORT).show();
                                                            finish();
                                                        }
                                                    }).addOnFailureListener(new OnFailureListener() {
                                                        @Override
                                                        public void onFailure(@NonNull Exception e) {
                                                            Toast.makeText(addEditProducts.this, "Failed", Toast.LENGTH_SHORT).show();
                                                        }
                                                    });
                                                } else {
                                                    Toast.makeText(addEditProducts.this, "Select an Image", Toast.LENGTH_SHORT).show();
                                                }
                                            } else {
                                                Toast.makeText(addEditProducts.this, "Fill all Fields", Toast.LENGTH_SHORT).show();
                                            }
                                        }
                                    });
                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Toast.makeText(addEditProducts.this, "Failed to upload image to Storage", Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                    });
                } else {
                    Toast.makeText(addEditProducts.this, "Failed to Select Image", Toast.LENGTH_SHORT).show();
                }
            }
        });

        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String dName = name.getEditText().getText().toString();
                String dType = description.getEditText().getText().toString();
                String newImage = imageURL;
                if (!dName.isEmpty() && !dType.isEmpty() && !type.isEmpty()) {
                    productModel model = new productModel(dName, dType, type, newImage);
                    assert companyName != null;
                    if (newImage != null){
                        db.child("company").child(companyName).child("products").orderByChild("name").equalTo(dName).addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                if (snapshot.exists()) {
                                    Toast.makeText(addEditProducts.this, "Product with this name already Exists", Toast.LENGTH_SHORT).show();
                                } else {
                                    db.child("company").child(companyName).child("products").child(dName).setValue(model).addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void unused) {
                                            Toast.makeText(addEditProducts.this, "Success", Toast.LENGTH_SHORT).show();
                                            finish();
                                        }
                                    }).addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            Toast.makeText(addEditProducts.this, "Failed", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {

                            }
                        });
                    }
                    else{
                        Toast.makeText(addEditProducts.this, "Select an Image", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(addEditProducts.this, "Fill all fields", Toast.LENGTH_SHORT).show();
                }
            }
        });

        productImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkPermissionAndOpenGallery();
            }
        });

    }

    private void checkPermissionAndOpenGallery() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE) != getPackageManager().PERMISSION_GRANTED) {
            // Permission is not granted, request it
            launcher.launch("image/*");
        } else {
            // Permission already granted, open the gallery
            openGallery();
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        launcher.launch("image/*");
    }
}