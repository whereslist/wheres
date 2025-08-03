package com.wheres.api.accountPreference.domain.entity;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.language.domain.entity.Language;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id"})
@ToString(of = {"id"})
public class AccountPreference implements Serializable {
    /**
     * The serialVersionUID.
     */
    @Serial
    private static final long serialVersionUID = 5644963879643415007L;
    private Long id;
    private Account account;
    private Language language;

    public String getLanguageCode() {
        return language.getLanguageCode();
    }

    public String getLanguageName() {
        return language.getLanguageName();
    }

}
