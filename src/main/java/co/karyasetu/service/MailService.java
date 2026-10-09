package co.karyasetu.service;

public interface MailService {

    void sendWelcomeEmail(String toEmail, String fullName);

    void sendKycStatusEmail(String toEmail, String docType, String status);
}
