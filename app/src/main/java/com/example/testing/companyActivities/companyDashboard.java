package com.example.testing.companyActivities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.testing.R;
import com.example.testing.View_noLogin;
import com.example.testing.updateProfile;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class companyDashboard extends AppCompatActivity {

    TextView u, hrName, cEmail;
    ImageView btnS, btnU, logOut;
    DatabaseReference cDB;
    LinearLayout approveExp, working, former, interns, departments, products, illiterate;
    String email;
    int sValue = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_dashboard);


        //Firebase Connection
        cDB = FirebaseDatabase.getInstance().getReference("company");

        //Get all the elements by ID
        u = findViewById(R.id.dCompanyName);
        hrName = findViewById(R.id.hrName);
        btnU = findViewById(R.id.update);
        btnS = findViewById(R.id.search);
        cEmail = findViewById(R.id.email);
        approveExp = findViewById(R.id.approveExp);
        working = findViewById(R.id.working);
        former = findViewById(R.id.former);
        interns = findViewById(R.id.interns);
        logOut = findViewById(R.id.logout);
        illiterate = findViewById(R.id.illiterate);
        departments = findViewById(R.id.departments);
        products = findViewById(R.id.products);

        //Receive the company email from login activity
        Intent emailI = getIntent();
        String name = emailI.getStringExtra("name");


        //Read Values from Database
        assert name != null;
        cDB.child(name).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                final String name = snapshot.child("name").getValue(String.class);
                String hrname = snapshot.child("hrName").getValue(String.class);
                email = snapshot.child("email").getValue(String.class);
                u.setText(name);
                hrName.setText(hrname);
                cEmail.setText(email);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        approveExp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent approve = new Intent(companyDashboard.this, approveExp.class);
                approve.putExtra("name", u.getText());
                startActivity(approve);
            }
        });

        //Go to Update Profile Activity
        btnU.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent update = new Intent(companyDashboard.this, updateProfile.class);
                update.putExtra("name", name);
                update.putExtra("company", sValue);

                startActivity(update);
            }
        });

        //Go to Search Activity
        btnS.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent search = new Intent(companyDashboard.this, com.example.testing.search.class);
                search.putExtra("company", sValue);
                search.putExtra("companyEmail", cEmail.getText());
                startActivity(search);
            }
        });


        working.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent working = new Intent(companyDashboard.this, workingEmployees.class);
                working.putExtra("companyName", name);
                working.putExtra("context","working");
                startActivity(working);
            }
        });

        former.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent former = new Intent(companyDashboard.this, formerEmployees.class);
                former.putExtra("companyName", name);
                former.putExtra("context","former");
                startActivity(former);
            }
        });

        interns.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent interns = new Intent(companyDashboard.this, interns.class);
                interns.putExtra("companyName", name);
                interns.putExtra("context","interns");
                startActivity(interns);
            }
        });

        illiterate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent illiterate = new Intent(companyDashboard.this, illiterateEmployees.class);
                illiterate.putExtra("companyName", name);
                illiterate.putExtra("context","illiterate");
                startActivity(illiterate);
            }
        });

        departments.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent departments = new Intent(companyDashboard.this, com.example.testing.companyActivities.departments.class);
                departments.putExtra("companyName", name);
                startActivity(departments);
            }
        });


        logOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent logout = new Intent(companyDashboard.this, View_noLogin.class);
                startActivity(logout);
                finish();
            }
        });
        products.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent products = new Intent(companyDashboard.this, products.class);
                products.putExtra("companyName", name);
                startActivity(products);
            }
        });
    }
}