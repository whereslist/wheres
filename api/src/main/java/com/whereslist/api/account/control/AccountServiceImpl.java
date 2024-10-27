package com.whereslist.api.account.control;

import com.whereslist.api.account.boundary.AccountRequestDTO;
import com.whereslist.api.account.boundary.AccountService;
import com.whereslist.api.account.boundary.PasswordRequestDTO;
import com.whereslist.api.account.boundary.UserDetail;
import com.whereslist.api.account.boundary.UsernameRequestDTO;
import com.whereslist.api.account.entity.Account;
import com.whereslist.api.accountAuth.boundary.AccountAuthService;
import com.whereslist.api.alias.entity.Alias;
import com.whereslist.api.alias.boundary.AliasRequestDTO;
import com.whereslist.api.alias.boundary.AliasService;
import com.whereslist.api.alias.entity.AliasType;
import com.whereslist.api.elasticsearch.person.PersonElasticsearchRepository;
import com.whereslist.api.nationality.entity.Nationality;
import com.whereslist.api.nationality.boundary.NationalityService;
import com.whereslist.api.person.control.PersonRequestMapper;
import com.whereslist.api.shared.exception.AccountNotFoundException;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.ElementNotFoundException;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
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
    private final AccountAuthService accountAuthService;
    private final AliasService aliasService;
    private final NationalityService nationalityService;
    private final AccountRequestMapper accountCreateRequestMapper;
    private final PasswordEncoder passwordEncoder;
    private final PersonElasticsearchRepository personElasticsearchRepository;
    private final PersonRequestMapper personRequestMapper;

    public AccountServiceImpl(AccountRepository accountRepository,
                              AccountAuthService accountAuthService,
                              AliasService aliasService,
                              NationalityService nationalityService,
                              AccountRequestMapper accountCreateRequestMapper,
                              PasswordEncoder passwordEncoder,
                              PersonElasticsearchRepository personElasticsearchRepository,
                              PersonRequestMapper personRequestMapper) {
        this.accountRepository = accountRepository;
        this.accountAuthService = accountAuthService;
        this.aliasService = aliasService;
        this.nationalityService = nationalityService;
        this.accountCreateRequestMapper = accountCreateRequestMapper;
        this.passwordEncoder = passwordEncoder;
        this.personElasticsearchRepository = personElasticsearchRepository;
        this.personRequestMapper = personRequestMapper;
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
    public Long getId() {
        return getCurrentAccount().getId();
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
    public void save(Account account) {
        accountRepository.save(account);
    }

    @Override
    @Transactional
    public void updateUsername(HttpSession session,
                               UsernameRequestDTO usernameRequestDTO) {

        Account account = getCurrentAccount();

        if (findAccountByUsername(usernameRequestDTO.username()).isPresent()) {
            throw new ElementAlreadyPresentException(usernameRequestDTO.username());
        }

        account.setUsername(usernameRequestDTO.username());

        accountRepository.save(account);
        accountAuthService.refreshUserDetail(session, account.getUsername());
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
    public void updatePassword(HttpSession session, PasswordRequestDTO passwordRequestDTO) {

        Account account = getCurrentAccount();

        account.setPassword(passwordEncoder.encode(passwordRequestDTO.password()));
        accountRepository.save(account);
        accountAuthService.refreshUserDetail(session, account.getUsername());
    }

    @Override
    @Transactional
    public void updateBasicInformation(HttpSession session, Map<String, Object> updates) {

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
        accountAuthService.refreshUserDetail(session, account.getUsername());
    }

    @Override
    @Transactional
    public void delete(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {

        Account account = getCurrentAccount();

        accountRepository.delete(account);
        accountAuthService.logoutAllSessions(request, response, authentication);
    }

    @Override
    public void refreshUserDetail(HttpSession session, String username) {
        this.accountAuthService.refreshUserDetail(session, username);
    }

    @Override
    public void refreshAuthority(Account account){
        this.accountAuthService.refreshAuthority(account);
    }

    private Account getCurrentAccount() {
        return this.getAccount().orElseThrow(AccountNotFoundException::new);
    }
}

