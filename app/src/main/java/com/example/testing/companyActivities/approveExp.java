package com.example.testing.companyActivities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.os.Bundle;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.testing.R;
import com.example.testing.adapters.approveExpAdapter;
import com.example.testing.models.expApprovalModel;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class approveExp extends AppCompatActivity {

    ImageView add;

    RecyclerView recyclerView;

    DatabaseReference db;

    com.example.testing.adapters.approveExpAdapter approveExpAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_approve_exp);

        recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));

        String name = getIntent().getStringExtra("name");

        db = FirebaseDatabase.getInstance().getReference("company").child(name).child("experience approval");

        FirebaseRecyclerOptions<expApprovalModel> options = new FirebaseRecyclerOptions.Builder<expApprovalModel>().setQuery(db, expApprovalModel.class).build();
        approveExpAdapter = new approveExpAdapter(options, name);
        recyclerView.setAdapter(approveExpAdapter);


    }

    @Override
    protected void onStart() {
        super.onStart();
        approveExpAdapter.startListening();
    }

    @Override
    protected void onStop() {
        super.onStop();
        approveExpAdapter.stopListening();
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