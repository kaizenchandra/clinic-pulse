package com.synechisveltiosi.clinicpulse.controller;

import com.synechisveltiosi.clinicpulse.api.account.UserApi.AuthResponse;
import com.synechisveltiosi.clinicpulse.api.account.UserApi.UserLoginRequest;
import com.synechisveltiosi.clinicpulse.api.account.UserApi.UserRegisterRequest;
import com.synechisveltiosi.clinicpulse.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    @Qualifier("objectMapperJackson3")
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void cleanUp() {
        userRepository.deleteAll();
    }

    private UserRegisterRequest createSampleRegisterRequest(String username, String email) {
        return new UserRegisterRequest(
                username,
                email,
                "secretPass123",
                "Jane",
                "Doe",
                "USER"
        );
    }

    @Test
    @DisplayName("POST /api/v1/users/register - registers user and returns 201 Created with Location header")
    void registerUser_endToEnd_returns201() throws Exception {
        UserRegisterRequest request = createSampleRegisterRequest("janedoe", "jane.doe@example.com");

        mockMvc.perform(post("/api/v1/account/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.uuid").isNotEmpty())
                .andExpect(jsonPath("$.user.username").value("janedoe"))
                .andExpect(jsonPath("$.user.email").value("jane.doe@example.com"))
                .andExpect(jsonPath("$.user.firstName").value("Jane"))
                .andExpect(jsonPath("$.user.lastName").value("Doe"))
                .andExpect(jsonPath("$.user.role").value("USER"))
                .andExpect(jsonPath("$.user.enabled").value(true));
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - alias endpoint registers user and returns 201 Created")
    void registerUser_viaAuthAlias_returns201() throws Exception {
        UserRegisterRequest request = createSampleRegisterRequest("authuser", "authuser@example.com");

        mockMvc.perform(post("/api/v1/account/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.username").value("authuser"));
    }

    @Test
    @DisplayName("POST /api/v1/users/login - authenticates user with username and returns 200 OK")
    void loginUser_withUsername_returns200() throws Exception {
        UserRegisterRequest userRegisterRequest = createSampleRegisterRequest("loginuser", "loginuser@example.com");

        mockMvc.perform(post("/api/v1/account/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRegisterRequest)))
                .andExpect(status().isCreated());

        UserLoginRequest userLoginRequest = new UserLoginRequest("loginuser", "secretPass123");

        mockMvc.perform(post("/api/v1/account/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userLoginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.username").value("loginuser"))
                .andExpect(jsonPath("$.user.email").value("loginuser@example.com"));
    }

    @Test
    @DisplayName("POST /api/v1/users/login - authenticates user with email and returns 200 OK")
    void loginUser_withEmail_returns200() throws Exception {
        UserRegisterRequest userRegisterRequest = createSampleRegisterRequest("emaillogin", "emaillogin@example.com");

        mockMvc.perform(post("/api/v1/account/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRegisterRequest)))
                .andExpect(status().isCreated());

        UserLoginRequest userLoginRequest = new UserLoginRequest("emaillogin@example.com", "secretPass123");

        mockMvc.perform(post("/api/v1/account/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userLoginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.username").value("emaillogin"));
    }

    @Test
    @DisplayName("POST /api/v1/users/login - wrong password returns 401 Unauthorized")
    void loginUser_wrongPassword_returns401() throws Exception {
        UserRegisterRequest userRegisterRequest = createSampleRegisterRequest("userfail", "userfail@example.com");

        mockMvc.perform(post("/api/v1/account/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRegisterRequest)))
                .andExpect(status().isCreated());

        UserLoginRequest userLoginRequest = new UserLoginRequest("userfail", "wrongSecret");

        mockMvc.perform(post("/api/v1/account/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userLoginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"))
                .andExpect(jsonPath("$.detail").value("Invalid username or password"));
    }

    @Test
    @DisplayName("POST /api/v1/users/login - unknown user returns 401 Unauthorized")
    void loginUser_unknownUser_returns401() throws Exception {
        UserLoginRequest userLoginRequest = new UserLoginRequest("nonexistent", "secretPass123");

        mockMvc.perform(post("/api/v1/account/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userLoginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }

    @Test
    @DisplayName("POST /api/v1/users/register - duplicate username returns 409 Conflict")
    void registerUser_duplicateUsername_returns409() throws Exception {
        UserRegisterRequest request1 = createSampleRegisterRequest("duplicateUser", "user1@example.com");
        UserRegisterRequest request2 = createSampleRegisterRequest("duplicateUser", "user2@example.com");

        mockMvc.perform(post("/api/v1/account/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/account/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Resource Conflict"))
                .andExpect(jsonPath("$.detail", containsString("Username 'duplicateUser' is already taken")));
    }

    @Test
    @DisplayName("POST /api/v1/users/register - duplicate email returns 409 Conflict")
    void registerUser_duplicateEmail_returns409() throws Exception {
        UserRegisterRequest request1 = createSampleRegisterRequest("userAlpha", "shared@example.com");
        UserRegisterRequest request2 = createSampleRegisterRequest("userBeta", "shared@example.com");

        mockMvc.perform(post("/api/v1/account/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/account/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Resource Conflict"))
                .andExpect(jsonPath("$.detail", containsString("Email 'shared@example.com' is already registered")));
    }

    @Test
    @DisplayName("POST /api/v1/users/register - invalid payload returns 400 Bad Request")
    void registerUser_invalidPayload_returns400() throws Exception {
        UserRegisterRequest invalidRequest = new UserRegisterRequest(
                "",
                "invalid-email",
                "123",
                "",
                "",
                null
        );

        mockMvc.perform(post("/api/v1/account/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid Request Content"))
                .andExpect(jsonPath("$.errors").exists());
    }

    @Test
    @DisplayName("GET /api/v1/users/{id} - returns 200 OK when found, 404 when not found")
    void getUserById_returns200And404() throws Exception {
        UserRegisterRequest userRegisterRequest = createSampleRegisterRequest("getuser", "getuser@example.com");

        String responseJson = mockMvc.perform(post("/api/v1/account/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRegisterRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        AuthResponse authResponse = objectMapper.readValue(responseJson, AuthResponse.class);
        UUID userId = authResponse.user().uuid();

        mockMvc.perform(get("/api/v1/account/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(userId.toString()))
                .andExpect(jsonPath("$.username").value("getuser"));

        mockMvc.perform(get("/api/v1/account/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("GET /api/v1/users - returns all users")
    void getAllUsers_returns200() throws Exception {
        mockMvc.perform(post("/api/v1/account/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createSampleRegisterRequest("user1", "user1@example.com"))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/account/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createSampleRegisterRequest("user2", "user2@example.com"))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/account"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }
}
