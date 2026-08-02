/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/File.java to edit this template
 */
package email.resources.controller;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.logging.Logger;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import java.util.Properties;
import java.util.logging.Level;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

/**
 *
 * @author HP
 */
public class EmailController {
        @FXML
        private TextField emailField;
        
        @FXML
        private TextField subjectField;
        
        @FXML
        private TextArea messageField;
        
        @FXML
        private Button sendBtn;
        
        @FXML
        private void handleClear(){
            clearForm();
        }
        
        @FXML
        private Label statusLabel;
        
        private void clearForm(){
            emailField.clear();
            subjectField.clear();
            messageField.clear();
        }
        
        private void handleSend() throws AddressException {
//        String sender = senderEmailField.getText().trim();
        String recipient = emailField.getText().trim();
        String subject = subjectField.getText().trim();
        String body = messageField.getText().trim();

        // Validation
        if (recipient.isEmpty()
                || subject.isEmpty() || body.isEmpty()) {
            System.out.println("Please fill in all fields.");
            return;
        }


        // Send in background thread
        sendBtn.setDisable(true);

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        String senderEmail = "aishaolakisan@gmail.com";
        String appPassword = "lucnnxdmjlacxeuv";

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, appPassword);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));

            // Add all recipients
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient));

            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);
            statusLabel.setText("Email sent!!");
            handleClear();
        } catch (MessagingException ex) {
            Logger.getLogger(EmailController.class.getName()).log(Level.SEVERE, null, ex);
        }

    }
 }