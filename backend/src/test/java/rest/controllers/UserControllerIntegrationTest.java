package rest.controllers;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.exceptions.IncorrectPasswordException;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.exceptions.PermissionException;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.rest.controllers.UserController;
import es.udc.paproject.backend.rest.dtos.AuthenticatedUserDto;
import es.udc.paproject.backend.rest.dtos.ChangePasswordParamsDto;
import es.udc.paproject.backend.rest.dtos.UserDto;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class UserControllerIntegrationTest {

    private static final Long NON_EXISTENT_ID = Long.valueOf(-1);
    private static final String SERVICE_TOKEN = "service-token";

    @Autowired
    private UserDao userDao;

    @Autowired
    private UserController userController;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("user", passwordEncoder.encode("password"),
                "Alice", "Owner", "alice@example.com");
        user.setRole(User.RoleType.USER);
        userDao.save(user);
    }

    private UserDto createUserDto(String userName, String firstName, String lastName, String email) {
        UserDto userDto = new UserDto();
        if (userName != null) {
            userDto.setUserName(userName);
            userDto.setPassword("password");
        }
        userDto.setFirstName(firstName);
        userDto.setLastName(lastName);
        userDto.setEmail(email);
        return userDto;
    }

    private ChangePasswordParamsDto createPasswordParams(String oldPassword, String newPassword) {
        ChangePasswordParamsDto params = new ChangePasswordParamsDto();
        params.setOldPassword(oldPassword);
        params.setNewPassword(newPassword);
        return params;
    }

    @Test
    void testLoginFromServiceToken() throws InstanceNotFoundException {
        AuthenticatedUserDto result =
                userController.loginFromServiceToken(user.getId(), SERVICE_TOKEN);

        assertEquals(SERVICE_TOKEN, result.getServiceToken());
    }

    @Test
    void testLoginFromServiceTokenWithNonExistentUser() {
        assertThrows(InstanceNotFoundException.class,
                () -> userController.loginFromServiceToken(NON_EXISTENT_ID, SERVICE_TOKEN));
    }

    @Test
    void testUpdateProfile() throws InstanceNotFoundException, PermissionException {
        UserDto request = createUserDto("Alice", "Jones", "Smith", "alice@example.com");

        UserDto result = userController.updateProfile(user.getId(), user.getId(), request);

        assertEquals("Smith", result.getLastName());
    }

    @Test
    void testUpdateProfilePersistFirstName() throws InstanceNotFoundException, PermissionException {
        UserDto request = createUserDto("Alice", "Jones", "Smith", "alice@example.com");

        UserDto result = userController.updateProfile(user.getId(), user.getId(), request);

        assertEquals("Jones", result.getFirstName());
    }

    @Test
    void testUpdateProfilePersistEmail() throws InstanceNotFoundException, PermissionException {
        UserDto request = createUserDto("Alice", "Jones", "Smith", "alice@example.com");

        UserDto result = userController.updateProfile(user.getId(), user.getId(), request);

        assertEquals("alice@example.com", result.getEmail());
    }

    @Test
    void testUpdateProfileRejectsAnotherUserId() {
        UserDto request = createUserDto("Alice", "Jones", "Smith", "alice@example.com");

        assertThrows(PermissionException.class,
                () -> userController.updateProfile(user.getId(), 99L, request));
    }

    @Test
    void testUpdateProfileWithNonExistentUser() {
        UserDto request = createUserDto("Alice", "Jones", "Smith", "alice@example.com");

        assertThrows(InstanceNotFoundException.class,
                () -> userController.updateProfile(NON_EXISTENT_ID, NON_EXISTENT_ID, request));
    }

    @Test
    void testChangePassword() throws InstanceNotFoundException, PermissionException, IncorrectPasswordException {
        ChangePasswordParamsDto params = createPasswordParams("password", "new-password");

        userController.changePassword(user.getId(), user.getId(), params);

        assertTrue(passwordEncoder.matches("new-password", user.getPassword()));
    }

    @Test
    void testChangePasswordRejectsAnotherUserId() {
        ChangePasswordParamsDto params = createPasswordParams("password", "new-password");

        assertThrows(PermissionException.class,
                () -> userController.changePassword(user.getId(), 99L, params));
    }

    @Test
    void testChangePasswordWithIncorrectPassword() {
        ChangePasswordParamsDto params = createPasswordParams("wrong-password", "new-password");

        assertThrows(IncorrectPasswordException.class,
                () -> userController.changePassword(user.getId(), user.getId(), params));
    }
}
