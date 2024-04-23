package com.whereslist.api.person;

import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.whereslist.api.account.Account;
import com.whereslist.api.account.AccountService;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.ElementNotFoundException;
import com.whereslist.api.shared.exception.RecordNotFoundException;

import jakarta.transaction.Transactional;

@Service
public class PersonService {
	private final PersonRepository personRepository;
	private final AccountService accountService;

	public PersonService(PersonRepository personRepository, AccountService accountService) {
		this.personRepository = personRepository;
		this.accountService = accountService;
	}

	public Optional<Person> getPerson() {
		Account account = accountService.getAccount().orElseThrow(() -> new RecordNotFoundException("User"));
		Person person = account.getPerson();
		return Optional.ofNullable(person);
	}

	public Optional<Person> findByAliasName(String aliasName) {
		return personRepository.findByAliasName(aliasName);
	}

	@Transactional
	public void updateBasicInformation(Map<String, Object> updates) {

		Account account = accountService.getAccount().orElseThrow(() -> new RecordNotFoundException("User"));
		Person person = account.getPerson();
		updates.forEach((key, value) -> {
			switch (key) {
			case "name":
				person.setName((String) value);
				break;
			default:
				throw new ElementNotFoundException(key);
			}
		});

		personRepository.save(person);
	}

	@Transactional
	public void updateAlias(String alias) {
		Account account = accountService.getAccount().orElseThrow(() -> new RecordNotFoundException("User"));
		Person person = account.getPerson();

		if (findByAliasName(alias).isPresent()) {
			throw new ElementAlreadyPresentException(alias);
		}

		person.getAlias().setAliasName(alias);
		personRepository.save(person);
	}

}
