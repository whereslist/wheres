package com.whereslist.api.account.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.accountPreferece.entity.AccountPreference;
import com.whereslist.api.accountSecurityDetail.entity.AccountSecurityDetail;
import com.whereslist.api.person.entity.Person;
import com.whereslist.api.shared.validation.annotation.ValidPassword;
import com.whereslist.api.shared.validation.annotation.ValidUsername;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * The Account entity represents user account in the application.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "accounts", uniqueConstraints = {@UniqueConstraint(columnNames = {"username"})})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "firstName"})
public final class Account implements Serializable {

    /**
     * The serialVersionUID.
     */
    @Serial
    private static final long serialVersionUID = 221625420706334299L;

    /**
     * The unique identifier for the account.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The username for authentication. Must contain only letters and numbers.
     */
    @Column(length = 23, nullable = false, unique = true)
    @Length(min = 6, max = 23)
    @NotBlank(message = "The username cannot be blank")
    @ValidUsername
    private String username;

    /**
     * The password for authentication. Must contain at least one letter and one
     * number.
     * Note: The password will be stored encrypted in the database.
     */
    @Column(name = "password", nullable = false)
    @JsonIgnore
    @NotBlank(message = "The password cannot be blank")
    @ValidPassword
    private String password;

    /**
     * The first name of the account holder.
     */
    @Column(length = 30, nullable = false)
    @Length(min = 1, max = 30)
    @NotBlank(message = "The name cannot be blank")
    private String firstName;

    /**
     * (Optional) The last name or surname of the account holder.
     */
    @Column(length = 30)
    @Length(max = 30)
    private String lastName;

    /**
     * The security information of the account.
     */
    @OneToOne(cascade = CascadeType.ALL, mappedBy = "account", optional = false, orphanRemoval = true)
    private AccountSecurityDetail accountSecurityDetail;

    /**
     * The preference of the account.
     */
    @OneToOne(cascade = CascadeType.ALL, mappedBy = "account", optional = false, orphanRemoval = true)
    private AccountPreference accountPreference;

    /**
     * The person of the account.
     */
    @JsonIgnore
    @OneToOne(cascade = CascadeType.ALL, mappedBy = "account", optional = false, orphanRemoval = true)
    private Person person;

    /**
     * Indicates whether it is account non expired. False by default.
     */
    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean isAccountNonExpired;

    /**
     * Indicates whether it is account non-locked. False by default.
     */
    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean isAccountNonLocked;

    /**
     * Indicates whether it is account with credentials non expired. False by
     * default.
     */
    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean isCredentialsNonExpired;

    /**
     * Indicates whether it is enabled. False by default.
     */
    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean isEnabled;

    /**
     * The role of the account in the system.
     */
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "account_roles", joinColumns = @JoinColumn(name = "account_id"))
    @ElementCollection(targetClass = Role.class, fetch = FetchType.EAGER)
    private Set<Role> roles = new HashSet<>();

}
