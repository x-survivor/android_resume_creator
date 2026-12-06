package com.example.testing.companyActivities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;

import com.example.testing.R;
import com.example.testing.adapters.departmentsAdapter;
import com.example.testing.models.departmentModel;
import com.example.testing.models.employeeModel;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class departments extends AppCompatActivity {

    LinearLayout add;
    RecyclerView recyclerView;
    departmentsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_departments);

        add = findViewById(R.id.add);
        recyclerView = findViewById(R.id.recyclerView);
        String companyName = getIntent().getStringExtra("companyName");

        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent add_update = new Intent(departments.this, addEditDepartment.class);
                add_update.putExtra("companyName", companyName);
                startActivity(add_update);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));
        assert companyName != null;
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("company").child(companyName).child("departments");
        FirebaseRecyclerOptions<departmentModel> options = new FirebaseRecyclerOptions.Builder<departmentModel>().setQuery(ref, departmentModel.class).build();
        adapter = new departmentsAdapter(options, this, companyName);
        recyclerView.setAdapter(adapter);

    }

    @Override
    protected void onStart() {
        super.onStart();
        adapter.startListening();
    }

    @Override
    protected void onStop() {
        super.onStop();
        adapter.stopListening();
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