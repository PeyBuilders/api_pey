package com.pey.api.features.users.infrastructure.dependencies;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.users.application.usecases.DeleteUser;
import com.pey.api.features.users.application.usecases.UpdateUser;
import com.pey.api.features.users.domain.repositories.UserRepository;
import com.pey.api.features.users.infrastructure.adapters.MySQLUserRepository;
import com.pey.api.features.users.infrastructure.adapters.UserJpaRepository;
import com.pey.api.features.users.infrastructure.controllers.UserController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserDependencies {

    @Bean
    public UserRepository userRepository(UserJpaRepository jpaRepository) {
        return new MySQLUserRepository(jpaRepository);
    }

    @Bean
    public UpdateUser updateUser(UserRepository userRepository) {
        return new UpdateUser(userRepository);
    }

    @Bean
    public DeleteUser deleteUser(UserRepository userRepository) {
        return new DeleteUser(userRepository);
    }

    @Bean
    public UserController userController(UpdateUser updateUser, DeleteUser deleteUser, RequestReader reader) {
        return new UserController(updateUser, deleteUser, reader);
    }
}
