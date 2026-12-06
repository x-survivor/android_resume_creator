package com.example.testing.companyActivities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.os.Bundle;
import android.util.AttributeSet;
import android.widget.TextView;

import com.example.testing.R;
import com.example.testing.adapters.departmentsAdapter;
import com.example.testing.adapters.productAdapter;
import com.example.testing.models.departmentModel;
import com.example.testing.models.productModel;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class companyPreview extends AppCompatActivity {

    TextView companyName, hrName;

    RecyclerView productList, dList;

    DatabaseReference db;
    productAdapter productAdapter;
    departmentsAdapter departmentsAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_preview);

        companyName = findViewById(R.id.companyName);
        hrName = findViewById(R.id.hrName);

        productList = findViewById(R.id.productList);
        dList = findViewById(R.id.dList);

        String name = getIntent().getStringExtra("companyName");

        assert name != null;
        db = FirebaseDatabase.getInstance().getReference("company").child(name);

        db.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                companyName.setText(snapshot.child("name").getValue(String.class));
                hrName.setText(snapshot.child("hrName").getValue(String.class));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        productList.setLayoutManager(new LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));
        dList.setLayoutManager(new LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));
        DatabaseReference pRef = db.child("products");
        DatabaseReference dRef = db.child("departments");
        FirebaseRecyclerOptions<productModel> pOptions = new FirebaseRecyclerOptions.Builder<productModel>().setQuery(pRef, productModel.class).build();
        FirebaseRecyclerOptions<departmentModel> dOptions = new FirebaseRecyclerOptions.Builder<departmentModel>().setQuery(dRef, departmentModel.class).build();
        productAdapter = new productAdapter(pOptions, this, name);
        departmentsAdapter = new departmentsAdapter(dOptions, this, name);
        productList.setAdapter(productAdapter);
        dList.setAdapter(departmentsAdapter);
    }
    @Override
    protected void onStart() {
        super.onStart();
        productAdapter.startListening();
        departmentsAdapter.startListening();
    }

    @Override
    protected void onStop() {
        super.onStop();
        productAdapter.stopListening();
        departmentsAdapter.stopListening();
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