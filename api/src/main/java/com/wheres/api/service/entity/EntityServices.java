package com.wheres.api.service.entity;

import com.wheres.api.shared.exception.*;
import com.whereslist.api.shared.exception.*;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@ToString
public class EntityServices {

    /**
     * (Optional) The services offered by a place.
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Set<Service> services = new HashSet<>();

    /**
     * Adds a new service to the place.
     *
     * @param service the service to be added.
     * @throws ArgumentNullException          if the service is null.
     * @throws ElementAlreadyPresentException if the service is already present in
     *                                        the place's services.
     * @throws MaxElementsExceededException   if the maximum number of services has
     *                                        already been reached.
     * @throws IllegalArgumentException       if trying to add a price without a
     *                                        service.
     */
    public void addService(Service service) {
        if (service == null) {
            throw new ArgumentNullException("service");
        }
        if (this.services == null) {
            this.services = new HashSet<>();
        }
        if (this.services.contains(service)) {
            throw new ElementAlreadyPresentException("service");
        }
        if (this.services.size() == 4) {
            throw new MaxElementsExceededException(4);
        }
        if (service.getName() == null && service.getPrice() != null) {
            throw new IllegalArgumentException("Cannot add a price without a service.");
        }
        services.add(service);
    }

    /**
     * Removes a service from the place.
     *
     * @param service the service to be removed.
     * @throws ArgumentNullException    if the service is null.
     * @throws CollectionEmptyException if there are no services in the place.
     * @throws ElementNotFoundException if the service is not found in the place's
     *                                  services.
     */
    public void removeService(Service service) {
        if (service == null) {
            throw new ArgumentNullException("service");
        }
        if (this.services == null) {
            this.services = new HashSet<>();
        }
        if (this.services.isEmpty()) {
            throw new CollectionEmptyException("services");
        }
        if (!this.services.contains(service)) {
            throw new ElementNotFoundException(service.getName());
        }
        this.services.remove(service);
    }
}
