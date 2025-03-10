package com.whereslist.api.account.boundary;

import com.whereslist.api.account.entity.Account;
import com.whereslist.api.account.entity.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;

import java.util.Map;
import java.util.Optional;

public interface AccountService {

    Optional<Account> findAccountByUsername(String username);

    Optional<Account> getAccount();

    AccountResponseDTO getAccountDetails();

    UserAccountResponseDTO getUserAccountDetails();

    void create(AccountRequestDTO accountRequestDTO);

    void updateUsername(UsernameRequestDTO usernameRequestDTO);

    void changePassword(String username, PasswordRequestDTO passwordRequestDTO);

    void updatePassword(PasswordRequestDTO passwordRequestDTO);

    void updateRole(Account account, Role role);

    void updateBasicInformation(Map<String, Object> updates);

    void delete(HttpServletRequest request, HttpServletResponse response, Authentication authentication);

    void refreshUserDetail(String username);

}