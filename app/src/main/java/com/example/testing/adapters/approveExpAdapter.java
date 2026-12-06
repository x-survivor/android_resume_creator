package com.example.testing.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.testing.R;
import com.example.testing.models.employeeModel;
import com.example.testing.models.expApprovalModel;
import com.example.testing.profileView;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;

public class approveExpAdapter extends FirebaseRecyclerAdapter<expApprovalModel, approveExpAdapter.approveExpViewHolder> {

    String companyName;

    public approveExpAdapter(@NonNull FirebaseRecyclerOptions<expApprovalModel> options, String companyName) {
        super(options);
        this.companyName = companyName;
    }


    @Override
    protected void onBindViewHolder(@NonNull approveExpViewHolder holder, final int position, @NonNull expApprovalModel model) {


        holder.name.setText(model.getName());
        holder.email.setText(model.getEmail());
        if (holder.org != null) {
            holder.org.setText(model.getExpModel().getOrganization());
            holder.accomp.setText(model.getExpModel().getAccomplishment());
            if (!model.getExpModel().getTo().equals("Intern")) {
                holder.from.setText(model.getExpModel().getFrom());
            } else {
                holder.from.setVisibility(View.GONE);
            }
            holder.to.setText(model.getExpModel().getTo());
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent preview = new Intent(v.getContext(), profileView.class);
                preview.putExtra("email", model.getEmail());
                preview.putExtra("childRef", "users");
                v.getContext().startActivity(preview);
            }
        });


        holder.approve.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (model.getEmail().contains("@")) {
                    String[] parts = model.getEmail().split("@");
                    String userID = parts[0];
                    Boolean approve = true;
                    FirebaseDatabase.getInstance().getReference().child("users").child(userID).child("resume")
                            .child("experience").child(getRef(position).getKey()).child("approve").setValue(approve);
                    DatabaseReference companyEmployees = FirebaseDatabase.getInstance().getReference().child("company").child(companyName);
                    if (model.getExpModel().getTo().equals("Continue")) {
                        FirebaseDatabase.getInstance().getReference().child("users").child(userID).child("resume")
                                .child("info").addValueEventListener(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                        String image = snapshot.child("image").getValue(String.class);
                                        String contact = snapshot.child("contact").getValue(String.class);
                                        String cnic = snapshot.child("cnic").getValue(String.class);
                                        String dob = snapshot.child("dob").getValue(String.class);
                                        String key = FirebaseDatabase.getInstance().getReference().push().getKey();
                                        employeeModel employee = new employeeModel(model.getName(), model.getEmail(), image, contact, "Working", cnic, dob);
                                        assert key != null;
                                        companyEmployees.child("working").child(userID).setValue(employee).addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void unused) {
                                                Toast.makeText(v.getContext(), "Employee added", Toast.LENGTH_SHORT).show();
                                                FirebaseDatabase.getInstance().getReference().child("company").child(companyName).child("experience approval")
                                                        .child(getRef(position).getKey()).removeValue();
                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                Toast.makeText(v.getContext(), "Failed", Toast.LENGTH_SHORT).show();
                                            }
                                        });

                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {

                                    }
                                });

                    } else if (!model.getExpModel().getTo().equals("Continue") && !model.getExpModel().getTo().equals("Intern")) {
                        FirebaseDatabase.getInstance().getReference().child("users").child(userID).child("resume")
                                .child("info").addValueEventListener(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                        String image = snapshot.child("image").getValue(String.class);
                                        String contact = snapshot.child("contact").getValue(String.class);
                                        String cnic = snapshot.child("cnic").getValue(String.class);
                                        String dob = snapshot.child("dob").getValue(String.class);
                                        String key = FirebaseDatabase.getInstance().getReference().push().getKey();
                                        employeeModel employee = new employeeModel(model.getName(), model.getEmail(), image, contact, "Former", cnic, dob);
                                        assert key != null;
                                        companyEmployees.child("former").child(userID).setValue(employee).addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void unused) {
                                                Toast.makeText(v.getContext(), "Employee added", Toast.LENGTH_SHORT).show();
                                                FirebaseDatabase.getInstance().getReference().child("company").child(companyName).child("experience approval")
                                                        .child(getRef(position).getKey()).removeValue();
                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                Toast.makeText(v.getContext(), "Failed", Toast.LENGTH_SHORT).show();
                                            }
                                        });
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {

                                    }
                                });
                    } else if (model.getExpModel().getTo().equals("Intern")) {
                        FirebaseDatabase.getInstance().getReference().child("users").child(userID).child("resume")
                                .child("info").addValueEventListener(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                        String image = snapshot.child("image").getValue(String.class);
                                        String contact = snapshot.child("contact").getValue(String.class);
                                        String cnic = snapshot.child("cnic").getValue(String.class);
                                        String dob = snapshot.child("dob").getValue(String.class);
                                        String key = FirebaseDatabase.getInstance().getReference().push().getKey();
                                        employeeModel employee = new employeeModel(model.getName(), model.getEmail(), image, contact, "Intern", cnic, dob);

                                        assert key != null;
                                        companyEmployees.child("interns").child(userID).setValue(employee).addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void unused) {
                                                Toast.makeText(v.getContext(), "Employee added", Toast.LENGTH_SHORT).show();
                                                FirebaseDatabase.getInstance().getReference().child("company").child(companyName).child("experience approval")
                                                        .child(getRef(position).getKey()).removeValue();
                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                Toast.makeText(v.getContext(), "Failed", Toast.LENGTH_SHORT).show();
                                            }
                                        });

                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {

                                    }
                                });
                    }
                }
            }
        });

        holder.reject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseDatabase.getInstance().getReference().child("company").child(companyName).child("experience approval")
                        .child(getRef(position).getKey()).removeValue();
            }
        });

    }

    @NonNull
    @Override
    public approveExpViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.approve_exp_item, parent, false);
        return new approveExpViewHolder(v);
    }

    public static class approveExpViewHolder extends RecyclerView.ViewHolder {
        TextView org, accomp, from, to, name, email;
        Button reject, approve;

        public approveExpViewHolder(@NonNull View itemView) {
            super(itemView);

            org = itemView.findViewById(R.id.org);
            accomp = itemView.findViewById(R.id.accomp);
            from = itemView.findViewById(R.id.from);
            to = itemView.findViewById(R.id.to);
            name = itemView.findViewById(R.id.name);
            email = itemView.findViewById(R.id.email);

            reject = itemView.findViewById(R.id.reject);
            approve = itemView.findViewById(R.id.approve);
        }
    }
}
