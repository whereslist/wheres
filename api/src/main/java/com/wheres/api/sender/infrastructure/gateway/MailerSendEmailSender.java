package com.wheres.api.sender.infrastructure.gateway;

import com.mailersend.sdk.MailerSend;
import com.mailersend.sdk.MailerSendResponse;
import com.mailersend.sdk.emails.Email;
import com.mailersend.sdk.exceptions.MailerSendException;
import com.wheres.api.sender.domain.gateway.EmailSenderGateway;
import com.wheres.api.sender.domain.model.EmailMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class MailerSendEmailSender implements EmailSenderGateway {
    private static final Logger log = LoggerFactory.getLogger(MailerSendEmailSender.class);

    @Value("${mailersend.api.key}")
    private String apiKey;

    @Async
    @Override
    public void send(EmailMessage message) {

        Email email = new Email();
        email.setFrom(message.getFromName(), message.getFrom());
        email.addRecipient(message.getToName(), message.getTo());
        email.setSubject(message.getSubject());
        email.setHtml(message.getBody());

        MailerSend ms = new MailerSend();
        ms.setToken(apiKey);

        try {
            MailerSendResponse response = ms.emails().send(email);
            log.info("DEV email sent via MailerSend to: {}. Message ID: {}", message.getTo(), response.messageId);
        } catch (MailerSendException e) {
            log.error("Error sending email with MailerSend to: {}", message.getTo(), e);
        }
    }
}
