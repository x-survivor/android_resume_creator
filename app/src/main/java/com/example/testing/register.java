package com.example.testing;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import com.example.testing.models.HelperClass;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class register extends AppCompatActivity {
    TextInputLayout rgusername, rgemail, rgpassword, rgcfmpassword, hr;
    TextView toLogin;
    RadioButton user, company;
    String referenceChild = "users";
    HelperClass helperClass;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        //Firebase Connection
        FirebaseApp.initializeApp(this);
        FirebaseDatabase database;
        DatabaseReference ref;
        database = FirebaseDatabase.getInstance();
        ref = database.getReference();

        //Getting element by id
        rgusername = findViewById(R.id.rgusername);
        rgemail = findViewById(R.id.rgemail);
        rgpassword = findViewById(R.id.rgpassword);
        rgcfmpassword = findViewById(R.id.rgcfmpassword);
        user = findViewById(R.id.rguserrdbtn);
        company = findViewById(R.id.rgcompanyrdbtn);
        hr = findViewById(R.id.hr);

        //Set HR Name Field to Visible and Reference to company Node
        company.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hr.setVisibility(View.VISIBLE);
                rgusername.setHint("Company Name");
                referenceChild = "admin";
            }
        });

        //Set HR Name field to Gone and Reference to users Node
        user.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hr.setVisibility(View.GONE);
                rgusername.setHint("User Name");
                referenceChild = "users";
            }
        });

        Button signup = findViewById(R.id.rgregister);
        toLogin = findViewById(R.id.rglogin);

        //Setting OnClick Listener for Register Button
        signup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //Getting input from fields
                String n = rgusername.getEditText().getText().toString();
                String e = rgemail.getEditText().getText().toString();
                String p = rgpassword.getEditText().getText().toString();
                String h = hr.getEditText().getText().toString();
                String cfmpassword = rgcfmpassword.getEditText().getText().toString();

                rgemail.getEditText().addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        // Do nothing
                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        // Clear the error message when the user starts typing
                        rgemail.setError(null);
                    }

                    @Override
                    public void afterTextChanged(Editable editable) {
                        // Do nothing
                    }
                });
                rgpassword.getEditText().addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        // Do nothing
                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        // Clear the error message when the user starts typing
                        rgpassword.setError(null);
                    }

                    @Override
                    public void afterTextChanged(Editable editable) {
                        // Do nothing
                    }
                });
                rgcfmpassword.getEditText().addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        // Do nothing
                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        // Clear the error message when the user starts typing
                        rgcfmpassword.setError(null);
                    }

                    @Override
                    public void afterTextChanged(Editable editable) {
                        // Do nothing
                    }
                });

                //Check if Password and Confirm are same or not and there is no Blank fields
                if (n.isEmpty() || e.isEmpty() || p.isEmpty() || cfmpassword.isEmpty()) {
                    Toast.makeText(register.this, "Fill All Fields", Toast.LENGTH_SHORT).show();

                    // Check weather As Company Radio Button is checked or not
                } else if (company.isChecked() && h.isEmpty()) {
                    Toast.makeText(register.this, "HR Name is required for Companies", Toast.LENGTH_LONG).show();
                }

                else if (!isValidEmail(e)){
                    rgemail.setError("Enter a valid email address");
                    return;
                }
                else if (!isValidPassword(p)){
                    rgpassword.setError("Password must be at least 8 characters long and include a combination of letters, numbers and special characters");
                    return;
                }

                //Check weather Password and Confirm Password is same?
                else if (!cfmpassword.equals(p)) {
                    Toast.makeText(register.this, "Password does not match", Toast.LENGTH_LONG).show();
                } else {

                    //Look if the given email is ready registered or not
                    ref.child(referenceChild).orderByChild("email").equalTo(e).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            if (dataSnapshot.exists()) {
                                // Email already exists in the database
                                Toast.makeText(register.this, "Email already exists", Toast.LENGTH_LONG).show();
                            }

                            //If the given email is not registered then write data to Database
                            else {

                                //Split the given email into two parts
                                if (e.contains("@")) {
                                    String[] parts = e.split("@");
                                    String userid = parts[0];

                                    //If As Company Radio Button is checked then call HelperClass Constructor which include hrName
                                    if (company.isChecked()) {
                                        helperClass = new HelperClass(n, e, p, h);
                                        ref.child(referenceChild).child("approval").child(userid).setValue(helperClass);
                                        Toast.makeText(register.this, "Sent for Approval", Toast.LENGTH_SHORT).show();
                                    }
                                    //If As User Radio Button is checked then call HelperClass Constructor without hrName
                                    else {
                                        helperClass = new HelperClass(n, e, p);
                                        ref.child(referenceChild).child(userid).setValue(helperClass);
                                        // Email is not in the database, proceed with registration
                                        Toast.makeText(register.this, "Registered", Toast.LENGTH_SHORT).show();
                                    }

                                }
                                //Go back to Login Screen when registered
                                Intent backTo = new Intent(register.this, MainActivity.class);
                                startActivity(backTo);
                                finish();
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {
                            Log.d("FirebaseError", databaseError.getMessage());
                        }
                    });
                }
            }
        });

        //Go back to Login Screen
        toLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent toSignIn = new Intent(register.this, MainActivity.class);
                startActivity(toSignIn);
                finish();
            }
        });
    }

    private boolean isValidEmail(String email) {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    // Helper method to validate strong password using regex
    private boolean isValidPassword(String password) {
        // Password must be at least 8 characters long and include a combination of letters and numbers
        String passwordRegex = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        return password.matches(passwordRegex);
    }
}