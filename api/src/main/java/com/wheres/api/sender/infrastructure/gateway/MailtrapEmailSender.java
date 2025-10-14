package com.wheres.api.sender.infrastructure.gateway;

import com.wheres.api.sender.domain.gateway.EmailSenderGateway;
import com.wheres.api.sender.domain.model.EmailMessage;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class MailtrapEmailSender implements EmailSenderGateway {

    private static final Logger log = LoggerFactory.getLogger(MailtrapEmailSender.class);

    private final JavaMailSender mailSender;

    public MailtrapEmailSender(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    @Override
    public void send(EmailMessage message) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            var helper = new MimeMessageHelper(mimeMessage, "UTF-8");

            helper.setFrom(message.getFrom(), message.getFromName());
            helper.setTo(message.getTo());
            helper.setSubject(message.getSubject());
            helper.setText(message.getBody(), true);

            mailSender.send(mimeMessage);
            log.info("DEV email sent via Mailtrap to: {}", message.getTo());
        } catch (Exception e) {
            log.error("Error sending email with Mailtrap to: {}", message.getTo(), e);
        }
    }
}