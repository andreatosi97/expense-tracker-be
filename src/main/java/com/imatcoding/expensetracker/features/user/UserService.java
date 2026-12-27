package com.imatcoding.expensetracker.features.user;

import com.imatcoding.expensetracker.common.exception.BusinessException;
import com.imatcoding.expensetracker.features.user.model.entity.UserEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public UserEntity create(String username, String password) {
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Username already taken");
        }

        String hashedPassword = passwordEncoder.encode(password);
        UserEntity user = new UserEntity(username, hashedPassword);
        return userRepository.save(user);
    }
}
