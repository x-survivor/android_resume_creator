package com.example.testing.adapters;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.testing.R;
import com.example.testing.companyActivities.addEditEmployees;
import com.example.testing.models.employeeModel;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.squareup.picasso.Picasso;
import java.io.Serializable;

public class employeeAdapter  extends FirebaseRecyclerAdapter<employeeModel, employeeAdapter.employeeViewHolder> {

    String userID;
    String companyName, context;
    Activity activity;
    public employeeAdapter(@NonNull FirebaseRecyclerOptions<employeeModel> options, String companyName, String context, Activity activity) {
        super(options);
        this.companyName = companyName;
        this.context = context;
        this.activity = activity;
    }

    @Override
    protected void onBindViewHolder(@NonNull employeeViewHolder holder, final int position, @NonNull employeeModel model) {
        if (context.equals(model.getStatus())){
            holder.name.setText(model.getName());
            holder.cnic.setText(model.getCnic());
            holder.email.setText(model.getEmail());
            holder.status.setText(model.getStatus());
            holder.contact.setText(model.getContact());
            holder.dob.setText(model.getDob());
            String imageUri = model.getImage();
            if (imageUri != null){
                Picasso.get().load(model.getImage()).into(holder.profile);
            }
            if (!model.getEmail().isEmpty()){
                if (model.getEmail().contains("@")){
                    String[] parts = model.getEmail().split("@");
                    userID = parts[0];
                }
            }

            holder.edit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Intent edit = new Intent(v.getContext(), addEditEmployees.class);
                    edit.putExtra("userID", getRef(position).getKey());
                    edit.putExtra("context", context);
                    edit.putExtra("companyName", companyName);
                    edit.putExtra("edit", "edit");
                    v.getContext().startActivity(edit);
                }
            });
            holder.delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(activity, getRef(position).getKey(), Toast.LENGTH_SHORT).show();
                    FirebaseDatabase.getInstance().getReference().child("company").child(companyName).child(context).child(getRef(position).getKey()).removeValue();
                    FirebaseStorage.getInstance().getReference().child(companyName).child(getRef(position).getKey()).delete();
                }
            });
        }
        else {
            holder.itemView.setVisibility(View.GONE);
        }
    }

    @NonNull
    @Override
    public employeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.display_emlpoyee, parent, false);
        return new employeeViewHolder(v);
    }

    public static class employeeViewHolder extends RecyclerView.ViewHolder{
        ImageView profile, edit, delete;
        TextView name, email, cnic, status, dob, contact;
        public employeeViewHolder(@NonNull View itemView) {
            super(itemView);


            name = itemView.findViewById(R.id.name);
            email = itemView.findViewById(R.id.email);
            cnic = itemView.findViewById(R.id.cnic);
            status = itemView.findViewById(R.id.status);
            contact = itemView.findViewById(R.id.contact);
            dob = itemView.findViewById(R.id.dob);
            profile = itemView.findViewById(R.id.profile);
            edit = itemView.findViewById(R.id.edit);
            delete = itemView.findViewById(R.id.delete);

        }
    }
}
