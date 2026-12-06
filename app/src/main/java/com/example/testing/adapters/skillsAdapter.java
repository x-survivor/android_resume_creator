package com.example.testing.adapters;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.testing.R;
import com.example.testing.UserDashboard;
import com.example.testing.editSkill;
import com.example.testing.models.skillsModel;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.FirebaseDatabase;

public class skillsAdapter extends FirebaseRecyclerAdapter<skillsModel, skillsAdapter.skillsVIewHolder> {
    Activity currentActivity ;
    String userID;
    public skillsAdapter(@NonNull FirebaseRecyclerOptions<skillsModel> options, String userID, Activity activity) {
        super(options);
        this.userID = userID;
        this.currentActivity = activity;
    }

    @Override
    protected void onBindViewHolder(@NonNull skillsVIewHolder holder, final int position, @NonNull skillsModel model) {

        holder.skill.setText(model.getSkill());
        holder.progressBar.setProgress(Integer.parseInt(model.getProgress()));

        if (currentActivity instanceof UserDashboard){
            holder.edit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent edit = new Intent(v.getContext(), editSkill.class);
                    edit.putExtra("userID", userID);
                    edit.putExtra("ref", getRef(position).getKey());
                    edit.putExtra("skill", model.getSkill());
                    edit.putExtra("progress", model.getProgress());
                    v.getContext().startActivity(edit);
                }
            });

            holder.delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    FirebaseDatabase.getInstance().getReference().child("users").child(userID).child("resume")
                            .child("skills").child(getRef(position).getKey()).removeValue();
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
    public skillsVIewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.skills_item, parent, false);
        return new skillsVIewHolder(v);
    }

    public static class skillsVIewHolder extends RecyclerView.ViewHolder{

        TextView skill;
        ProgressBar progressBar;
        ImageView edit, delete;
       public skillsVIewHolder(@NonNull View itemView) {
           super(itemView);

           skill = itemView.findViewById(R.id.skill);
           progressBar = itemView.findViewById(R.id.progressBar);

           edit = itemView.findViewById(R.id.edit);
           delete = itemView.findViewById(R.id.deleteEntry);
       }
   }
}
