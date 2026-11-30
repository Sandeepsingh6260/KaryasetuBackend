package co.karyasetu.service.impl;

import co.karyasetu.service.MailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailServiceImpl implements MailService {

    @Override
    public void sendWelcomeEmail(String toEmail, String fullName) {
        log.info("Sending welcome email to {} ({})", toEmail, fullName);
    }

    @Override
    public void sendKycStatusEmail(String toEmail, String docType, String status) {
        log.info("Sending KYC update email to {} for docType={}, status={}", toEmail, docType, status);
    }
}
