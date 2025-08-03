package com.wheres.api.accountSecurityDetail.domain.entity;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.nationality.domain.entity.Nationality;
import com.wheres.api.shared.enumerator.Gender;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id"})
@ToString(of = {"id"})
public class AccountSecurityDetail implements Serializable {
    /**
     * The serial version UID.
     */
    @Serial
    private static final long serialVersionUID = 3585858950258340583L;
    private Long id;
    private Account account;
    private LocalDate dateOfBirth;
    private Gender gender;
    private Nationality nationality;
    private String pinCode;
}
