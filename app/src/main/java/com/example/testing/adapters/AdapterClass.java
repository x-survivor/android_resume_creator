package com.example.testing.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.testing.models.HelperClass;
import com.example.testing.R;
import com.example.testing.interfaces.onItemClick;

import java.util.ArrayList;

public class AdapterClass extends RecyclerView.Adapter<AdapterClass.MyViewHolder> {

    Context contxt;
    String userID;

    ArrayList<HelperClass> list;

    ArrayList<String> image;

    onItemClick click;


    public AdapterClass(Context contxt, String userID, ArrayList<HelperClass> List, ArrayList<String> image, onItemClick click) {
        this.contxt = contxt;
        this.userID = userID;
        this.list = List;
        this.click = click;
        this.image = image;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(contxt).inflate(R.layout.item, parent, false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        HelperClass helperClass = list.get(position);
        holder.Name.setText(helperClass.getName());
        holder.Email.setText(helperClass.getEmail());
        if (Integer.parseInt(String.valueOf(holder.Email.length())) >= 10){
            holder.Email.setTextSize(12);
        }
//        Picasso.get().load(image.get(position)).into(holder.imageView);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (click != null){
                    int pos = holder.getAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION){
                        click.onItemClicked(pos, helperClass.getEmail(), helperClass.getName());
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

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        TextView Name, Email;
        ImageView imageView;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            Name = itemView.findViewById(R.id.firstName);
            Email = itemView.findViewById(R.id.lastName);
            imageView = itemView.findViewById(R.id.imageView);
        }
    }
}
