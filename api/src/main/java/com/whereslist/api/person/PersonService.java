package com.whereslist.api.person;

import com.whereslist.api.account.Account;
import com.whereslist.api.account.AccountService;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.ElementNotFoundException;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Map;

@Validated
@Service
public class PersonService {
	private final PersonRepository personRepository;
	private final AccountService accountService;
	private final PersonResponseMapper personResponseMapper;

	public PersonService(PersonRepository personRepository, AccountService accountService,
			PersonResponseMapper personResponseMapper) {
		this.personRepository = personRepository;
		this.accountService = accountService;
		this.personResponseMapper = personResponseMapper;
	}

	public PersonResponseDTO getCurrentPerson() {
		Account account = accountService.getAccount().orElseThrow(() -> new RecordNotFoundException("User"));
		Person person = account.getPerson();
		return personResponseMapper.toDTO(person);
	}

	public PersonResponseDTO findByAliasName(String aliasName) {
		return personRepository.findByAliasName(aliasName).map(personResponseMapper::toDTO)
				.orElseThrow(() -> new RecordNotFoundException(aliasName));
	}

	public boolean isAliasNameExists(String aliasName) {
		return personRepository.findByAliasName(aliasName).isPresent();
	}

	@Transactional
	public void updateBasicInformation(HttpSession session, Map<String, Object> updates) {

		Account account = accountService.getAccount().orElseThrow(() -> new RecordNotFoundException("User"));
		Person person = account.getPerson();
		updates.forEach((key, value) -> {
			switch (key) {
			case "name":
				person.setName((String) value);
				break;
			case "description":
				person.setDescription((String) value);
				break;
			default:
				throw new ElementNotFoundException(key);
			}
		});

		personRepository.save(person);
		accountService.refreshUserDetail(session, account.getUsername());
	}

	@Transactional
	public void updateAlias(HttpSession session, String aliasName) {
		Account account = accountService.getAccount().orElseThrow(() -> new RecordNotFoundException("User"));
		Person person = account.getPerson();

		if (personRepository.findByAliasName(aliasName).isPresent()) {
			throw new ElementAlreadyPresentException(aliasName);
		}

		person.getAlias().setAliasName(aliasName);
		personRepository.save(person);
		accountService.refreshUserDetail(session, account.getUsername());
	}

}
