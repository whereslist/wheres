package com.whereslist.api.account.boundary;

import com.whereslist.api.account.entity.Account;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.core.Authentication;

import java.util.Map;
import java.util.Optional;

public interface AccountService {

    Optional<Account> findAccountByUsername(@NotBlank String username);

    Optional<Account> getAccount();

    Long getId();

    void create(AccountRequestDTO accountRequestDTO);

    void save(Account account);

    void updateUsername(HttpSession session, UsernameRequestDTO usernameRequestDTO);

    void changePassword(String username, PasswordRequestDTO passwordRequestDTO);

    void updatePassword(HttpSession session, PasswordRequestDTO passwordRequestDTO);

    void updateBasicInformation(HttpSession session, Map<String, Object> updates);

    void delete(HttpServletRequest request, HttpServletResponse response, Authentication authentication);

    void refreshUserDetail(HttpSession session, String username);

    void refreshAuthority(Account account);
}