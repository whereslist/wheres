package com.wheres.api.sender.domain.gateway;

import com.wheres.api.sender.domain.model.EmailMessage;

public interface EmailSenderGateway {
    void send(EmailMessage message);
}
