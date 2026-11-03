package com.trading.userservice.controller;

import com.trading.userservice.dto.AuthResponse;
import com.trading.userservice.dto.LoginRequest;
import com.trading.userservice.dto.RegisterRequest;
import com.trading.userservice.dto.UserResponse;
import com.trading.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/users")// @RequestMapping("/api/v1/users") is used to define the base URL path for all the endpoints in this controller. In this case, all the endpoints will be prefixed with /api/v1/users, which helps to organize and version the API.
@Slf4j
@RequiredArgsConstructor

// controllers are used to handle incoming HTTP requests and return responses. They act as an interface between the client and the service layer of the application.

// here we made endpoints for user registration, login, profile retrieval, and fund management. Each endpoint corresponds to a specific HTTP method (POST or GET) and URL path, and they use the UserService to perform the necessary business logic.

public class UserController {

    private final UserService userService;
// post mapping is used to handle HTTP POST requests, which are typically used for creating new resources or submitting data to the server. In this case, the register and login endpoints are designed to handle user registration and login requests, respectively. The @RequestBody annotation is used to bind the incoming request body to the corresponding DTO (Data Transfer Object) classes (RegisterRequest and LoginRequest), allowing the controller to easily access the data sent by the client.
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {// @Valid is used to indicate that the request body should be validated against the constraints defined in the RegisterRequest class. If the validation fails, Spring will automatically return a 400 Bad Request response with details about the validation errors.
        return ResponseEntity.status(HttpStatus.CREATED)// status(HttpStatus.CREATED) is used to set the HTTP status code of the response to 201 Created, indicating that a new resource (user) has been successfully created as a result of the registration request.
                .body(userService.register(request));// body(userService.register(request)) is used to set the body of the response to the result of the userService.register(request) method call. This method is responsible for handling the registration logic and returning an AuthResponse object, which contains information about the newly registered user and any relevant authentication tokens.
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(userService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile(@RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable String userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @PostMapping("/{userId}/funds/add")
    public ResponseEntity<UserResponse> addFunds(
            @PathVariable String userId,
            @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(
                userService.addFunds(userId, amount));
    }

    @PostMapping("/{userId}/funds/deduct")
    public ResponseEntity<UserResponse> deductFunds(
            @PathVariable String userId,
            @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(
                userService.deductFunds(userId, amount));
    }

    @PostMapping("/{userId}/funds/credit")
    public ResponseEntity<UserResponse> creditFunds(
            @PathVariable String userId,
            @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(
                userService.creditFunds(userId, amount));
    }
}