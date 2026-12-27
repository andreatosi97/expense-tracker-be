package com.imatcoding.expensetracker.features.auth;

import com.imatcoding.expensetracker.features.user.UserRepository;
import com.imatcoding.expensetracker.features.user.fixture.UserFixture;
import com.imatcoding.expensetracker.features.user.model.entity.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void loadUserByUsername_returnsUserDetailsWhenUserExists() {
        when(userRepository.findByUsername(UserFixture.USERNAME))
                .thenReturn(Optional.of(new UserEntity(UserFixture.USERNAME, UserFixture.HASHED_PASSWORD)));

        UserDetails details = userDetailsService.loadUserByUsername(UserFixture.USERNAME);

        assertThat(details.getUsername()).isEqualTo(UserFixture.USERNAME);
        assertThat(details.getPassword()).isEqualTo(UserFixture.HASHED_PASSWORD);
        assertThat(details.getAuthorities()).isEmpty();
        assertThat(details.isEnabled()).isTrue();
        assertThat(details.isAccountNonLocked()).isTrue();
        verify(userRepository).findByUsername(UserFixture.USERNAME);
    }

    @Test
    void loadUserByUsername_throwsWhenUserNotFound() {
        when(userRepository.findByUsername(UserFixture.USERNAME)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername(UserFixture.USERNAME))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
