package com.example.testing;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.testing.adapters.educationAdapter;
import com.example.testing.adapters.expAdapter;
import com.example.testing.adapters.skillsAdapter;
import com.example.testing.models.detailsClass;
import com.example.testing.models.expApprovalModel;
import com.example.testing.models.expModel;
import com.example.testing.models.skillsModel;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

public class UserDashboard extends AppCompatActivity{

    TextView u, userEmail, title ,contact, address, description, cnic, dob;
    DatabaseReference sDB;
    ImageView btnU, addEdu, addSkill, btnS, logOut, profileImage, create, addExp, addCert;
    String userId;
    RecyclerView education, skillList, expList, certList;
    LinearLayout  deleteResume;

    String sTo, sFrom;

    educationAdapter adapterEdu, adapterCert;
    skillsAdapter adapterSkill;

    expAdapter adapterExp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        FirebaseApp.initializeApp(this);
        sDB = FirebaseDatabase.getInstance().getReference();


//      TextView findViewById
        u = findViewById(R.id.dUserName);
        userEmail = findViewById(R.id.userEmail);
        title = findViewById(R.id.dTitle);
        contact = findViewById(R.id.userContact);
        address = findViewById(R.id.address);
        description = findViewById(R.id.description);
        cnic = findViewById(R.id.cnic);
        dob = findViewById(R.id.dob);

//      ImageView findViewById
        btnU = findViewById(R.id.update);
        btnS = findViewById(R.id.search);
        logOut = findViewById(R.id.logout);
        addEdu = findViewById(R.id.addEdu);
        addSkill = findViewById(R.id.addSkill);
        addCert = findViewById(R.id.addCert);
        profileImage = findViewById(R.id.profileImage);
        create = findViewById(R.id.createResume);
        addExp = findViewById(R.id.addExp);

//      RecyclerView findViewById
        education = findViewById(R.id.eduList);
        skillList = findViewById(R.id.skillList);
        expList = findViewById(R.id.expList);
        certList = findViewById(R.id.certList);

//      Layout findViewById
        deleteResume = findViewById(R.id.deleteResume);


//      Getting email from Login Activity
        Intent name = getIntent();
        String email = name.getStringExtra("email");

        if (email != null) {
            userEmail.setText(email);
            if (email.contains("@")) {
                String[] parts = email.split("@");
                userId = parts[0];
            }
        }


        DatabaseReference resumeRef = sDB.child("users").child(userId).child("resume");

        //Set Name, Designation, Contact, Address, Description
        sDB.child("users").child(userId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String name = snapshot.child("name").getValue(String.class);

                if (name != null){
                    if (name.length() > 15){
                        u.setTextSize(15);
                    }
                }
                u.setText(name);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        resumeRef.child("info").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()){
                    String utitle = snapshot.child("designation").getValue(String.class);
                    String ucontact = snapshot.child("contact").getValue(String.class);
                    String uaddress = snapshot.child("address").getValue(String.class);
                    String udescription = snapshot.child("description").getValue(String.class);
                    String ucnic = snapshot.child("cnic").getValue(String.class);
                    String udob = snapshot.child("dob").getValue(String.class);
                    String image = snapshot.child("image").getValue(String.class);

                    if (image != null && !image.isEmpty()){
                        Picasso.get().load(image).into(profileImage);
                    }

                    if (utitle != null && !utitle.isEmpty()) {
                        title.setText(utitle);
                    }else {
                        title.setText("Designation");
                    }
                    if (ucontact != null && !ucontact.isEmpty()) {
                        contact.setText(ucontact);
                    }else {
                        contact.setText("Contact");
                    }
                    if (uaddress != null && !uaddress.isEmpty()) {
                        address.setText(uaddress);
                    }else {
                        address.setText("Address");
                    }
                    if (udescription != null && !udescription.isEmpty()) {
                        description.setText(udescription);
                    }else {
                        description.setText("Description");
                    }
                    if (ucnic != null && !ucnic.isEmpty()){
                        cnic.setText(ucnic);
                    }
                    else {
                        cnic.setText("CNIC");
                    }
                    if (udob != null && !udob.isEmpty()){
                        dob.setText(udob);
                    }
                    else {
                        dob.setText("Date of Birth");
                    }
                }
                else{
                    cnic.setText("CNIC");
                    dob.setText("Date of Birth");
                    contact.setText("Contact");
                    address.setText("Address");
                    description.setText("Description");
                    title.setText("Designation");
                }
                }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        //      Populating the Education List
        education.setLayoutManager(new LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));
        DatabaseReference ref = resumeRef.child("education");
        FirebaseRecyclerOptions<detailsClass> options = new FirebaseRecyclerOptions.Builder<detailsClass>().setQuery(ref.orderByChild("from"), detailsClass.class).build();
        adapterEdu = new educationAdapter(options, userId, this);
        education.setAdapter(adapterEdu);

//      Populating the Skills List
        skillList.setLayoutManager(new LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));
        DatabaseReference skillRef = resumeRef.child("skills");
        FirebaseRecyclerOptions<skillsModel> optionSkills = new FirebaseRecyclerOptions.Builder<skillsModel>().setQuery(skillRef, skillsModel.class).build();
        adapterSkill = new skillsAdapter(optionSkills, userId, this);
        skillList.setAdapter(adapterSkill);

        // Populating Experience List
        expList.setLayoutManager(new LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));
        DatabaseReference expRef = resumeRef.child("experience");
        FirebaseRecyclerOptions<expModel> optionExp = new FirebaseRecyclerOptions.Builder<expModel>().setQuery(expRef, expModel.class).build();
        adapterExp = new expAdapter(optionExp, userId, this);
        expList.setAdapter(adapterExp);

        //Populating Certifications List
        certList.setLayoutManager(new LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));
        DatabaseReference refCert = resumeRef.child("certifications");
        FirebaseRecyclerOptions<detailsClass> optionCert = new FirebaseRecyclerOptions.Builder<detailsClass>().setQuery(refCert.orderByChild("from"), detailsClass.class).build();
        adapterCert = new educationAdapter(optionCert, userId, this);
        certList.setAdapter(adapterCert);

        addEdu();
        addSkill();
        addExp();
        addCert();





        profileImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent uploadImage = new Intent(UserDashboard.this, upload.class);
                uploadImage.putExtra("userid", userId);
                startActivity(uploadImage);
            }
        });

        create.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent create = new Intent(UserDashboard.this, createResume.class);
                create.putExtra("userId", userId);
                create.putExtra("context", "users");
                startActivity(create);
            }
        });

        btnU.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent update = new Intent(UserDashboard.this, updateProfile.class);
                update.putExtra("email", email);
                startActivity(update);

            }
        });

        deleteResume.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sDB.child("users").child(userId).child("resume").setValue(null);
            }
        });


        btnS.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent search = new Intent(UserDashboard.this, search.class);
                search.putExtra("email", email);
                startActivity(search);
            }
        });
        logOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent logOut = new Intent(UserDashboard.this, MainActivity.class);
                startActivity(logOut);
                finish();
            }
        });


    }
    @Override
    protected void onStart() {
        super.onStart();
        adapterEdu.startListening();
        adapterSkill.startListening();
        adapterExp.startListening();
        adapterCert.startListening();
    }

    @Override
    protected void onStop() {
        super.onStop();
        adapterEdu.stopListening();
        adapterSkill.stopListening();
        adapterExp.stopListening();
        adapterCert.stopListening();
    }

    public void addEdu(){
        addEdu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                View view = LayoutInflater.from(UserDashboard.this).inflate(R.layout.add_education_or_experience, null);
                LinearLayout layout = findViewById(R.id.inflate);
                layout.addView(view);


                TextInputLayout org = view.findViewById(R.id.addOrg);
                TextInputLayout accomp = view.findViewById(R.id.addAccomp);
                TextInputLayout from = view.findViewById(R.id.addFrom);
                TextInputLayout to = view.findViewById(R.id.addTo);
                Button add, cancel;
                CheckBox check = view.findViewById(R.id.checkBox);
                add = view.findViewById(R.id.addData);
                cancel = view.findViewById(R.id.cancel);

                check.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        if (isChecked){
                            to.setEnabled(false);
                            to.getEditText().setEnabled(false);
                            sTo = "Continue";
                        }
                        else {
                            to.getEditText().setEnabled(true);
                            to.setEnabled(true);
                            sTo = to.getEditText().getText().toString();
                        }
                    }
                });
                add.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String sOrg = org.getEditText().getText().toString();
                        String sAccomp = accomp.getEditText().getText().toString();
                        String sFrom = from.getEditText().getText().toString();

                        if(!check.isChecked()){
                            sTo = to.getEditText().getText().toString();
                        }

                        if (!sOrg.isEmpty() && !sAccomp.isEmpty() && !sFrom.isEmpty() && !sTo.isEmpty()) {
                            detailsClass detailsClass = new detailsClass(sOrg, sAccomp, sFrom, sTo);

                            String key = sDB.child(userId).push().getKey();
                            if (key != null){
                                sDB.child("users").child(userId).child("resume").child("education").child(key).setValue(detailsClass);
                                Toast.makeText(UserDashboard.this, "Inserted", Toast.LENGTH_SHORT).show();
                                layout.removeAllViews();
                            }

                        } else {
                            Toast.makeText(UserDashboard.this, "Fill all fields", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

                cancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        layout.removeAllViews();
                    }
                });

            }
        });
    }
    public void addCert (){
        addCert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                View view = LayoutInflater.from(UserDashboard.this).inflate(R.layout.add_education_or_experience, null);
                LinearLayout layout = findViewById(R.id.inflateCert);
                layout.addView(view);


                TextInputLayout org = view.findViewById(R.id.addOrg);
                TextInputLayout accomp = view.findViewById(R.id.addAccomp);
                TextInputLayout from = view.findViewById(R.id.addFrom);
                TextInputLayout to = view.findViewById(R.id.addTo);
                Button add, cancel;
                CheckBox check = view.findViewById(R.id.checkBox);
                add = view.findViewById(R.id.addData);
                cancel = view.findViewById(R.id.cancel);

                check.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        if (isChecked){
                            to.setEnabled(false);
                            to.getEditText().setEnabled(false);
                            sTo = "Continue";
                        }
                        else {
                            to.getEditText().setEnabled(true);
                            to.setEnabled(true);
                            sTo = to.getEditText().getText().toString();
                        }
                    }
                });
                add.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String sOrg = org.getEditText().getText().toString();
                        String sAccomp = accomp.getEditText().getText().toString();
                        String sFrom = from.getEditText().getText().toString();

                        if(!check.isChecked()){
                            sTo = to.getEditText().getText().toString();
                        }

                        if (!sOrg.isEmpty() && !sAccomp.isEmpty() && !sFrom.isEmpty() && !sTo.isEmpty()) {
                            detailsClass detailsClass = new detailsClass(sOrg, sAccomp, sFrom, sTo);

                            String key = sDB.child(userId).push().getKey();
                            if (key != null){
                                sDB.child("users").child(userId).child("resume").child("certifications").child(key).setValue(detailsClass);
                                Toast.makeText(UserDashboard.this, "Inserted", Toast.LENGTH_SHORT).show();
                                layout.removeAllViews();
                            }

                        } else {
                            Toast.makeText(UserDashboard.this, "Fill all fields", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

                cancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        layout.removeAllViews();
                    }
                });

            }
        });
    }

    public  void addSkill (){
        addSkill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                View newSkill = LayoutInflater.from(UserDashboard.this).inflate(R.layout.add_skills, null);

                LinearLayout skillLayout = findViewById(R.id.inflateSkills);
                skillLayout.addView(newSkill);

                TextInputLayout newSkillInput = newSkill.findViewById(R.id.newSkill);
                TextInputLayout newProgressInput = newSkill.findViewById(R.id.newProgress);
                Button cancel, addNewSkill;
                cancel = newSkill.findViewById(R.id.cancel);
                addNewSkill = newSkill.findViewById(R.id.addNewSKill);

                cancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        skillLayout.removeAllViews();
                    }
                });

                addNewSkill.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String newSkill = newSkillInput.getEditText().getText().toString();
                        String newProgress = newProgressInput.getEditText().getText().toString();

                        newProgressInput.getEditText().addTextChangedListener(new TextWatcher() {
                            @Override
                            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                            }

                            @Override
                            public void onTextChanged(CharSequence s, int start, int before, int count) {

                                newProgressInput.setError(null);

                            }

                            @Override
                            public void afterTextChanged(Editable s) {

                            }
                        });

                        if (!newSkill.isEmpty() && !newProgress.isEmpty()){

                            if (Integer.parseInt(newProgress) <= 100){
                                skillsModel d = new skillsModel(newSkill, newProgress);
                                String key = sDB.push().getKey();
                                sDB.child("users").child(userId).child("resume").child("skills").child(key).setValue(d).addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void unused) {
                                        Toast.makeText(UserDashboard.this, "Skill Inserted", Toast.LENGTH_SHORT).show();
                                        skillLayout.removeAllViews();
                                    }
                                }).addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        Toast.makeText(UserDashboard.this, "Failed to Insert Skill", Toast.LENGTH_SHORT).show();
                                    }
                                });

                            }
                            else {
                                newProgressInput.setError("Percentage cannot exceed 100");
                            }
                        }
                    }
                });
            }
        });
    }

    public void addExp(){
        addExp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                View newExp = LayoutInflater.from(UserDashboard.this).inflate(R.layout.add_exp, null);
                LinearLayout layout = findViewById(R.id.inflateExp);
                layout.addView(newExp);

                TextInputLayout org = newExp.findViewById(R.id.addOrg);
                TextInputLayout accomp = newExp.findViewById(R.id.addAccomp);
                TextInputLayout from = newExp.findViewById(R.id.addFrom);
                TextInputLayout to = newExp.findViewById(R.id.addTo);
                Button add, cancel;
                CheckBox check = newExp.findViewById(R.id.checkBox);
                CheckBox intern = newExp.findViewById(R.id.intern);
                add = newExp.findViewById(R.id.addData);
                cancel = newExp.findViewById(R.id.cancel);
                org.setHint("Company Name (Case Sensitive)");

                check.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        if (isChecked){
                            to.setEnabled(false);
                            to.getEditText().setEnabled(false);
                            to.getEditText().setText("Continue");
                            from.getEditText().setText(null);
                            intern.setChecked(false);
                        }
                        else if (intern.isChecked()){
                            to.setEnabled(false);
                            to.getEditText().setEnabled(false);
                            to.getEditText().setText("Interns");
                            from.setVisibility(View.GONE);
                        }
                        else {
                            to.getEditText().setEnabled(true);
                            to.setEnabled(true);
                            sTo = to.getEditText().getText().toString();
                        }
                    }
                });
                intern.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        if (isChecked){
                            to.setEnabled(false);
                            to.getEditText().setEnabled(false);
                            from.setVisibility(View.GONE);
                            to.getEditText().setText("Intern");
                            from.getEditText().setText("null");
                            check.setChecked(false);
                        }
                        else if (check.isChecked()){
                            to.getEditText().setEnabled(false);
                            to.setEnabled(false);
                            from.setVisibility(View.VISIBLE);
                            from.getEditText().setText(null);
                            to.getEditText().setText("Continue");
                        }
                        else {
                            to.getEditText().setEnabled(true);
                            to.setEnabled(true);
                            from.setVisibility(View.VISIBLE);
                        }
                    }
                });
                add.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String sOrg = org.getEditText().getText().toString();
                        String sAccomp = accomp.getEditText().getText().toString();
                        sTo = to.getEditText().getText().toString();
                        sFrom = from.getEditText().getText().toString();

                        FirebaseDatabase.getInstance().getReference("company").child(sOrg).addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                if (snapshot.exists()){
                                    if (!sOrg.isEmpty() && !sAccomp.isEmpty() && !sFrom.isEmpty() && !sTo.isEmpty()) {
                                        expModel e = new expModel(sOrg, sAccomp, sFrom, sTo, false);
                                        expApprovalModel exp = new expApprovalModel((String) u.getText(), (String) userEmail.getText(), e);

                                        String key = sDB.child("users").child(userId).push().getKey();
                                        if (key != null){

                                            sDB.child("company").child(sOrg).child("experience approval").child(key).setValue(exp);

                                            sDB.child("users").child(userId).child("resume").child("experience").child(key).setValue(e);
                                            Toast.makeText(UserDashboard.this, "Inserted", Toast.LENGTH_SHORT).show();
                                            layout.removeAllViews();
                                        }

                                    } else {
                                        Toast.makeText(UserDashboard.this, "Fill all fields", Toast.LENGTH_SHORT).show();
                                    }
                                }
                                else {
                                    Toast.makeText(UserDashboard.this, "No company with this name exist in Database", Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {

                            }
                        });


                    }
                });

                cancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        layout.removeAllViews();
                    }
                });

            }
            });
    }
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        View v = getCurrentFocus();
        if (v instanceof EditText) {
            v.clearFocus();
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
        }
        return super.onTouchEvent(event);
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