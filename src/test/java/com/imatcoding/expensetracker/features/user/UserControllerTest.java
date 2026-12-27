package com.imatcoding.expensetracker.features.user;

import com.imatcoding.expensetracker.common.config.JwtFilter;
import com.imatcoding.expensetracker.common.config.SecurityConfig;
import com.imatcoding.expensetracker.common.constants.EndpointConstants;
import com.imatcoding.expensetracker.features.user.fixture.UserFixture;
import com.imatcoding.expensetracker.features.user.model.dto.CreateUserIn;
import com.imatcoding.expensetracker.features.user.model.entity.UserEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Web slice: only UserController + @ControllerAdvice beans, UserService mocked.
@WebMvcTest(
        controllers = UserController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = {JwtFilter.class, SecurityConfig.class}))
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    JsonMapper jsonMapper;

    @MockitoBean
    UserService userService;

    @Test
    void create_returnsCreatedWhenInputValid() throws Exception {
        UserEntity user = new UserEntity(UserFixture.USERNAME, UserFixture.HASHED_PASSWORD);
        user.setId(1L);
        when(userService.create(UserFixture.USERNAME, UserFixture.PASSWORD)).thenReturn(user);

        CreateUserIn input = UserFixture.createUserIn();

        mockMvc.perform(post(EndpointConstants.USER_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.username").value(UserFixture.USERNAME));

        verify(userService).create(UserFixture.USERNAME, UserFixture.PASSWORD);
    }

    @Test
    void create_returns400WhenBlankUsername() throws Exception {
        CreateUserIn input = new CreateUserIn("", UserFixture.PASSWORD);

        mockMvc.perform(post(EndpointConstants.USER_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void create_returns400WhenBlankPassword() throws Exception {
        CreateUserIn input = new CreateUserIn(UserFixture.USERNAME, "");

        mockMvc.perform(post(EndpointConstants.USER_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void create_returns400WhenUsernameTooLong() throws Exception {
        CreateUserIn input = new CreateUserIn("0".repeat(51), UserFixture.PASSWORD);

        mockMvc.perform(post(EndpointConstants.USER_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void create_returns400WhenPasswordTooLong() throws Exception {
        CreateUserIn input = new CreateUserIn(UserFixture.USERNAME, "0".repeat(73));

        mockMvc.perform(post(EndpointConstants.USER_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void create_returns400WhenPasswordTooShort() throws Exception {
        CreateUserIn input = new CreateUserIn(UserFixture.USERNAME, "0".repeat(7));

        mockMvc.perform(post(EndpointConstants.USER_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }
}
