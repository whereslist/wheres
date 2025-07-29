package com.whereslist.api.account.control;

import com.whereslist.api.account.boundary.*;
import com.whereslist.api.account.entity.Account;
import com.whereslist.api.account.entity.Role;
import com.whereslist.api.authentication.boundary.AuthenticationService;
import com.whereslist.api.alias.boundary.AliasRequestDTO;
import com.whereslist.api.alias.boundary.AliasService;
import com.whereslist.api.alias.entity.Alias;
import com.whereslist.api.alias.entity.AliasType;
import com.whereslist.api.elasticsearch.person.PersonElasticsearchRepository;
import com.whereslist.api.nationality.boundary.NationalityResponseDTO;
import com.whereslist.api.nationality.boundary.NationalityService;
import com.whereslist.api.nationality.control.NationalityResponseMapper;
import com.whereslist.api.nationality.entity.Nationality;
import com.whereslist.api.person.control.PersonRequestMapper;
import com.whereslist.api.shared.exception.AccountNotFoundException;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.ElementNotFoundException;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Map;
import java.util.Optional;

@Validated
@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AuthenticationService authenticationService;
    private final AliasService aliasService;
    private final NationalityService nationalityService;
    private final AccountRequestMapper accountCreateRequestMapper;
    private final AccountResponseMapper accountResponseMapper;
    private final AccountPreferenceResponseMapper accountPreferenceMapper;
    private final PasswordEncoder passwordEncoder;
    private final PersonElasticsearchRepository personElasticsearchRepository;
    private final PersonRequestMapper personRequestMapper;
    private final NationalityResponseMapper nationalityResponseMapper;

    public AccountServiceImpl(AccountRepository accountRepository,
                              AuthenticationService authenticationService,
                              AliasService aliasService,
                              NationalityService nationalityService,
                              AccountRequestMapper accountCreateRequestMapper,
                              AccountResponseMapper accountResponseMapper,
                              AccountPreferenceResponseMapper accountPreferenceResponseMapper,
                              PasswordEncoder passwordEncoder,
                              PersonElasticsearchRepository personElasticsearchRepository,
                              PersonRequestMapper personRequestMapper, NationalityResponseMapper nationalityResponseMapper) {
        this.accountRepository = accountRepository;
        this.authenticationService = authenticationService;
        this.aliasService = aliasService;
        this.nationalityService = nationalityService;
        this.accountCreateRequestMapper = accountCreateRequestMapper;
        this.accountResponseMapper = accountResponseMapper;
        this.accountPreferenceMapper = accountPreferenceResponseMapper;
        this.passwordEncoder = passwordEncoder;
        this.personElasticsearchRepository = personElasticsearchRepository;
        this.personRequestMapper = personRequestMapper;
        this.nationalityResponseMapper = nationalityResponseMapper;
    }

    @Override
    public Optional<Account> findAccountByUsername(String username) {
        return accountRepository.findByUsername(username);
    }

    @Override
    public Optional<Account> getAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetail) {
            return Optional.of(((UserDetail) authentication.getPrincipal()).account());
        }
        return Optional.empty();
    }

    @Override
    public AccountResponseDTO getAccountDetails() {
        return getAccount().map(account -> {
            NationalityResponseDTO nationality = nationalityResponseMapper.toDTO(account.getAccountSecurityDetail().getNationality());
            return accountResponseMapper.toDTO(account, nationality);
        }).orElseThrow(() -> new RecordNotFoundException("User"));
    }

    @Override
    public UserAccountResponseDTO getUserAccountDetails() {
        return getAccount().map(account -> {
            AccountPreferenceDTO accountPreferenceDTO = accountPreferenceMapper.toDTO(account.getAccountPreference());
            return accountResponseMapper.toUserAccountDTO(account, accountPreferenceDTO);
        }).orElseThrow(() -> new RecordNotFoundException("User"));
    }

    @Override
    @Transactional
    public void create(AccountRequestDTO accountRequestDTO) {

        Alias alias = this.aliasService.create(new AliasRequestDTO(accountRequestDTO.personAlias(),
                AliasType.PERSON.getValue()));

        Nationality nationality = this.nationalityService.findById(accountRequestDTO.nationalityId());

        if (findAccountByUsername(accountRequestDTO.username()).isPresent()) {
            throw new ElementAlreadyPresentException(accountRequestDTO.username());
        }

        Account newAccount = this.accountRepository.save(this.accountCreateRequestMapper.toAccount(accountRequestDTO, alias, nationality, passwordEncoder));
        this.personElasticsearchRepository.save(this.personRequestMapper.toPersonDocument(newAccount.getPerson()));
    }

    @Override
    @Transactional
    public void updateUsername(UsernameRequestDTO usernameRequestDTO) {

        Account account = getCurrentAccount();

        if (findAccountByUsername(usernameRequestDTO.username()).isPresent()) {
            throw new ElementAlreadyPresentException(usernameRequestDTO.username());
        }
        String username = account.getUsername();
        account.setUsername(usernameRequestDTO.username());

        accountRepository.save(account);
        authenticationService.refreshUserDetail(username);
    }

    @Override
    @Transactional
    public void changePassword(String username, PasswordRequestDTO passwordRequestDTO) {
        Account account = findAccountByUsername(username).orElseThrow(() -> new RecordNotFoundException(username));
        account.setPassword(passwordEncoder.encode(passwordRequestDTO.password()));
        accountRepository.save(account);
    }

    @Override
    @Transactional
    public void updatePassword(PasswordRequestDTO passwordRequestDTO) {

        Account account = getCurrentAccount();

        account.setPassword(passwordEncoder.encode(passwordRequestDTO.password()));
        accountRepository.save(account);
        authenticationService.refreshUserDetail(account.getUsername());
    }

    @Override
    @Transactional
    public void updateRole(Account account, Role role) {
        if (!account.getRoles().contains(role)) {
            account.getRoles().add(role);
            accountRepository.save(account);
        }
    }

    @Override
    @Transactional
    public void updateBasicInformation(Map<String, Object> updates) {

        Account account = getCurrentAccount();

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
        authenticationService.refreshUserDetail(account.getUsername());
    }

    @Override
    @Transactional
    public void delete(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {

        Account account = getCurrentAccount();

        accountRepository.delete(account);
        authenticationService.logoutAllSessions(request, response, authentication);
    }

    @Override
    public void refreshUserDetail(String username) {
        this.authenticationService.refreshUserDetail(username);
    }

    private Account getCurrentAccount() {
        return this.getAccount().orElseThrow(AccountNotFoundException::new);
    }
}

