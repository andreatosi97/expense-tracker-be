package com.imatcoding.expensetracker.features.user;

import com.imatcoding.expensetracker.common.exception.BusinessException;
import com.imatcoding.expensetracker.features.user.fixture.UserFixture;
import com.imatcoding.expensetracker.features.user.model.entity.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void create_returnsSavedUserWhenUsernameAvailable() {
        when(userRepository.existsByUsername(UserFixture.USERNAME)).thenReturn(false);
        when(passwordEncoder.encode(UserFixture.PASSWORD)).thenReturn(UserFixture.HASHED_PASSWORD);

        UserEntity saved = new UserEntity(UserFixture.USERNAME, UserFixture.HASHED_PASSWORD);
        saved.setId(1L);
        when(userRepository.save(any(UserEntity.class))).thenReturn(saved);

        UserEntity result = userService.create(UserFixture.USERNAME, UserFixture.PASSWORD);

        assertThat(result).isSameAs(saved);
        verify(passwordEncoder).encode(UserFixture.PASSWORD);
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void create_throwsConflictWhenUsernameTaken() {
        when(userRepository.existsByUsername(UserFixture.USERNAME)).thenReturn(true);

        assertThatThrownBy(() -> userService.create(UserFixture.USERNAME, UserFixture.PASSWORD))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> {
                    BusinessException be = (BusinessException) ex;
                    assertThat(be.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(be.getMessage()).isEqualTo("Username already taken");
                });

        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any());
    }
}
