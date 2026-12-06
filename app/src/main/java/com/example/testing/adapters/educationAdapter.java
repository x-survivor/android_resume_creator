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
import com.example.testing.UserDashboard;
import com.example.testing.models.detailsClass;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.FirebaseDatabase;

public class educationAdapter extends FirebaseRecyclerAdapter<detailsClass, educationAdapter.educationViewHolder> {

    String userID;

    Activity currentActivity;


    public educationAdapter(@NonNull FirebaseRecyclerOptions<detailsClass> options, String userID, Activity activity) {
        super(options);
        this.userID = userID;
        this.currentActivity = activity;
    }

    @Override
    protected void onBindViewHolder(@NonNull educationViewHolder holder, final int position, @NonNull detailsClass model) {
        holder.org.setText(model.getOrganization());
        holder.acomp.setText(model.getAccomplishment());
        holder.from.setText(model.getFrom());
        holder.to.setText(model.getTo());

        if (model.getTo().length() > 5){
            holder.to.setTextSize(10);
        }

        if (currentActivity instanceof UserDashboard){
            holder.edit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent edit = new Intent(v.getContext(), com.example.testing.edit.class);
                    edit.putExtra("userID", userID);
                    edit.putExtra("Parent", getRef(position).getParent().getKey());
                    edit.putExtra("ref", getRef(position).getKey());
                    edit.putExtra("org", model.getOrganization());
                    edit.putExtra("acomp", model.getAccomplishment());
                    edit.putExtra("from", model.getFrom());
                    edit.putExtra("to", model.getTo());
                    v.getContext().startActivity(edit);

                }
            });

            holder.delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    FirebaseDatabase.getInstance().getReference().child("users").child(userID).child("resume")
                            .child("education").child(getRef(position).getKey()).removeValue();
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
    public educationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.details_item, parent, false);
        return new educationViewHolder(v);
    }

    public static class educationViewHolder extends RecyclerView.ViewHolder {
        TextView org, acomp, from, to;
        ImageView edit, delete;
        public educationViewHolder(@NonNull View itemView) {
            super(itemView);

            org = itemView.findViewById(R.id.org);
            acomp = itemView.findViewById(R.id.accomp);
            from = itemView.findViewById(R.id.from);
            to = itemView.findViewById(R.id.to);

            edit = itemView.findViewById(R.id.updateEdu);
            delete = itemView.findViewById(R.id.deleteEntry);
        }
    }
}
