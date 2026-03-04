package com.wheres.api.person.infrastructure.persistence;

import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.person.infrastructure.mapper.PersonMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaPersonRepository implements PersonRepository {

    private final SpringDataPersonRepository springDataPersonRepository;
    private final PersonMapper personMapper;

    public JpaPersonRepository(SpringDataPersonRepository springDataPersonRepository,
                               PersonMapper personMapper) {
        this.springDataPersonRepository = springDataPersonRepository;
        this.personMapper = personMapper;
    }

    @Override
    public Optional<Person> findByAliasName(String aliasName) {
        return springDataPersonRepository.findByAliasName(aliasName)
                .map(personMapper::toDomain);
    }

    @Override
    public Optional<Person> findByAccountId(UUID accountId) {
        return springDataPersonRepository.findByAccountId(accountId)
                .map(personMapper::toDomain);
    }

    @Override
    public Optional<Person> findById(UUID id) {
        return springDataPersonRepository.findById(id)
                .map(personMapper::toDomain);
    }

    @Override
    public Optional<UUID> findIdByAliasName(String aliasName) {
        return springDataPersonRepository.findIdByAliasEntity_AliasName(aliasName);
    }

    @Override
    public List<Person> findAll() {
        return springDataPersonRepository.findAll()
                .stream()
                .map(personMapper::toDomain)
                .toList();
    }

    @Override
    public List<Person> findAllByAliasNameIn(Collection<String> aliasNames) {
        if (aliasNames == null || aliasNames.isEmpty()) {
            return List.of();
        }
        return springDataPersonRepository.findAllByAliasNameIn(aliasNames)
                .stream()
                .map(personMapper::toDomain)
                .toList();
    }

    @Override
    public List<Person> findAllByAccountIdIn(Collection<UUID> accountIds) {
        if (accountIds == null || accountIds.isEmpty()) {
            return List.of();
        }
        return springDataPersonRepository.findAllByAccountIdIn(accountIds)
                .stream()
                .map(personMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<String> findAliasNameById(UUID id) {
        return springDataPersonRepository.findAliasNameById(id);
    }

    @Override
    public Optional<String> findPhotoUrlByAliasName(String aliasName) {
        return springDataPersonRepository.findPhotoUrlByAliasName(aliasName);
    }

    @Override
    public Map<String, String> findPhotoUrlsByAliasNameIn(Collection<String> aliasNames) {
        if (aliasNames == null || aliasNames.isEmpty()) return Map.of();
        return springDataPersonRepository.findPhotoUrlsByAliasNameIn(aliasNames)
                .stream()
                .filter(row -> row[1] != null)
                .collect(java.util.stream.Collectors.toMap(row -> (String) row[0], row -> (String) row[1], (a, b) -> a));
    }

    @Override
    @Transactional
    public Person save(Person person) {
        var entity = personMapper.toEntity(person);
        var savedEntity = springDataPersonRepository.save(entity);
        return personMapper.toDomain(savedEntity);
    }

}