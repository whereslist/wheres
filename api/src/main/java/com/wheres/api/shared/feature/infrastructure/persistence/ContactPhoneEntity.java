package com.wheres.api.shared.feature.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "contact_phones")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "phone"})
public class ContactPhoneEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "phone", nullable = false, length = 50)
    private String phone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_info_id", nullable = false)
    private ContactInfoEntity contactInfo;

    public ContactPhoneEntity(String phone, ContactInfoEntity contactInfo) {
        this.phone = phone;
        this.contactInfo = contactInfo;
    }
}
