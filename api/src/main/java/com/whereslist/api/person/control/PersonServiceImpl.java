package com.whereslist.api.person.control;

import com.whereslist.api.account.boundary.AccountService;
import com.whereslist.api.account.entity.Account;
import com.whereslist.api.elasticsearch.person.PersonElasticsearchService;
import com.whereslist.api.person.boundary.PersonProfileResponseDTO;
import com.whereslist.api.person.boundary.PersonResponseDTO;
import com.whereslist.api.person.boundary.PersonService;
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
        var account = getCurrentAccount();
        var person = account.getPerson();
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
    public void updateName(String aliasName, String name) {
        var person = getCurrentAccount().getPerson();
        person.setName(name);
        var personUpdated = personRepository.save(person);
        personElasticsearchService.savePerson(personUpdated);
        accountService.refreshUserDetail(getCurrentAccount().getUsername());
    }

    @Override
    @Transactional
    public void updateDescription(String aliasName, String description) {
        var person = getCurrentAccount().getPerson();
        person.setDescription(description);
        var personUpdated = personRepository.save(person);
        personElasticsearchService.savePerson(personUpdated);
        accountService.refreshUserDetail(getCurrentAccount().getUsername());
    }

    @Override
    @Transactional
    public void updateAlias(String aliasName, String aliasNameUpdated) {

        if (isAliasNameExists(aliasNameUpdated)) {
            throw new ElementAlreadyPresentException(aliasNameUpdated);
        }

        var person = getCurrentAccount().getPerson();
        person.getAlias().setAliasName(aliasNameUpdated);
        var personUpdated = personRepository.save(person);
        personElasticsearchService.savePerson(personUpdated);
        accountService.refreshUserDetail(getCurrentAccount().getUsername());
    }

    @Override
    @Transactional
    public String uploadPhoto(String aliasName, MultipartFile file) {

        if (storageService.isInvalidFile(file)) {
            return removePhoto(aliasName);
        }

        var account = getCurrentAccount();
        var person = account.getPerson();
        var fileName = storageService.uploadFile(file);

        person.setPhotoUrl(fileName);
        personRepository.save(person);

        accountService.refreshUserDetail(account.getUsername());
        return storageService.load(fileName);
    }

    @Override
    @Transactional
    public String removePhoto(String aliasName) {

        var account = getCurrentAccount();
        var person = account.getPerson();

        if (person.getPhotoUrl() != null) {
            storageService.deleteFile(person.getPhotoUrl());
        }

        person.setPhotoUrl(null);
        personRepository.save(person);

        accountService.refreshUserDetail(account.getUsername());
        return null;
    }

    private Account getCurrentAccount() {
        return accountService.getAccount().orElseThrow(RecordNotFoundException::new);
    }

}