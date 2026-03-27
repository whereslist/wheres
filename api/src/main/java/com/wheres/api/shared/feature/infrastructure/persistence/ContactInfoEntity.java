package com.wheres.api.shared.feature.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "contact_infos")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class ContactInfoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToMany(mappedBy = "contactInfo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ContactPhoneEntity> phones = new ArrayList<>();

    @OneToMany(mappedBy = "contactInfo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ContactEmailEntity> emails = new ArrayList<>();

    public void setPhoneValues(List<String> phoneValues) {
        this.phones.clear();
        if (phoneValues != null) {
            phoneValues.forEach(p -> this.phones.add(new ContactPhoneEntity(p, this)));
        }
    }

    public void setEmailValues(List<String> emailValues) {
        this.emails.clear();
        if (emailValues != null) {
            emailValues.forEach(e -> this.emails.add(new ContactEmailEntity(e, this)));
        }
    }
}
