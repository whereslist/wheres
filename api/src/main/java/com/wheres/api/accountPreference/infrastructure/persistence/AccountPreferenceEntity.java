package com.wheres.api.accountPreference.infrastructure.persistence;

import com.wheres.api.account.infrastructure.persistence.AccountEntity;
import com.wheres.api.language.infrastructure.persistence.LanguageEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import lombok.*;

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
public class AccountPreferenceEntity {
    /**
     * The unique identifier for the account preference.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The account.
     */
    @OneToOne
    @JoinColumn(name = "account_id", nullable = false)
    @Valid
    private AccountEntity accountEntity;

    /**
     * The language of the account holder.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_id", referencedColumnName = "language_id")
    private LanguageEntity languageEntity;

}
