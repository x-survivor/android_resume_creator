package com.example.testing;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.Toast;

import com.example.testing.adapters.AdapterClass;
import com.example.testing.companyActivities.companyPreview;
import com.example.testing.interfaces.onItemClick;
import com.example.testing.models.HelperClass;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;

public class search extends AppCompatActivity implements onItemClick {

    RecyclerView recyle;
    String Useremail;
    String userID, childRef;
    DatabaseReference db, db1;
    AdapterClass adapter;
    RadioButton users, companies;
    ArrayList<HelperClass> list;
    ArrayList<String> image;
    SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        recyle = findViewById(R.id.recyclerView);
        users = findViewById(R.id.users);
        companies = findViewById(R.id.companies);

        db = FirebaseDatabase.getInstance().getReference("users");
        db1 = FirebaseDatabase.getInstance().getReference("company");
        recyle.setHasFixedSize(true);
        recyle.setLayoutManager(new LinearLayoutManager(this));
        Intent userEmail = getIntent();
        Useremail = userEmail.getStringExtra("email");
        if (Useremail != null && Useremail.contains("@")) {
            String[] parts = Useremail.split("@");
            userID = parts[0];
        }
        data();
        users.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                list.clear();
                data();
            }
        });
        companies.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                list.clear();
                companyData();
            }
        });

        Intent companyIntent = getIntent();
        int sValue = companyIntent.getIntExtra("company", 0);

        list = new ArrayList<>();
        adapter = new AdapterClass(this, userID, list, image, this);
        recyle.setAdapter(adapter);

        searchView = findViewById(R.id.search);

        // Set up the search functionality for the SearchView
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // Handle search query submission if needed

                return false;
            }
            @Override
            public boolean onQueryTextChange(String newText) {

                // Filter the data based on the search query and update the RecyclerView
                filterData(newText);
                return true;
            }
        });

    }

    private void filterData(String query) {
        ArrayList<HelperClass> filteredList = new ArrayList<>();
        if(query.isEmpty()){
            list.clear();
            if (users.isChecked()){
                list.clear();
                data();
            }
            if(companies.isChecked()){
                list.clear();
                companyData();
            }
        }
        else{
            for (HelperClass helperClass : list) {
                if (helperClass.getName().toLowerCase().contains(query.toLowerCase())) {
                    filteredList.add(helperClass);
                }
            }
        }
        adapter.setData(filteredList); // Update the RecyclerView with the filtered data
    }

    private void data() {
        String email = getIntent().getStringExtra("email");
        db.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Load all data initially
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    HelperClass helperClass = dataSnapshot.getValue(HelperClass.class);
                    if (helperClass.getEmail() != null){
                        if(!helperClass.getEmail().equals(email)){
                            list.add(helperClass);
//                            String imageUri = dataSnapshot.child(userID).child("resume").child("info")
//                                    .child("image").getValue(String.class);
//                            image.add(imageUri);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle database error
            }
        });
    }
    private void companyData() {
        String email = getIntent().getStringExtra("companyEmail");
        db1.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Load all data initially
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    HelperClass helperClass = dataSnapshot.getValue(HelperClass.class);
                    if (helperClass.getEmail() != null){
                        if(!helperClass.getEmail().equals(email)){
                            list.add(helperClass);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle database error
            }
        });
    }

    @Override
    public void onItemClicked(int position, String email, String name) {


        if (users.isChecked()){
            childRef = "users";
            Intent preview = new Intent(search.this, profileView.class);
            preview.putExtra("childRef", childRef);
            preview.putExtra("email", email);
            startActivity(preview);
        }
        else if (companies.isChecked()){
            childRef = "company";
            Intent companyPreview = new Intent(search.this, companyPreview.class);
            companyPreview.putExtra("companyName", name);
            startActivity(companyPreview);
        }

    }
}
