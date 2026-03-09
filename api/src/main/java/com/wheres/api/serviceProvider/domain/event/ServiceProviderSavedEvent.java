package com.wheres.api.serviceProvider.domain.event;

import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;

public class ServiceProviderSavedEvent {

    private final ServiceProvider professionalProfile;

    public ServiceProviderSavedEvent(ServiceProvider professionalProfile) {
        this.professionalProfile = professionalProfile;
    }

    public ServiceProvider getServiceProvider() {
        return professionalProfile;
    }
}
