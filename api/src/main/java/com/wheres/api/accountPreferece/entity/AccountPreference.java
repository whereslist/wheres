package com.wheres.api.accountPreferece.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wheres.api.account.entity.Account;
import com.wheres.api.language.infrastructure.persistence.LanguageEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "account_preferences")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class AccountPreference implements Serializable {

    /**
     * The serialVersionUID.
     */
    @Serial
    private static final long serialVersionUID = 5644963879643415007L;

    /**
     * The unique identifier for the account preference.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The account.
     */
    @JsonIgnore
    @OneToOne
    @Valid
    private Account account;

    /**
     * The language of the account holder.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_id", referencedColumnName = "language_id")
    private LanguageEntity languageEntity;

}
