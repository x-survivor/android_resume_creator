package com.example.testing.companyActivities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;

import com.example.testing.R;
import com.example.testing.adapters.employeeAdapter;
import com.example.testing.models.employeeModel;
import com.example.testing.models.skillsModel;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class workingEmployees extends AppCompatActivity {

    ImageView add;
    SearchView search;
    RecyclerView employees;
    employeeAdapter working;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_working_employees);

        add = findViewById(R.id.add);
//        search = findViewById(R.id.search);
        employees = findViewById(R.id.recyclerView);

        String companyName = getIntent().getStringExtra("companyName");


        employees.setLayoutManager(new LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));

        assert companyName != null;
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("company").child(companyName).child("working");
        FirebaseRecyclerOptions<employeeModel> options = new FirebaseRecyclerOptions.Builder<employeeModel>().setQuery(ref, employeeModel.class).build();
        working = new employeeAdapter(options, companyName, "working", this);
        employees.setAdapter(working);

        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent add_update = new Intent(workingEmployees.this, addEditEmployees.class);
                add_update.putExtra("companyName", companyName);
                add_update.putExtra("context", "working");
                startActivity(add_update);
            }
        });
    }
    @Override
    protected void onStart() {
        super.onStart();
        working.startListening();
    }

    @Override
    protected void onStop() {
        super.onStop();
        working.stopListening();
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