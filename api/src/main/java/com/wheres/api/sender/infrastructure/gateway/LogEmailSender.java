package com.wheres.api.sender.infrastructure.gateway;

import com.wheres.api.sender.domain.gateway.EmailSenderGateway;
import com.wheres.api.sender.domain.model.EmailMessage;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("test")
public class LogEmailSender implements EmailSenderGateway {

    @Override
    public void send(EmailMessage message) {
        System.out.println("********************** SIMULANDO ENVIO DE E-MAIL (LOG) **********************");
        System.out.printf("Para: %s\n", message.getTo());
        System.out.printf("De: %s <%s>\n", message.getFromName(), message.getFrom());
        System.out.printf("Assunto: %s\n", message.getSubject());
        System.out.printf("Corpo: %s\n", message.getBody());
        System.out.println("*****************************************************************************");
    }
}