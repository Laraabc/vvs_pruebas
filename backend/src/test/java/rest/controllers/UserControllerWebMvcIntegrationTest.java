package rest.controllers;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class UserControllerWebMvcIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserDao userDao;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    private User user;
    private String signUpUserName;
    private String signUpEmail;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString();
        user = new User("login" + suffix, passwordEncoder.encode("secret"), "Alice",
                "Example", "login" + suffix + "@example.com");
        user.setRole(User.RoleType.USER);
        userDao.save(user);
        signUpUserName = "signup" + suffix;
        signUpEmail = signUpUserName + "@example.com";
    }

    private String signUpContent(String userName, String email) {
        return """
                {"userName":"%s","password":"secret","firstName":"Alice",
                 "lastName":"Example","email":"%s"}
                """.formatted(userName, email);
    }

    private String loginContent(String userName, String password) {
        return """
                {"userName":"%s","password":"%s"}
                """.formatted(userName, password);
    }

    @Test
    void signUpReturnsCreatedStatus() throws Exception {
        mockMvc.perform(post("/users/signUp").contentType(MediaType.APPLICATION_JSON)
                        .content(signUpContent(signUpUserName, signUpEmail)))
                .andExpect(status().isCreated());
    }

    @Test
    void signUpReturnsLocationContainingCreatedUserId() throws Exception {
        mockMvc.perform(post("/users/signUp").contentType(MediaType.APPLICATION_JSON)
                        .content(signUpContent(signUpUserName, signUpEmail)))
                .andExpect(header().string("Location", endsWith("/users/signUp/"
                        + userDao.findByUserName(signUpUserName).orElseThrow().getId())));
    }

    @Test
    void signUpReturnsServiceToken() throws Exception {
        mockMvc.perform(post("/users/signUp").contentType(MediaType.APPLICATION_JSON)
                        .content(signUpContent(signUpUserName, signUpEmail)))
                .andExpect(jsonPath("$.serviceToken").isNotEmpty());
    }

    @Test
    void signUpReturnsCreatedUserId() throws Exception {
        mockMvc.perform(post("/users/signUp").contentType(MediaType.APPLICATION_JSON)
                        .content(signUpContent(signUpUserName, signUpEmail)))
                .andExpect(jsonPath("$.user.id").isNumber());
    }

    @Test
    void signUpReturnsUserName() throws Exception {
        mockMvc.perform(post("/users/signUp").contentType(MediaType.APPLICATION_JSON)
                        .content(signUpContent(signUpUserName, signUpEmail)))
                .andExpect(jsonPath("$.user.userName").value(signUpUserName));
    }

    @Test
    void signUpReturnsUserRole() throws Exception {
        mockMvc.perform(post("/users/signUp").contentType(MediaType.APPLICATION_JSON)
                        .content(signUpContent(signUpUserName, signUpEmail)))
                .andExpect(jsonPath("$.user.role").value("USER"));
    }

    @Test
    void signUpRejectsInvalidEmail() throws Exception {
        mockMvc.perform(post("/users/signUp").contentType(MediaType.APPLICATION_JSON)
                        .content(signUpContent(signUpUserName, "invalid-email")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void signUpIdentifiesInvalidEmailField() throws Exception {
        mockMvc.perform(post("/users/signUp").contentType(MediaType.APPLICATION_JSON)
                        .content(signUpContent(signUpUserName, "invalid-email")))
                .andExpect(jsonPath("$.fieldErrors[0].fieldName").value("email"));
    }

    @Test
    void signUpRejectsDuplicateUserName() throws Exception {
        mockMvc.perform(post("/users/signUp").contentType(MediaType.APPLICATION_JSON)
                        .content(signUpContent(user.getUserName(), signUpEmail)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void signUpReturnsDuplicateUserError() throws Exception {
        mockMvc.perform(post("/users/signUp").contentType(MediaType.APPLICATION_JSON)
                        .content(signUpContent(user.getUserName(), signUpEmail)))
                .andExpect(jsonPath("$.globalError").isNotEmpty());
    }

    @Test
    void loginReturnsOkStatus() throws Exception {
        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginContent(user.getUserName(), "secret")))
                .andExpect(status().isOk());
    }

    @Test
    void loginReturnsServiceToken() throws Exception {
        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginContent(user.getUserName(), "secret")))
                .andExpect(jsonPath("$.serviceToken").isNotEmpty());
    }

    @Test
    void loginReturnsUserName() throws Exception {
        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginContent(user.getUserName(), "secret")))
                .andExpect(jsonPath("$.user.userName").value(user.getUserName()));
    }

    @Test
    void loginReturnsUserId() throws Exception {
        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginContent(user.getUserName(), "secret")))
                .andExpect(jsonPath("$.user.id").value(user.getId()));
    }

    @Test
    void loginMapsIncorrectCredentialsToNotFound() throws Exception {
        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginContent(user.getUserName(), "wrong")))
                .andExpect(status().isNotFound());
    }

    @Test
    void loginReturnsIncorrectCredentialsMessage() throws Exception {
        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginContent(user.getUserName(), "wrong")))
                .andExpect(jsonPath("$.globalError").value("incorrect user or password"));
    }

    @Test
    void loginRejectsMissingUserName() throws Exception {
        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"password":"secret"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginIdentifiesMissingUserNameField() throws Exception {
        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"password":"secret"}
                                """))
                .andExpect(jsonPath("$.fieldErrors[0].fieldName").value("userName"));
    }

    @Test
    void loginFromServiceTokenReturnsOkStatus() throws Exception {
        mockMvc.perform(post("/users/loginFromServiceToken")
                        .requestAttr("userId", user.getId())
                        .requestAttr("serviceToken", "existing-token"))
                .andExpect(status().isOk());
    }

    @Test
    void loginFromServiceTokenReturnsReceivedToken() throws Exception {
        mockMvc.perform(post("/users/loginFromServiceToken")
                        .requestAttr("userId", user.getId())
                        .requestAttr("serviceToken", "existing-token"))
                .andExpect(jsonPath("$.serviceToken").value("existing-token"));
    }

    @Test
    void loginFromServiceTokenReturnsUserName() throws Exception {
        mockMvc.perform(post("/users/loginFromServiceToken")
                        .requestAttr("userId", user.getId())
                        .requestAttr("serviceToken", "existing-token"))
                .andExpect(jsonPath("$.user.userName").value(user.getUserName()));
    }

    @Test
    void loginFromServiceTokenMapsMissingUserToNotFound() throws Exception {
        mockMvc.perform(post("/users/loginFromServiceToken")
                        .requestAttr("userId", -999L)
                        .requestAttr("serviceToken", "existing-token"))
                .andExpect(status().isNotFound());
    }

    @Test
    void loginFromServiceTokenReturnsMissingUserError() throws Exception {
        mockMvc.perform(post("/users/loginFromServiceToken")
                        .requestAttr("userId", -999L)
                        .requestAttr("serviceToken", "existing-token"))
                .andExpect(jsonPath("$.globalError").isNotEmpty());
    }

    @Test
    void updateProfileReturnsOkStatus() throws Exception {
        mockMvc.perform(put("/users/{id}", user.getId()).requestAttr("userId", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileContent()))
                .andExpect(status().isOk());
    }

    @Test
    void updateProfileReturnsUserName() throws Exception {
        mockMvc.perform(put("/users/{id}", user.getId()).requestAttr("userId", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileContent()))
                .andExpect(jsonPath("$.userName").value(user.getUserName()));
    }

    @Test
    void updateProfileReturnsUpdatedFirstName() throws Exception {
        mockMvc.perform(put("/users/{id}", user.getId()).requestAttr("userId", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileContent()))
                .andExpect(jsonPath("$.firstName").value("Alicia"));
    }

    @Test
    void updateProfileReturnsUpdatedEmail() throws Exception {
        mockMvc.perform(put("/users/{id}", user.getId()).requestAttr("userId", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileContent()))
                .andExpect(jsonPath("$.email").value("alicia@example.com"));
    }

    @Test
    void updateProfileRejectsDifferentUserId() throws Exception {
        mockMvc.perform(put("/users/{id}", user.getId() + 1).requestAttr("userId", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileContent()))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateProfileReturnsPermissionError() throws Exception {
        mockMvc.perform(put("/users/{id}", user.getId() + 1).requestAttr("userId", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileContent()))
                .andExpect(jsonPath("$.globalError").isNotEmpty());
    }

    @Test
    void updateProfileRejectsInvalidEmail() throws Exception {
        mockMvc.perform(put("/users/{id}", user.getId()).requestAttr("userId", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Alicia","lastName":"Example","email":"invalid-email"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateProfileIdentifiesInvalidEmailField() throws Exception {
        mockMvc.perform(put("/users/{id}", user.getId()).requestAttr("userId", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Alicia","lastName":"Example","email":"invalid-email"}
                                """))
                .andExpect(jsonPath("$.fieldErrors[0].fieldName").value("email"));
    }

    private String profileContent() {
        return """
                {"firstName":"Alicia","lastName":"Example","email":"alicia@example.com"}
                """;
    }
}
