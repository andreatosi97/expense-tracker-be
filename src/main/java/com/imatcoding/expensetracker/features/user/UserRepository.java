package com.imatcoding.expensetracker.features.user;

import com.imatcoding.expensetracker.features.user.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByUsername(String username);
}
