package com.example.testing;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.testing.adapters.approveAdapter;
import com.example.testing.interfaces.RecyclerViewInterface;
import com.example.testing.models.HelperClass;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;

public class accountApproval extends AppCompatActivity implements RecyclerViewInterface {

    approveAdapter adapter;
    ArrayList<HelperClass> list;
    SearchView search;
    DatabaseReference db;
    RecyclerView recycle;
    String userID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_approval);

        //Finding XML elements by their Ids
        search = findViewById(R.id.search);
        recycle = findViewById(R.id.recyclerView);
        db = FirebaseDatabase.getInstance().getReference();

        //Setting RecyclerView and Adapter
        recycle.setHasFixedSize(true);
        recycle.setLayoutManager(new LinearLayoutManager(this));
        list = new ArrayList<>();
        adapter = new approveAdapter(this, list, this);
        recycle.setAdapter(adapter);

        //Read Data and Show in RecyclerView
        db.child("admin").child("approval").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        HelperClass helperClass = dataSnapshot.getValue(HelperClass.class);
                        list.add(helperClass);
                    }
                } else {
                    search.setVisibility(View.GONE);
                    recycle.setVisibility(View.GONE);
                    TextView message = new TextView(accountApproval.this);
                    ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    );
                    message.setLayoutParams(layoutParams);
                    message.setText("There is no Account to approve");
                    message.setGravity(Gravity.CENTER);
                    LinearLayout layout = findViewById(R.id.approveLayout);
                    layout.addView(message);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(accountApproval.this, "Failed to Retrieve Data from Database", Toast.LENGTH_SHORT).show();
            }
        });

    }

    @Override
    public void onItemClick(int position, String email) {

//        Intent profile = new Intent(accountApproval.this, profileView.class);
//        profile.putExtra("email", email);
//        startActivity(profile);


    }

    //Approve Company Account
    @Override
    public void approve(int position, String email) {
        if (email.contains("@")) {
            String[] parts = email.split("@");
            userID = parts[0];
        }
        db.child("admin").child("approval").child(userID).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {

                    String name = snapshot.child("name").getValue(String.class);
                    String userEmail = snapshot.child("email").getValue(String.class);
                    String hrName = snapshot.child("hrName").getValue(String.class);
                    String password = snapshot.child("password").getValue(String.class);

                    HelperClass helperClass = new HelperClass(name, userEmail, password, hrName);

                    assert name != null;
                    db.child("company").child(name).setValue(helperClass);
                    db.child("admin").child("approval").child(userID).setValue(null);
                    String message = "<head><meta charset=\"UTF-8\" /><meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\" /><meta http-equiv=\"X-UA-Compatible\" content=\"ie=edge\" /><title>OTP</title><link href=\"https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600&display=swap\" rel=\"stylesheet\" /></head><body style=\"margin: 0; font-family: 'Poppins', sans-serif; background: #ffffff; font-size: 14px;\"> <div style=\"max-width: 680px; margin: 0 auto; padding: 45px 30px 60px; background: #f4f7ff; background-image: url(https://archisketch-resources.s3.ap-northeast-2.amazonaws.com/vrstyler/1661497957196_595865/email-template-background-banner); background-repeat: no-repeat; background-size: 800px 452px; background-position: top center; font-size: 14px; color: #434343;\"> <main><div style=\"margin: 0; margin-top: 70px; padding: 92px 30px 115px; background: #ffffff; border-radius: 30px; text-align: center;\"> <div style=\"width: 100%; max-width: 489px; margin: 0 auto;\"><h1 style=\"margin: 0; font-size: 24px; font-weight: 500; color: #1f1f1f;\"> CONGRADULATION </h1> <p style=\"margin: 0; margin-top: 17px; font-size: 16px; font-weight: 500;\"> Assalam o Alaikum " + hrName + "! </p> <p style=\"margin: 0; margin-top: 17px; font-weight: 500; letter-spacing: 0.56px;\"> This We are delighted to inform you that your company account with Android Resume Creator has been successfully approved. We warmly welcome you to our community!\n" + "</p> <p style=\"margin: 0; margin-top: 60px; font-size: 40px; font-weight: 600; color: #ba3d4f;\"></p> </div> </div> <p style=\"max-width: 400px; margin: 0 auto; margin-top: 90px; text-align: center; font-weight: 500; color: #8c8c8c;\"> Need help? Ask at <span style=\"color: #499fb6; text-decoration: none;\">muhammadasher183@gmail.com</span> </p> </main> <footer style=\"width: 100%; max-width: 490px; margin: 20px auto 0; text-align: center; border-top: 1px solid #e6ebf1;\"> <p style=\"margin: 0; margin-top: 40px; font-size: 16px; font-weight: 600; color: #434343;\"> Android Resume Creator </p> </footer> </div> </body></html>";
                    sendEmail sendEmail = new sendEmail();
                    sendEmail.sendEmail(accountApproval.this, "muhammadasher183@gmail.com", "kzza zdjc ppgk oght", userEmail, " Account Approval Notification", message);
                    list.remove(position);

                    Toast.makeText(accountApproval.this, "Approved", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(accountApproval.this, "Failed to get Data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    //Reject Company Account
    @Override
    public void reject(int position, String email) {
        if (email.contains("@")) {
            String[] parts = email.split("@");
            userID = parts[0];
        }
        db.child("admin").child("approval").child(userID).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    db.child("admin").child("approval").child(userID).setValue(null);
                    list.remove(position);
                    Toast.makeText(accountApproval.this, "Rejected", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(accountApproval.this, "Failed to get Data", Toast.LENGTH_SHORT).show();
            }
        });
    }
}