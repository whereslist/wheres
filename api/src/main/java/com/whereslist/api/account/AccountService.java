package com.whereslist.api.account;

import com.whereslist.api.alias.Alias;
import com.whereslist.api.alias.AliasRequestDTO;
import com.whereslist.api.alias.AliasService;
import com.whereslist.api.auth.AuthService;
import com.whereslist.api.nationality.Nationality;
import com.whereslist.api.nationality.NationalityService;
import com.whereslist.api.shared.enumerator.AliasType;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.ElementNotFoundException;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Map;
import java.util.Optional;

@Validated
@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final AliasService aliasService;
    private final NationalityService nationalityService;
    private final AccountRequestMapper accountCreateRequestMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;

    public AccountService(AccountRepository accountRepository, AliasService aliasService,
                          NationalityService nationalityService, AccountRequestMapper accountCreateRequestMapper,
                          PasswordEncoder passwordEncoder, AuthService authService) {
        this.accountRepository = accountRepository;
        this.aliasService = aliasService;
        this.nationalityService = nationalityService;
        this.accountCreateRequestMapper = accountCreateRequestMapper;
        this.passwordEncoder = passwordEncoder;
        this.authService = authService;
    }

    public Optional<Account> findAccountByUsername(@NotBlank String username) {
        return accountRepository.findByUsername(username);
    }

    public Optional<Account> getAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetail) {
            return Optional.of(((UserDetail) authentication.getPrincipal()).getAccount());
        }
        return Optional.empty();
    }

    public Long getId() {
        return getAccount().orElseThrow(() -> new RecordNotFoundException("User")).getId();
    }

    @Transactional
    public void create(AccountRequestDTO accountRequestDTO) {

        Alias alias = aliasService.create(new AliasRequestDTO(accountRequestDTO.personAlias(),
                AliasType.PERSON.getValue()));

        Nationality nationality = nationalityService.findById(accountRequestDTO.nationalityId());

        if (findAccountByUsername(accountRequestDTO.username()).isPresent()) {
            throw new ElementAlreadyPresentException(accountRequestDTO.username());
        }

        Account account = accountCreateRequestMapper.toAccount(accountRequestDTO, alias, nationality, passwordEncoder);
        accountRepository.save(account);
    }

    @Transactional
    public void save(Account account){
        accountRepository.save(account);
    }

    @Transactional
    public void updateUsername(HttpServletRequest request, HttpServletResponse response, Authentication authentication,
                               UsernameRequestDTO usernameRequestDTO) {

        Account account = getAccount().orElseThrow(() -> new RecordNotFoundException("User"));

        if (findAccountByUsername(usernameRequestDTO.username()).isPresent()) {
            throw new ElementAlreadyPresentException(usernameRequestDTO.username());
        }

        account.setUsername(usernameRequestDTO.username());

        accountRepository.save(account);
        authService.logoutSessions(request, response, authentication);
    }

    @Transactional
    public void changePassword(String username, PasswordRequestDTO password) {
        Account account = findAccountByUsername(username).orElseThrow(() -> new RecordNotFoundException(username));
        account.setPassword(passwordEncoder.encode(password.password()));
        accountRepository.save(account);
    }

    @Transactional
    public void updatePassword(HttpServletRequest request, HttpServletResponse response, Authentication authentication,
                               String password) {

        Account account = getAccount().orElseThrow(() -> new RecordNotFoundException("User"));

        account.setPassword(passwordEncoder.encode(password));
        accountRepository.save(account);
        authService.logoutSessions(request, response, authentication);
    }

    @Transactional
    public void updateBasicInformation(Map<String, Object> updates) {

        Account account = getAccount().orElseThrow(() -> new RecordNotFoundException("User"));

        updates.forEach((key, value) -> {
            switch (key) {
                case "firstName":
                    account.setFirstName((String) value);
                    break;
                case "lastName":
                    account.setLastName((String) value);
                    break;
                default:
                    throw new ElementNotFoundException(key);
            }
        });

        accountRepository.save(account);
    }

    @Transactional
    public void delete(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        Account account = getAccount().orElseThrow(() -> new RecordNotFoundException("User"));
        accountRepository.delete(account);
        authService.logoutSessions(request, response, authentication);
    }
}
