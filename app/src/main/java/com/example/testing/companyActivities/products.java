package com.example.testing.companyActivities;

import androidx.appcompat.app.AppCompatActivity;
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
import com.example.testing.adapters.productAdapter;
import com.example.testing.addEditProducts;
import com.example.testing.models.employeeModel;
import com.example.testing.models.productModel;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class products extends AppCompatActivity {

    ImageView add;

    RecyclerView products;
    DatabaseReference db;

    productAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        add = findViewById(R.id.add);
        products = findViewById(R.id.products);

        String companyName = getIntent().getStringExtra("companyName");

        assert companyName != null;
        db = FirebaseDatabase.getInstance().getReference("company").child(companyName).child("products");

        products.setLayoutManager(new LinearLayoutManagerWrapper(this, LinearLayoutManager.VERTICAL, false));
        FirebaseRecyclerOptions<productModel> options = new FirebaseRecyclerOptions.Builder<productModel>().setQuery(db, productModel.class).build();
        adapter = new productAdapter(options, this, companyName);
        products.setAdapter(adapter);

        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent add_update = new Intent(products.this, addEditProducts.class);
                add_update.putExtra("companyName", companyName);
                startActivity(add_update);
            }
        });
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