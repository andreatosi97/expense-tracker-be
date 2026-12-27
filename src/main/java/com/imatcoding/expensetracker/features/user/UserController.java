package com.imatcoding.expensetracker.features.user;

import com.imatcoding.expensetracker.common.constants.EndpointConstants;
import com.imatcoding.expensetracker.common.model.ApiResult;
import com.imatcoding.expensetracker.features.user.model.dto.CreateUserIn;
import com.imatcoding.expensetracker.features.user.model.dto.CreateUserOut;
import com.imatcoding.expensetracker.features.user.model.entity.UserEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(EndpointConstants.USER_ENDPOINT)
@Tag(name = "Users", description = "User management APIs")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Create user", description = "Register a new user")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResult<CreateUserOut> create(@Valid @RequestBody CreateUserIn input) {
        UserEntity user = userService.create(input.username(), input.password());
        return new ApiResult<>(
                new CreateUserOut(user.getId(), user.getUsername())
        );
    }
}
