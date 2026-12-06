package com.pey.api.features.peoples.infrastructure.dependencies;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.peoples.application.services.OwnPersonFinder;
import com.pey.api.features.peoples.application.usecases.DeletePerson;
import com.pey.api.features.peoples.application.usecases.GetPerson;
import com.pey.api.features.peoples.application.usecases.UpdatePerson;
import com.pey.api.features.peoples.domain.repositories.PersonRepository;
import com.pey.api.features.peoples.infrastructure.adapters.MySQLPersonRepository;
import com.pey.api.features.peoples.infrastructure.adapters.PersonJpaRepository;
import com.pey.api.features.peoples.infrastructure.controllers.PersonController;
import com.pey.api.features.users.domain.repositories.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PersonDependencies {

    @Bean
    public PersonRepository personRepository(PersonJpaRepository jpaRepository) {
        return new MySQLPersonRepository(jpaRepository);
    }

    @Bean
    public OwnPersonFinder ownPersonFinder(UserRepository userRepository, PersonRepository personRepository) {
        return new OwnPersonFinder(userRepository, personRepository);
    }

    @Bean
    public GetPerson getPerson(OwnPersonFinder finder) {
        return new GetPerson(finder);
    }

    @Bean
    public UpdatePerson updatePerson(OwnPersonFinder finder, PersonRepository personRepository) {
        return new UpdatePerson(finder, personRepository);
    }

    @Bean
    public DeletePerson deletePerson(OwnPersonFinder finder, UserRepository userRepository,
                                     PersonRepository personRepository, TransactionRunner transactionRunner) {
        return new DeletePerson(finder, userRepository, personRepository, transactionRunner);
    }

    @Bean
    public PersonController personController(GetPerson getPerson, UpdatePerson updatePerson,
                                             DeletePerson deletePerson, RequestReader reader) {
        return new PersonController(getPerson, updatePerson, deletePerson, reader);
    }
}
