package com.example.testing.adapters;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.testing.R;
import com.example.testing.addEditProducts;
import com.example.testing.companyActivities.products;
import com.example.testing.models.productModel;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.squareup.picasso.Picasso;

public class productAdapter  extends FirebaseRecyclerAdapter<productModel, productAdapter.productViewHolder> {

    Activity activity;
    String companyName;
    public productAdapter(@NonNull FirebaseRecyclerOptions<productModel> options, Activity activity, String companyName) {
        super(options);
        this.companyName = companyName;
        this.activity = activity;
    }

    @Override
    protected void onBindViewHolder(@NonNull productViewHolder holder, final int position, @NonNull productModel model) {
        holder.name.setText(model.getName());
        holder.type.setText(model.getType());
        holder.description.setText(model.getDescription());
        if (model.getImageUrl() != null){
            holder.profile.setImageTintList(null);
        }
        Picasso.get().load(model.getImageUrl()).into(holder.profile);
        if (activity instanceof products){
            holder.edit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent edit = new Intent(v.getContext(), addEditProducts.class);
                    edit.putExtra("companyName", companyName);
                    edit.putExtra("key", getRef(position).getKey());
                    edit.putExtra("edit", "edit");
                    v.getContext().startActivity(edit);
                }
            });
            holder.delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    FirebaseDatabase.getInstance().getReference("company").child(companyName).child("products")
                            .child(getRef(position).getKey()).removeValue();
                    FirebaseStorage.getInstance().getReference("company").child(companyName).child("products")
                            .child(getRef(position).getKey()).delete();
                }
            });
        }
        else {
            holder.edit.setVisibility(View.GONE);
            holder.delete.setVisibility(View.GONE);
        }


    }

    @NonNull
    @Override
    public productViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_service_item, parent, false);
        return new productViewHolder(v);
    }

    public static class productViewHolder extends RecyclerView.ViewHolder{

        ImageView profile, edit, delete;

        TextView name, type, description;
        public productViewHolder(@NonNull View itemView) {
            super(itemView);

            profile = itemView.findViewById(R.id.profile);
            edit = itemView.findViewById(R.id.edit);
            delete = itemView.findViewById(R.id.delete);
            name = itemView.findViewById(R.id.name);
            type = itemView.findViewById(R.id.type);
            description = itemView.findViewById(R.id.description);
        }
    }
}
