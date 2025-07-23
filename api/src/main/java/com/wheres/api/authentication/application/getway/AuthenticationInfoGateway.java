package com.wheres.api.authentication.application.getway;

public interface AuthenticationInfoGateway {
    boolean isAuthenticated();
    String getUsername();
}