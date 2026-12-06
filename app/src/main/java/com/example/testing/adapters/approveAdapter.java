package com.example.testing.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.testing.models.HelperClass;
import com.example.testing.R;
import com.example.testing.interfaces.RecyclerViewInterface;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class approveAdapter extends RecyclerView.Adapter<approveAdapter.ViewHolder> {
    Context contxt;
    ArrayList<HelperClass> list;

    RecyclerViewInterface Interface;

    DatabaseReference db = FirebaseDatabase.getInstance().getReference();

    String userID;

    public approveAdapter (Context contxt, ArrayList<HelperClass> list, RecyclerViewInterface Interface){
        this.contxt = contxt;
        this.list = list;
        this.Interface = Interface;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(contxt).inflate(R.layout.approve_account_item, parent, false);
        return  new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull approveAdapter.ViewHolder holder, int position) {
            HelperClass helperClass = list.get(position);
            holder.Name.setText(helperClass.getName());
            holder.Email.setText(helperClass.getEmail());
            holder.hrName.setText(helperClass.getHrName());

            holder.approve.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (Interface != null){
                        int pos = holder.getAdapterPosition();
                        if(pos != RecyclerView.NO_POSITION){
                            Interface.approve(pos, helperClass.getEmail());
                        }
                    }
                }
            });

            holder.reject.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (Interface != null){
                        int pos = holder.getAdapterPosition();
                        if(pos != RecyclerView.NO_POSITION){
                            Interface.reject(pos, helperClass.getEmail());
                        }
                    }
                }
            });

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (Interface != null){
                        int pos = holder.getAdapterPosition();
                        if (pos != RecyclerView.NO_POSITION){

                            Interface.onItemClick(pos, helperClass.getEmail());
                        }
                    }
                }
            });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }
    public void setData(ArrayList<HelperClass> newData) {
        list.clear();
        list.addAll(newData);
        notifyDataSetChanged();
    }



    public static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView profile;
        TextView Name, Email, hrName;

        Button reject, approve;

        public ViewHolder(View itemView){
            super(itemView);
            Name = itemView.findViewById(R.id.name);
            Email = itemView.findViewById(R.id.email);
            hrName = itemView.findViewById(R.id.hrName);
            reject = itemView.findViewById(R.id.reject);
            approve = itemView.findViewById(R.id.approve);
        }
    }
}
