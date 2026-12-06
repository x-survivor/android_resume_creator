package com.example.testing;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.testing.adapters.educationAdapter;
import com.example.testing.adapters.expAdapter;
import com.example.testing.adapters.skillsAdapter;
import com.example.testing.companyActivities.approveExp;
import com.example.testing.models.detailsClass;
import com.example.testing.models.expModel;
import com.example.testing.models.skillsModel;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

public class profileView extends AppCompatActivity {

    TextView name, email, designation, description, contact, cnic, dob;
    String[] parts;
    String userEmail, userID, childReference;

    ImageView profileImage;

    RecyclerView edu, exp, skills, cert;

    educationAdapter eduAdapter, certAdapter;
    skillsAdapter adapterSkill;

    expAdapter adapterExp;

    DatabaseReference db;

    String utitle, ucontact, udescription, image, ucnic, udob;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_view);

        name = findViewById(R.id.profileName);
        email = findViewById(R.id.profileEmail);
        designation = findViewById(R.id.profileDesig);
        description = findViewById(R.id.description);
        contact = findViewById(R.id.profileCon);
        edu = findViewById(R.id.edu);
        exp = findViewById(R.id.exp);
        skills = findViewById(R.id.skills);
        cert = findViewById(R.id.cert);
        profileImage = findViewById(R.id.profileImage);
        cnic = findViewById(R.id.cnic);
        dob = findViewById(R.id.dob);

        edu.setLayoutManager(new approveExp.LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));
        exp.setLayoutManager(new approveExp.LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));
        skills.setLayoutManager(new approveExp.LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));
        cert.setLayoutManager(new approveExp.LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));

        db = FirebaseDatabase.getInstance().getReference();

        Intent uEmail = getIntent();
        userEmail = uEmail.getStringExtra("email");
        childReference = getIntent().getStringExtra("childRef");

        if (userEmail.contains("@")){
            parts = userEmail.split("@");
            userID = parts[0];
        }

        DatabaseReference profileView = db.child("users").child(userID).child("resume");

        DatabaseReference educationList = profileView.child("education");
        FirebaseRecyclerOptions<detailsClass> optionEdu = new FirebaseRecyclerOptions.Builder<detailsClass>().setQuery(educationList.orderByChild("from"), detailsClass.class).build();
        eduAdapter = new educationAdapter(optionEdu, userID, this);
        edu.setAdapter(eduAdapter);

        DatabaseReference certList = profileView.child("certifications");
        FirebaseRecyclerOptions<detailsClass> optionCert = new FirebaseRecyclerOptions.Builder<detailsClass>().setQuery(certList.orderByChild("from"), detailsClass.class).build();
        certAdapter = new educationAdapter(optionCert, userID, this);
        cert.setAdapter(certAdapter);

//        Populating the Skills List
        skills.setLayoutManager(new UserDashboard.LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));
        DatabaseReference skillRef = profileView.child("skills");
        FirebaseRecyclerOptions<skillsModel> optionSkills = new FirebaseRecyclerOptions.Builder<skillsModel>().setQuery(skillRef, skillsModel.class).build();
        adapterSkill = new skillsAdapter(optionSkills, userID, this);
        skills.setAdapter(adapterSkill);

        // Populating Experience List
        exp.setLayoutManager(new UserDashboard.LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));
        DatabaseReference expRef = profileView.child("experience");
        FirebaseRecyclerOptions<expModel> optionExp = new FirebaseRecyclerOptions.Builder<expModel>().setQuery(expRef, expModel.class).build();
        adapterExp = new expAdapter(optionExp, userID, this);
        exp.setAdapter(adapterExp);

        db.child(childReference).child(userID).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()){
                    String userName = snapshot.child("name").getValue(String.class);
                    name.setText(userName);
                    if (Integer.parseInt(String.valueOf(userEmail.length())) >= 10) {
                        email.setTextSize(12);
                    }
                    email.setText(userEmail);

                }
                else {
                    Toast.makeText(profileView.this, "Error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        profileView.child("info").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()){
                    utitle = snapshot.child("designation").getValue(String.class);
                    ucontact = snapshot.child("contact").getValue(String.class);
                    udescription = snapshot.child("description").getValue(String.class);
                    ucnic = snapshot.child("cnic").getValue(String.class);
                    udob = snapshot.child("dob").getValue(String.class);
                    image = snapshot.child("image").getValue(String.class);
                    setData();
                }
                else {

                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        eduAdapter.startListening();
        certAdapter.startListening();
        adapterSkill.startListening();
        adapterExp.startListening();
    }

    @Override
    protected void onStop() {
        super.onStop();
        eduAdapter.stopListening();
        certAdapter.stopListening();
        adapterSkill.stopListening();
        adapterExp.stopListening();
    }
    public void setData(){


        if (image != null && !image.isEmpty()){
            Picasso.get().load(image).into(profileImage);
        }

        if (utitle != null && !utitle.isEmpty()) {
            designation.setText(utitle);
        }else {
            designation.setText("Designation");
        }
        if (ucontact != null && !ucontact.isEmpty()) {
            contact.setText(ucontact);
        }else {
            contact.setText("Contact");
        }
        if (udescription != null && !udescription.isEmpty()) {
            description.setText(udescription);
        }else {
            description.setText("Decription");
        }
        if (ucnic != null && !ucnic.isEmpty()) {
            cnic.setText(ucnic);
        }else {
            cnic.setText("CNIC");
        }
        if (udob != null && !udob.isEmpty()) {
            dob.setText(udob);
        }else {
            dob.setText("Date of Birth");
        }
    }

    public static class LinearLayoutManagerWrapper extends LinearLayoutManager {

        public LinearLayoutManagerWrapper(Context context) {
            super(context);
        }

        public LinearLayoutManagerWrapper(Context context, int orientation, boolean reverseLayout) {
            super(context, orientation, reverseLayout);
        }

        public LinearLayoutManagerWrapper(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
            super(context, attrs, defStyleAttr, defStyleRes);
        }

        @Override
        public boolean supportsPredictiveItemAnimations() {
            return false;
        }
    }
}