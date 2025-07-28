package com.wheres.api.authentication.application.gateway;

import org.springframework.session.Session;

import java.util.Collection;

public interface SessionManagerGateway {
    void logoutAllUserSessions(String username);

    void refreshUserDetailsInAllSessions(String username);

    Collection<? extends Session> listAllUserSessions(String username);
}
