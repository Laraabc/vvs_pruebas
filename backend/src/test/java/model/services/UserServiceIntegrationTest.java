package model.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.exceptions.IncorrectLoginException;
import es.udc.paproject.backend.model.exceptions.IncorrectPasswordException;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.services.UserService;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class UserServiceIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserDao userDao;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    private User user;
    private final Long NON_EXISTENT_ID = Long.valueOf(-1);

    @BeforeEach
    void setUp() {
        user = new User("alice", passwordEncoder.encode("plain-password"),
                "Alice", "Smith", "alice@example.com");
        user.setRole(User.RoleType.USER);
        userDao.save(user);
    }

    @Test
    void testLogin() throws IncorrectLoginException {
        User result = userService.login("alice", "plain-password");

        assertEquals(user.getId(), result.getId());
    }

    @Test
    void testLoginWithNonExistentUser() {
        assertThrows(IncorrectLoginException.class,
                () -> userService.login("unknown", "password"));
    }

    @Test
    void testLoginRejectsIncorrectPassword() {
        assertThrows(IncorrectLoginException.class,
                () -> userService.login("alice", "wrong-password"));
    }

    @Test
    void testLoginFromId() throws InstanceNotFoundException {
        User result = userService.loginFromId(user.getId());

        assertEquals(user.getUserName(), result.getUserName());
    }

    @Test
    void testLoginFromNonExistentId() {
        assertThrows(InstanceNotFoundException.class,
                () -> userService.loginFromId(NON_EXISTENT_ID));
    }

    @Test
    void testUpdateProfile() throws InstanceNotFoundException {
        userService.updateProfile(user.getId(), "Alicia", "Jones", "alicia@example.com");
		
		assertEquals(user.getLastName(), userService.loginFromId(user.getId()).getLastName());
    }

    @Test
    void testUpdateProfilePersistFirstName() throws InstanceNotFoundException {
        userService.updateProfile(user.getId(), "Alicia", "Jones", "alicia@example.com");
		
		assertEquals(user.getFirstName(), userService.loginFromId(user.getId()).getFirstName());
    }

    @Test
    void testUpdateProfilePersistEmail() throws InstanceNotFoundException {
        userService.updateProfile(user.getId(), "Alicia", "Jones", "alicia@example.com");
		
		assertEquals(user.getEmail(), userService.loginFromId(user.getId()).getEmail());
    }

    @Test
    void testUpdateProfileWithNonExistentId() {
        assertThrows(InstanceNotFoundException.class,
                () -> userService.updateProfile(NON_EXISTENT_ID,
                        "Alicia", "Smith", "alicia@example.com"));
    }

    @Test
    void testChangePassword()
            throws InstanceNotFoundException, IncorrectPasswordException, IncorrectLoginException {
        userService.changePassword(user.getId(), "plain-password", "new-password");

        assertEquals(user.getId(),
                userService.login("alice", "new-password").getId());
    }

    @Test
    void testChangePasswordWithIncorrectCurrentPassword() {
        assertThrows(IncorrectPasswordException.class,
                () -> userService.changePassword(user.getId(),
                        "wrong-password", "new-password"));
    }

    @Test
    void testChangePasswordWithNonExistentId() {
        assertThrows(InstanceNotFoundException.class,
                () -> userService.changePassword(NON_EXISTENT_ID,
                        "plain-password", "new-password"));
    }
}
