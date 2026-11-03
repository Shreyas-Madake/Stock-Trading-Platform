    package com.trading.userservice.service;

    import com.trading.userservice.dto.AuthResponse;
    import com.trading.userservice.dto.LoginRequest;
    import com.trading.userservice.dto.RegisterRequest;
    import com.trading.userservice.dto.UserResponse;
    import com.trading.userservice.entity.User;
    import com.trading.userservice.repository.UserRepository;
    import lombok.RequiredArgsConstructor;
    import lombok.extern.slf4j.Slf4j;

    import org.springframework.kafka.core.KafkaTemplate;
    import org.springframework.security.crypto.password.PasswordEncoder;
    import org.springframework.stereotype.Service;

    import java.math.BigDecimal;
    import java.util.HashMap;
    import java.util.Map;

    @Service
    @Slf4j
    @RequiredArgsConstructor


    // service is for implementing the business logic of the application. It acts as an intermediary between the controller and the repository layers, handling data processing, validation, and other operations before interacting with the database or returning responses to the controller.
    // here we establish the methods from controller to service layer for user registration, login, profile retrieval, and fund management. Each method corresponds to a specific operation and uses the UserRepository to perform database interactions, as well as other components like PasswordEncoder and KafkaTemplate for additional functionality.
    public class UserService {


        private final UserRepository userRepository;// private final UserRepository userRepository; is used to inject the UserRepository dependency into the UserService class. This allows the service to interact with the database through the repository layer, enabling it to perform CRUD operations and other data-related tasks on the User entity.
        private final PasswordEncoder passwordEncoder;
        private final KafkaTemplate<String, Object> kafkaTemplate;


        private static final String USER_REGISTERED_TOPIC = "user.registered";// private static final String USER_REGISTERED_TOPIC = "user.registered"; is a constant that defines the name of the Kafka topic to which user registration events will be published. This topic is used for event-driven communication between services, allowing other services to listen for and react to user registration events.


            // Register a new user
        public AuthResponse register(RegisterRequest request) {// public AuthResponse register(RegisterRequest request) { is a method that handles the user registration process. It takes a RegisterRequest object as input, which contains the necessary information for creating a new user (e.g., email, password, first name, last name, and initial deposit). The method performs validation, saves the new user to the database, publishes a user registration event to Kafka, and returns an AuthResponse containing authentication tokens and user details.

            log.info("registering user: {}", request.getEmail());

            if (userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException(
                        "Email already registered " + request.getEmail());
            }

            User user = new User();
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setEmail(request.getEmail());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setWalletBalance(
                    request.getInitialDeposit() != null
                            ? request.getInitialDeposit()
                            : BigDecimal.valueOf(10000));

            User savedUser = userRepository.save(user);

            log.info("User registered: {}", savedUser.getId());

            // Publish user.registered event
            Map<String, Object> userRegisteredEvent = new HashMap<>();// Map<String, Object> userRegisteredEvent = new HashMap<>(); is used to create a new HashMap that will hold the details of the registered user. This map will be populated with key-value pairs representing the user's attributes (e.g., userId, email, firstName, lastName, walletBalance) and will be sent as the payload of the user registration event published to the Kafka topic.
            userRegisteredEvent.put("userId", savedUser.getId());
            userRegisteredEvent.put("email", savedUser.getEmail());
            userRegisteredEvent.put("firstName", savedUser.getFirstName());
            userRegisteredEvent.put("lastName", savedUser.getLastName());
            userRegisteredEvent.put("walletBalance", savedUser.getWalletBalance());

            kafkaTemplate.send(USER_REGISTERED_TOPIC, savedUser.getId(), userRegisteredEvent);// kafkaTemplate.send(USER_REGISTERED_TOPIC, savedUser.getId(), userRegisteredEvent); is used to publish the user registration event to the Kafka topic defined by USER_REGISTERED_TOPIC. The method takes three parameters: the topic name, the key (user ID), and the value (the userRegisteredEvent map). This allows other services to listen for and react to user registration events in an event-driven architecture.

            String token = generateAccessToken(savedUser.getId(), savedUser.getEmail());

            String refreshToken = generateRefreshToken(savedUser.getId());

            return buildAuthResponse(savedUser, token, refreshToken);
        }

        /**
         * Login
         */
        public AuthResponse login(LoginRequest request) {

            log.info("Login attempt: {}", request.getEmail());

            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException(
                            "User not found: " + request.getEmail()));

            if (!passwordEncoder.matches(
                    request.getPassword(), user.getPassword())) {
                throw new RuntimeException(
                        "Invalid Credentials");
            }

            log.info("Login successful: {}", user.getId());


            String token = generateAccessToken(user.getId(), user.getEmail());

            String refreshToken = generateRefreshToken(user.getId());

            return buildAuthResponse(user, token, refreshToken);
        }

        /**
         * Get User By Id.
         * Called by other services via Feign (internal)
         *
         * @param userId
         * @return
         */
        public UserResponse getUserById(String userId) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException(
                            "User not found: " + userId));

            return mapToResponse(user);
        }

        public UserResponse addFunds(String userId, BigDecimal amount) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException(
                            "User not found: " + userId));

            user.setWalletBalance(user.getWalletBalance().add(amount));
            User savedUser = userRepository.save(user);

            log.info("Funds added: {} to user: {}", amount, userId);
            return mapToResponse(user);
        }

        public UserResponse deductFunds(String userId, BigDecimal amount) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException(
                            "User not found: " + userId));

            if (user.getWalletBalance().compareTo(amount) < 0) {
                throw new RuntimeException("Insufficient wallet Balance");
            }

            user.setWalletBalance(user.getWalletBalance().subtract(amount));
            User savedUser = userRepository.save(user);

            log.info("Funds deducted: {} to user: {}", amount, userId);
            return mapToResponse(user);
        }

        public UserResponse creditFunds(String userId, BigDecimal amount) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException(
                            "User not found: " + userId));

            user.setWalletBalance(user.getWalletBalance().add(amount));
            User savedUser = userRepository.save(user);

            log.info("Funds credited: {} to user: {}", amount, userId);
            return mapToResponse(user);
        }

        private AuthResponse buildAuthResponse(User user, String token, String refreshToken) {
            AuthResponse response = new AuthResponse();
            // set fields...
            return response;
        }

        private UserResponse mapToResponse(User user) {
            UserResponse response = new UserResponse();
            response.setId(user.getId());
            response.setEmail(user.getEmail());
            response.setFirstName(user.getFirstName());
            response.setLastName(user.getLastName());
            response.setWalletBalance(user.getWalletBalance());
            response.setStatus(user.getStatus());
            response.setCreatedAt(user.getCreatedAt());

            return response;
        }
    }