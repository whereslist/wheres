package com.whereslist.api.person.control;

import com.whereslist.api.account.entity.Account;
import com.whereslist.api.account.boundary.AccountService;
import com.whereslist.api.alias.boundary.AliasNameRequestDTO;
import com.whereslist.api.elasticsearch.person.PersonElasticsearchService;
import com.whereslist.api.person.boundary.PersonProfileResponseDTO;
import com.whereslist.api.person.boundary.PersonResponseDTO;
import com.whereslist.api.person.boundary.PersonService;
import com.whereslist.api.person.entity.Person;
import com.whereslist.api.shared.exception.AccountNotFoundException;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import com.whereslist.api.upload.boundary.StorageService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

@Service
@Validated
public class PersonServiceImpl implements PersonService {

    private final PersonRepository personRepository;
    private final AccountService accountService;
    private final StorageService storageService;
    private final PersonResponseMapper personResponseMapper;
    private final PersonElasticsearchService personElasticsearchService;

    public PersonServiceImpl(PersonRepository personRepository,
                             AccountService accountService,
                             StorageService storageService,
                             PersonResponseMapper personResponseMapper,
                             PersonElasticsearchService personElasticsearchService) {
        this.personRepository = personRepository;
        this.accountService = accountService;
        this.storageService = storageService;
        this.personResponseMapper = personResponseMapper;
        this.personElasticsearchService = personElasticsearchService;
    }

    @Override
    public PersonResponseDTO getCurrentPerson() {
        Account account = getCurrentAccount();
        Person person = account.getPerson();
        return personResponseMapper.toPersonDTO(person);
    }

    @Override
    public PersonProfileResponseDTO findByAliasName(String aliasName) {
        return personRepository.findByAliasName(aliasName)
                .map(personResponseMapper::toPersonProfileDTO)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));
    }

    @Override
    public boolean isAliasNameExists(String aliasName) {
        return personRepository.findByAliasName(aliasName).isPresent();
    }

    @Override
    @Transactional
    public void updatePublicName(String name) {
        Person person = getCurrentAccount().getPerson();
        person.setName(name);
        Person personUpdated = personRepository.save(person);
        personElasticsearchService.savePerson(personUpdated);
        accountService.refreshUserDetail(getCurrentAccount().getUsername());
    }

    @Override
    @Transactional
    public void updateDescription(String description) {
        Person person = getCurrentAccount().getPerson();
        person.setDescription(description);
        Person personUpdated = personRepository.save(person);
        personElasticsearchService.savePerson(personUpdated);
        accountService.refreshUserDetail(getCurrentAccount().getUsername());
    }

    @Override
    @Transactional
    public void updateAlias(AliasNameRequestDTO aliasNameRequestDTO) {

        String aliasName = aliasNameRequestDTO.aliasName();

        if (isAliasNameExists(aliasName)) {
            throw new ElementAlreadyPresentException(aliasName);
        }

        Person person = getCurrentAccount().getPerson();
        person.getAlias().setAliasName(aliasName);
        Person personUpdated = personRepository.save(person);
        personElasticsearchService.savePerson(personUpdated);
        accountService.refreshUserDetail(getCurrentAccount().getUsername());
    }

    @Override
    @Transactional
    public String uploadPhoto(Long personId, MultipartFile file) {

        if (file == null || file.isEmpty() || "removed".equals(file.getOriginalFilename())) {
            return removePhoto(personId);
        }

        String fileName = storageService.uploadFile(file);

        personRepository.findById(personId).ifPresent(person -> {
            person.setPhotoUrl(fileName);
            personRepository.save(person);
        });
        accountService.refreshUserDetail(getCurrentAccount().getUsername());
        return storageService.load(fileName);
    }

    @Override
    @Transactional
    public String removePhoto(Long personId) {
        personRepository.findById(personId).ifPresent(person -> {
            person.setPhotoUrl(null);
            personRepository.save(person);
        });
        accountService.refreshUserDetail(getCurrentAccount().getUsername());
        return null;
    }

    private Account getCurrentAccount() {
        return accountService.getAccount().orElseThrow(AccountNotFoundException::new);
    }

}