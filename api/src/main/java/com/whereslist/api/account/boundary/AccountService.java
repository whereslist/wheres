package com.whereslist.api.account.boundary;

import com.whereslist.api.account.entity.Account;
import com.whereslist.api.account.entity.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.core.Authentication;

import java.util.Map;
import java.util.Optional;

public interface AccountService {

    Optional<Account> findAccountByUsername(String username);

    Optional<Account> getAccount();

    Long getId();

    void create(AccountRequestDTO accountRequestDTO);

    void updateUsername(HttpSession session, UsernameRequestDTO usernameRequestDTO);

    void changePassword(String username, PasswordRequestDTO passwordRequestDTO);

    void updatePassword(HttpSession session, PasswordRequestDTO passwordRequestDTO);

    void updateRole(Account account, Role role);

    void updateBasicInformation(HttpSession session, Map<String, Object> updates);

    void delete(HttpServletRequest request, HttpServletResponse response, Authentication authentication);

    void refreshUserDetail(String username);

}