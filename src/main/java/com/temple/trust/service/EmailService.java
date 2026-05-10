package com.temple.trust.service;

import com.temple.trust.entity.Donation;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${temple.mail.from}")
    private String fromAddress;

    @Value("${temple.mail.override-to:}")
    private String overrideTo; // if set, all emails go here instead of member's address

    @Async
    public void sendDonationInvoice(Donation donation) {
        String memberEmail = donation.getMember().getEmail();
        if (memberEmail == null || memberEmail.isBlank()) {
            log.info("Skipping invoice — member {} has no email", donation.getMember().getMemberId());
            return;
        }
        String recipient = (overrideTo != null && !overrideTo.isBlank()) ? overrideTo : memberEmail;
        sendInvoiceToRecipient(donation, recipient);
    }

    @Async
    public void resendDonationInvoice(Donation donation) {
        String recipient = (overrideTo != null && !overrideTo.isBlank()) ? overrideTo
            : (donation.getMember().getEmail() != null ? donation.getMember().getEmail() : null);
        if (recipient == null || recipient.isBlank()) {
            log.info("Cannot resend — no email available for {}", donation.getReceiptNumber());
            return;
        }
        sendInvoiceToRecipient(donation, recipient);
    }

    private void sendInvoiceToRecipient(Donation donation, String recipient) {
        try {
            Context ctx = new Context();
            ctx.setVariable("donation", donation);
            String html = templateEngine.process("email/donation-invoice", ctx);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(recipient);
            helper.setSubject("Donation Receipt — " + donation.getReceiptNumber());
            helper.setText(html, true);

            mailSender.send(message);
            log.info("Invoice sent to {} for {}", recipient, donation.getReceiptNumber());
        } catch (Exception e) {
            log.error("Failed to send invoice for {}: {}", donation.getReceiptNumber(), e.getMessage());
        }
    }
}
