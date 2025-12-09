package com.example.splitwise.service;

import java.io.File;
import java.util.List;
import com.example.splitwise.model.*;
import com.example.splitwise.repository.*;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class NotificationService {
	private final UserRepository userRepo;

    private final JavaMailSender mailSender;

    public NotificationService(JavaMailSender mailSender ,UserRepository userRepo) {
        this.mailSender = mailSender;
        this.userRepo= userRepo;
    }
    public void sendExpenseAddedEmail(String toEmail, String payerName, String title, Double amount) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("New Expense Added to Your Group");
            message.setText(
                    "Hello,\n\n" +
                    payerName + " added an expense: \"" + title + "\".\n" +
                    "You owe ₹" + amount + ".\n\n" +
                    "Please settle it soon.\n\n" +
                    "– SplitExpense Team"
            );

            mailSender.send(message);
            System.out.println("📩 Expense notification sent to " + toEmail);

        } catch (Exception e) {
            System.err.println("⚠️ Failed to send expense notification to " + toEmail + ": " + e.getMessage());
        }
    }

    public void sendGenericEmail(String toEmail, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);

        } catch (Exception e) {
            System.out.println("Email error: " + e.getMessage());
        }
    }
    public void sendSettlementReminder(String toEmail, String creditorName, Double amount) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Splitwise Reminder: Pending Payment");
            message.setText("Hi there,\n\nYou still owe ₹" + amount + " to " + creditorName +
                    ". Please settle up soon.\n\nThanks,\nSplitExpense Team");
            mailSender.send(message);
            System.out.println("📬 Reminder sent to " + toEmail);
        } catch (Exception e) {
            System.err.println("⚠️ Failed to send reminder to " + toEmail + ": " + e.getMessage());
        }
    }
    public void sendUserAddedToGroupEmail(String toEmail, String groupName, String addedBy) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(toEmail);
            helper.setSubject("You've Been Added to a Group!");

            String html = """
                <div style='font-family: Arial, sans-serif;'>
                    <h2 style='color:#4CAF50;'>Welcome to %s!</h2>
                    <p>You were added to the group by <b>%s</b>.</p>
                    <p>You can now participate in expenses and settlements.</p>
                    <hr>
                    <small>SplitExpense App</small>
                </div>
            """.formatted(groupName, addedBy);

            helper.setText(html, true);
            mailSender.send(message);

        } catch (Exception e) {
            System.out.println("Error sending group added mail: " + e.getMessage());
        }
    }
    public void sendGroupInvitationEmail(String toEmail, String inviterName, String groupName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(toEmail);
            helper.setSubject("You're Invited to Join a Group");

            String html = """
                <div style='font-family: Arial, sans-serif;'>
                    <h2 style='color:#2196F3;'>Group Invitation</h2>
                    <p><b>%s</b> invited you to join the group <b>%s</b>.</p>
                    <p>Login to your account to check it out!</p>
                    <hr>
                    <small>SplitExpense App</small>
                </div>
            """.formatted(inviterName, groupName);

            helper.setText(html, true);
            mailSender.send(message);

        } catch (Exception e) {
            System.out.println("Error sending invitation mail: " + e.getMessage());
        }
    }
    public void sendExpenseDeletedEmail(String toEmail, String title, String deletedBy) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(toEmail);
            helper.setSubject("An Expense Was Deleted");

            String html = """
                <div style='font-family: Arial;'>
                    <h2 style='color:#FF5722;'>Expense Deleted</h2>
                    <p>The expense <b>%s</b> was deleted by <b>%s</b>.</p>
                    <p>Your balances may have changed.</p>
                    <hr>
                    <small>SplitExpense App</small>
                </div>
            """.formatted(title, deletedBy);

            helper.setText(html, true);
            mailSender.send(message);

        } catch (Exception e) {
            System.out.println("Error sending deletion email: " + e.getMessage());
        }
    }
    public void sendSettlementDoneEmail(String toEmail, String payerName, String receiverName, Double amount) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(toEmail);
            helper.setSubject("Payment Settled");

            String html = """
                <div style='font-family: Arial;'>
                    <h2 style='color:#4CAF50;'>Payment Settled!</h2>
                    <p><b>%s</b> paid <b>%s</b> an amount of ₹%s.</p>
                    <p>Your balances have been updated.</p>
                    <hr>
                    <small>SplitExpense App</small>
                </div>
            """.formatted(payerName, receiverName, amount);

            helper.setText(html, true);
            mailSender.send(message);

        } catch (Exception e) {
            System.out.println("Error sending settlement email: " + e.getMessage());
        }
    }
    @Scheduled(cron = "0 0 9 1 * *") // every 1st day of month 9 AM
    public void sendMonthlySummary() {
        List<User> users = userRepo.findAll();

        for (User user : users) {
            String html = """
                <h2>Your Monthly Expense Summary</h2>
                <p>Here is your summary for last month.</p>
                <p>Login to check full details!</p>
            """;

            sendGenericEmail(user.getEmail(), "Your Monthly Expense Summary", html);
        }
    }
   

        
    public void sendOutstandingBalanceEmail(String toEmail, Double totalDue) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(toEmail);
            helper.setSubject("Outstanding Balance Reminder");

            String html = """
                <div style='font-family: Arial;'>
                    <h2 style='color:#E53935;'>Outstanding Balance</h2>
                    <p>You still owe <b>₹%s</b>.</p>
                    <p>Please settle your payments soon.</p>
                </div>
            """.formatted(totalDue);

            helper.setText(html, true);
            mailSender.send(message);

        } catch (Exception e) {
            System.out.println("Error sending balance reminder: " + e.getMessage());
        }
    }
    public void sendPdfReport(User user, File pdfFile) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(user.getEmail());
            helper.setSubject("Your Monthly Expense Report");
            helper.setText("""
                <h3>Hello %s,</h3>
                <p>Your monthly Splitwise report is attached.</p>
            """.formatted(user.getName()), true);

            helper.addAttachment("Expense_Report.pdf", pdfFile);

            mailSender.send(message);

        } catch (Exception e) {
            System.out.println("PDF Email send fail → " + e.getMessage());
        }
    }



}
