package com.wheres.api.authentication.application.gateway;

public interface AuthenticationInfoGateway {
    boolean isAuthenticated();

    String getUsername();
}