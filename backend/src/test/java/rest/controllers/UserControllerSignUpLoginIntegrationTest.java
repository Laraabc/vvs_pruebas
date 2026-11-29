package rest.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;
import java.util.Locale;

import es.udc.paproject.backend.model.exceptions.IncorrectPasswordException;
import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.exceptions.DuplicateInstanceException;
import es.udc.paproject.backend.model.exceptions.IncorrectLoginException;
import es.udc.paproject.backend.rest.common.JwtGenerator;
import es.udc.paproject.backend.rest.controllers.UserController;
import es.udc.paproject.backend.rest.dtos.AuthenticatedUserDto;
import es.udc.paproject.backend.rest.dtos.LoginParamsDto;
import es.udc.paproject.backend.rest.dtos.UserDto;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class UserControllerSignUpLoginIntegrationTest {

    @Autowired
    private UserDao userDao;

    @Autowired
    private UserController userController;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtGenerator jwtGenerator;

    private User user;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString();
        user = new User("user" + suffix, passwordEncoder.encode("password"),
                "Alice", "Owner", suffix + "@example.com");
        user.setRole(User.RoleType.USER);
        userDao.save(user);

        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/users/signUp");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    private UserDto createUserDto(String userName, String password) {
        UserDto userDto = new UserDto();
        userDto.setUserName(userName);
        userDto.setPassword(password);
        userDto.setFirstName("Bob");
        userDto.setLastName("Smith");
        userDto.setEmail("bob@example.com");
        return userDto;
    }

    private LoginParamsDto createLoginParams(String userName, String password) {
        LoginParamsDto params = new LoginParamsDto();
        params.setUserName(userName);
        params.setPassword(password);
        return params;
    }

    @Test
    void testSignUpReturnsCreated() throws DuplicateInstanceException {
        ResponseEntity<AuthenticatedUserDto> result = userController.signUp(createUserDto("bob", "secret"));

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
    }

    @Test
    void testSignUpReturnsLocationWithUserId() throws DuplicateInstanceException {
        ResponseEntity<AuthenticatedUserDto> result = userController.signUp(createUserDto("bob", "secret"));
        Long id = userDao.findByUserName("bob").get().getId();

        assertTrue(result.getHeaders().getLocation().toString().endsWith("/users/signUp/" + id));
    }

    @Test
    void testSignUpReturnsUserName() throws DuplicateInstanceException {
        ResponseEntity<AuthenticatedUserDto> result = userController.signUp(createUserDto("bob", "secret"));

        assertEquals("bob", result.getBody().getUserDto().getUserName());
    }

    @Test
    void testSignUpReturnsUserRole() throws DuplicateInstanceException {
        ResponseEntity<AuthenticatedUserDto> result = userController.signUp(createUserDto("bob", "secret"));

        assertEquals("USER", result.getBody().getUserDto().getRole());
    }

    @Test
    void testSignUpReturnsValidServiceToken() throws DuplicateInstanceException {
        ResponseEntity<AuthenticatedUserDto> result = userController.signUp(createUserDto("bob", "secret"));
        Long id = userDao.findByUserName("bob").get().getId();

        assertEquals(id, jwtGenerator.getInfo(result.getBody().getServiceToken()).getUserId());
    }

    @Test
    void testSignUpPersistsUser() throws DuplicateInstanceException {
        userController.signUp(createUserDto("bob", "secret"));

        assertTrue(userDao.findByUserName("bob").isPresent());
    }

    @Test
    void testSignUpPersistsEncodedPassword() throws DuplicateInstanceException {
        userController.signUp(createUserDto("bob", "secret"));

        assertTrue(passwordEncoder.matches("secret", userDao.findByUserName("bob").get().getPassword()));
    }

    @Test
    void testSignUpWithDuplicateUserName() {
        assertThrows(DuplicateInstanceException.class,
                () -> userController.signUp(createUserDto(user.getUserName(), "secret")));
    }

    @Test
    void testSignUpWithDuplicateUserNameDoesNotSave() throws DuplicateInstanceException {
        long countBeforeDuplicate = userDao.count();
        assertEquals(countBeforeDuplicate, countAfterDuplicateSignUp());
    }

    @Test
    void testLoginReturnsUserName() throws IncorrectLoginException {
        AuthenticatedUserDto result = userController.login(createLoginParams(user.getUserName(), "password"));

        assertEquals(user.getUserName(), result.getUserDto().getUserName());
    }

    @Test
    void testLoginReturnsValidServiceToken() throws IncorrectLoginException {
        AuthenticatedUserDto result = userController.login(createLoginParams(user.getUserName(), "password"));

        assertEquals(user.getId(), jwtGenerator.getInfo(result.getServiceToken()).getUserId());
    }

    @Test
    void testLoginDoesNotReturnPassword() throws IncorrectLoginException {
        AuthenticatedUserDto result = userController.login(createLoginParams(user.getUserName(), "password"));

        assertNull(result.getUserDto().getPassword());
    }

    @Test
    void testLoginWithIncorrectPassword() {
        assertThrows(IncorrectLoginException.class,
                () -> userController.login(createLoginParams(user.getUserName(), "wrong-password")));
    }

    @Test
    void testLoginWithNonExistentUser() {
        assertThrows(IncorrectLoginException.class,
                () -> userController.login(createLoginParams("unknown", "password")));
    }

    @Test
    void testHandleIncorrectLoginExceptionUsesEnglishMessage() {
        assertEquals("incorrect user or password", userController.handleIncorrectLoginException(
                new IncorrectLoginException("alice", "wrong"), Locale.ENGLISH).getGlobalError());
    }

    @Test
    void testHandleIncorrectLoginExceptionUsesSpanishMessage() {
        assertEquals("usuario o contraseña erróneos", userController.handleIncorrectLoginException(
                new IncorrectLoginException("alice", "wrong"), Locale.forLanguageTag("es")).getGlobalError());
    }

    @Test
    void testHandleIncorrectPasswordExceptionUsesEnglishMessage() {
        assertEquals("Incorrect password", userController.handleIncorrectPasswordException(
                new IncorrectPasswordException(), Locale.ENGLISH).getGlobalError());
    }

    @Test
    void testHandleIncorrectPasswordExceptionUsesSpanishMessage() {
        assertEquals("Contraseña errónea", userController.handleIncorrectPasswordException(
                new IncorrectPasswordException(), Locale.forLanguageTag("es")).getGlobalError());
    }

    private long countAfterDuplicateSignUp() throws DuplicateInstanceException {
        try {
            userController.signUp(createUserDto(user.getUserName(), "secret"));
        } catch (DuplicateInstanceException expected) {
            return userDao.count();
        }
        throw new AssertionError("Expected duplicate user name to be rejected");
    }
}
