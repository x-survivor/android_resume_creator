package com.example.testing;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.Toast;

import java.util.Properties;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Objects;
import java.util.Random;

public class forget extends AppCompatActivity {

    TextInputLayout email, otp;
    Button verify, getOTP;
    RadioButton resetUser, resetCompany;

    DatabaseReference db;

    String childReference, userID, tEmail, companyName;
    int ranNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forget);

        db = FirebaseDatabase.getInstance().getReference();
        childReference = "users";

        email = findViewById(R.id.fEmail);
        otp = findViewById(R.id.otp);
        resetUser = findViewById(R.id.resetUser);
        resetCompany = findViewById(R.id.resetCompany);
        verify = findViewById(R.id.verify);
        getOTP = findViewById(R.id.getotp);
        verify.setVisibility(View.GONE);

        resetUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                childReference = "users";
                email.setHint("Email");
                email.setError(null);
                otp.setError(null);
                email.getEditText().setText(null);
                otp.getEditText().setText(null);
            }
        });

        resetCompany.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                childReference = "company";
                email.setHint("Company Name (Case Sensitive)");
                email.setError(null);
                otp.setError(null);
                email.getEditText().setText(null);
                otp.getEditText().setText(null);
            }
        });
        email.getEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                email.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        otp.getEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                otp.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        getOTP.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                if (resetCompany.isChecked() && !email.getEditText().getText().toString().contains("@")) {
                    companyName = email.getEditText().getText().toString();
                    db.child("company").child(companyName).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                tEmail = snapshot.child("email").getValue(String.class);
                                if (!tEmail.isEmpty()) {
                                    email.getEditText().setEnabled(false);
                                    email.setEnabled(false);
                                    resetCompany.setEnabled(false);
                                    resetUser.setEnabled(false);
                                    read_Verify();
                                } else {
                                    email.setError("Required");

                                }
                            } else {
                                email.setError("There is no company with this name");
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {

                        }
                    });
                } else if (resetUser.isChecked()) {
                    if (!isValidEmail(email.getEditText().getText().toString())) {
                        email.setError("Enter a valid Email");
                    } else {
                        tEmail = email.getEditText().getText().toString();
                        if (!tEmail.isEmpty()) {
                            email.getEditText().setEnabled(false);
                            email.setEnabled(false);
                            resetCompany.setEnabled(false);
                            resetUser.setEnabled(false);
                            read_Verify();
                        } else {
                            email.setError("Required");

                        }

                    }

                }


            }
        });
        verify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String tOTP = Objects.requireNonNull(otp.getEditText()).getText().toString();
                if (!tOTP.isEmpty()) {
                    if (tOTP.equals(String.valueOf(ranNumber))) {
                        Intent resetPass = new Intent(forget.this, resetPassword.class);
                        if (resetCompany.isChecked()) {
                            resetPass.putExtra("userID", companyName);
                        }
                        if (resetUser.isChecked()) {
                            resetPass.putExtra("userID", userID);
                        }
                        resetPass.putExtra("chidReference", childReference);
                        startActivity(resetPass);
                        finish();
                        email.getEditText().setEnabled(true);
                        email.setEnabled(true);
                        resetCompany.setEnabled(true);
                        resetUser.setEnabled(true);
                    } else {
                        otp.setError("Incorrect OTP");
                    }
                } else {
                    otp.setError("Enter OTP");
                }
            }
        });
    }

    private boolean isValidEmail(String email) {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public void read_Verify() {
        if (tEmail != null) {
            if (tEmail.contains("@")) {
                String[] parts = tEmail.split("@");
                userID = parts[0];
            }
        }
        db.child(childReference).orderByChild("email").equalTo(tEmail).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    verify.setVisibility(View.VISIBLE);

                    Random random = new Random();
                    int min = 100000;
                    int max = 999999;
                    ranNumber = random.nextInt(max - min + 1) + min;
                    String name;
                    if (resetCompany.isChecked()) {
                        name = snapshot.child(companyName).child("hrName").getValue(String.class);
                    } else {
                        name = snapshot.child(userID).child("name").getValue(String.class);
                    }
                    String message = "<head><meta charset=\"UTF-8\" /><meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\" /><meta http-equiv=\"X-UA-Compatible\" content=\"ie=edge\" /><title>OTP</title><link href=\"https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600&display=swap\" rel=\"stylesheet\" /></head><body style=\"margin: 0; font-family: 'Poppins', sans-serif; background: #ffffff; font-size: 14px;\"> <div style=\"max-width: 680px; margin: 0 auto; padding: 45px 30px 60px; background: #f4f7ff; background-image: url(https://archisketch-resources.s3.ap-northeast-2.amazonaws.com/vrstyler/1661497957196_595865/email-template-background-banner); background-repeat: no-repeat; background-size: 800px 452px; background-position: top center; font-size: 14px; color: #434343;\"> <main><div style=\"margin: 0; margin-top: 70px; padding: 92px 30px 115px; background: #ffffff; border-radius: 30px; text-align: center;\"> <div style=\"width: 100%; max-width: 489px; margin: 0 auto;\"><h1 style=\"margin: 0; font-size: 24px; font-weight: 500; color: #1f1f1f;\"> Your OTP </h1> <p style=\"margin: 0; margin-top: 17px; font-size: 16px; font-weight: 500;\"> Assalam o Alaikum " + name + "! </p> <p style=\"margin: 0; margin-top: 17px; font-weight: 500; letter-spacing: 0.56px;\"> Use the following OTP to complete the procedure to change your Password. <br><br> Note: <br> Do not share this code with Anyone. </p> <p style=\"margin: 0; margin-top: 60px; font-size: 40px; font-weight: 600; color: #ba3d4f;\"> " + ranNumber + " </p> </div> </div> <p style=\"max-width: 400px; margin: 0 auto; margin-top: 90px; text-align: center; font-weight: 500; color: #8c8c8c;\"> Need help? Ask at <span style=\"color: #499fb6; text-decoration: none;\">muhammadasher183@gmail.com</span> </p> </main> <footer style=\"width: 100%; max-width: 490px; margin: 20px auto 0; text-align: center; border-top: 1px solid #e6ebf1;\"> <p style=\"margin: 0; margin-top: 40px; font-size: 16px; font-weight: 600; color: #434343;\"> Android Resume Creator </p> </footer> </div> </body></html>";

                    sendEmail sendEmail = new sendEmail();
                    sendEmail.sendEmail(forget.this, "muhammadasher183@gmail.com", "kzza zdjc ppgk oght", tEmail, "OTP", message);
                    getOTP.setEnabled(false);

                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            getOTP.setEnabled(true);
                        }
                    }, 60000);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
}