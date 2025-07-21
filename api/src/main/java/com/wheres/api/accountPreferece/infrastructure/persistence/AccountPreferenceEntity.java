package com.wheres.api.accountPreferece.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wheres.api.account.infrastructure.persistence.AccountEntity;
import com.wheres.api.language.infrastructure.persistence.LanguageEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import lombok.*;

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
public class AccountPreferenceEntity implements Serializable {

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
    @JoinColumn(name = "account_id", referencedColumnName = "id")
    @Valid
    private AccountEntity accountEntity;

    /**
     * The language of the account holder.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_id", referencedColumnName = "language_id")
    private LanguageEntity languageEntity;

}
