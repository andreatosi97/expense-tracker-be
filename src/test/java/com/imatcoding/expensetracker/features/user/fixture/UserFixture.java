package com.imatcoding.expensetracker.features.user.fixture;

import com.imatcoding.expensetracker.features.user.model.dto.CreateUserIn;

public class UserFixture {

    public static final String USERNAME = "test-user";
    public static final String PASSWORD = "test-password";
    public static final String HASHED_PASSWORD = "hashed-password";

    private UserFixture() {
        throw new UnsupportedOperationException("This class cannot be instantiated");
    }

    public static CreateUserIn createUserIn() {
        return new CreateUserIn(USERNAME, PASSWORD);
    }
}
