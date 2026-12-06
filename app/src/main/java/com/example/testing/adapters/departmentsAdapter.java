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
import com.example.testing.companyActivities.addEditDepartment;
import com.example.testing.companyActivities.departments;
import com.example.testing.models.departmentModel;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.FirebaseDatabase;

public class departmentsAdapter extends FirebaseRecyclerAdapter<departmentModel, departmentsAdapter.departmentViewHolder> {

    Activity activity;
    String companyName;

    public departmentsAdapter(@NonNull FirebaseRecyclerOptions<departmentModel> options, Activity activity, String companyName) {
        super(options);
        this.activity = activity;
        this.companyName = companyName;
    }

    @Override
    protected void onBindViewHolder(@NonNull departmentViewHolder holder, final int position, @NonNull departmentModel model) {

        holder.name.setText("Name: " + model.getName());
        holder.type.setText(model.getType());
        holder.numberOfEmployees.setText("No. of Employees: "+model.getNumberOfEmployees());

        if (activity instanceof departments){
            holder.edit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent edit = new Intent(v.getContext(), addEditDepartment.class);
                    edit.putExtra("companyName", companyName);
                    edit.putExtra("departmentName", model.getName());
                    edit.putExtra("edit", "edit");
                    v.getContext().startActivity(edit);
                }
            });
            holder.delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    FirebaseDatabase.getInstance().getReference().child("company").child(companyName)
                            .child("departments").child(getRef(position).getKey()).removeValue();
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
    public departmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.department_item, parent, false);
        return new departmentViewHolder(v);
    }

    public class departmentViewHolder extends RecyclerView.ViewHolder{

        TextView name, type, numberOfEmployees;

        ImageView edit, delete;
        public departmentViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.name);
            type = itemView.findViewById(R.id.type);
            numberOfEmployees = itemView.findViewById(R.id.numberOfEmployees);

            edit = itemView.findViewById(R.id.edit);
            delete = itemView.findViewById(R.id.delete);
        }
    }
}
