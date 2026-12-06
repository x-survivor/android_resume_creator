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
import com.example.testing.models.expModel;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class expAdapter extends FirebaseRecyclerAdapter<expModel, expAdapter.expViewHolder> {

    Activity currentActivity ;

    String userID;
    String name, email;
    public expAdapter(@NonNull FirebaseRecyclerOptions<expModel> options, String userID, Activity activity) {
        super(options);
        this.userID = userID;
        this.currentActivity = activity;
    }

    @Override
    protected void onBindViewHolder(@NonNull expViewHolder holder, final int position, @NonNull expModel model) {

        holder.org.setText(model.getOrganization());
        holder.acomp.setText(model.getAccomplishment());
        holder.from.setText(model.getFrom());
        holder.to.setText(model.getTo());
        if (model.getTo().equals("Intern")){
            holder.from.setVisibility(View.GONE);
        }
        else {
            holder.from.setVisibility(View.VISIBLE);
        }

        if (model.isApprove()){
            holder.approval.setImageResource(R.drawable.approved);
        }

        if (model.getTo().length() > 5){
            holder.to.setTextSize(10);
        }
        DatabaseReference uDB = FirebaseDatabase.getInstance().getReference().child("users").child(userID);
        uDB.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                name = snapshot.child("name").getValue(String.class);
                email = snapshot.child("email").getValue(String.class);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        if (currentActivity instanceof UserDashboard){
            holder.edit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Intent edit = new Intent(v.getContext(), com.example.testing.edit.class);
                    edit.putExtra("name", name);
                    edit.putExtra("email", email);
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
                            .child("experience").child(getRef(position).getKey()).removeValue();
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
    public expViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.exp_item, parent, false);
        return new expViewHolder(v);
    }

    public static class expViewHolder extends RecyclerView.ViewHolder{

        TextView org, acomp, from, to;

        ImageView edit, delete, approval;
        public expViewHolder(@NonNull View itemView) {
            super(itemView);

            org = itemView.findViewById(R.id.org);
            acomp = itemView.findViewById(R.id.accomp);
            from = itemView.findViewById(R.id.from);
            to = itemView.findViewById(R.id.to);

            edit = itemView.findViewById(R.id.editExp);
            delete = itemView.findViewById(R.id.deleteEntry);
            approval = itemView.findViewById(R.id.approval);
        }
    }
}
