// SendEmail.java
package com.example.testing;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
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

public class sendEmail {

    public void sendEmail(final Context context, final String username, final String password,
                          String recipientEmail, String subject, String messageBody) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                // Set up mail properties
                Properties props = new Properties();
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.host", "smtp.gmail.com");
                props.put("mail.smtp.port", "587");

                // Create a mail session with authentication
                Session session = Session.getInstance(props, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, password);
                    }
                });

                try {
                    // Create a MIME message
                    Message message = new MimeMessage(session);
                    message.setFrom(new InternetAddress(username));
                    message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
                    message.setSubject(subject);
                    message.setContent(messageBody, "text/html; charset=utf-8");

                    // Send the message
                    Transport.send(message);

                    // Use Handler to show Toast on the UI thread
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(context, "Sent", Toast.LENGTH_SHORT).show();
                        }
                    });

                } catch (MessagingException e) {
                    e.printStackTrace();

                    // Handle failure, e.g., show an error message
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(context, "Failed to send email", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        }).start();
    }
}
