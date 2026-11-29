package model.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.exceptions.DuplicateInstanceException;
import es.udc.paproject.backend.model.exceptions.IncorrectLoginException;
import es.udc.paproject.backend.model.services.UserService;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class UserServiceSignUpIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserDao userDao;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    private User user;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString();
        user = new User("bob" + suffix, "plain-password", "Bob", "Smith", suffix + "@example.com");
    }

    @Test
    void testSignUpPersistsUserName() throws DuplicateInstanceException {
        userService.signUp(user);

        assertEquals(user.getUserName(), userDao.findById(user.getId()).get().getUserName());
    }

    @Test
    void testSignUpPersistsFirstName() throws DuplicateInstanceException {
        userService.signUp(user);

        assertEquals("Bob", userDao.findById(user.getId()).get().getFirstName());
    }

    @Test
    void testSignUpPersistsLastName() throws DuplicateInstanceException {
        userService.signUp(user);

        assertEquals("Smith", userDao.findById(user.getId()).get().getLastName());
    }

    @Test
    void testSignUpPersistsEmail() throws DuplicateInstanceException {
        userService.signUp(user);

        assertEquals(user.getEmail(), userDao.findById(user.getId()).get().getEmail());
    }

    @Test
    void testSignUpAssignsUserRole() throws DuplicateInstanceException {
        userService.signUp(user);

        assertEquals(User.RoleType.USER, userDao.findById(user.getId()).get().getRole());
    }

    @Test
    void testSignUpDoesNotStorePlainPassword() throws DuplicateInstanceException {
        userService.signUp(user);

        assertNotEquals("plain-password", userDao.findById(user.getId()).get().getPassword());
    }

    @Test
    void testSignUpStoresEncodedPassword() throws DuplicateInstanceException {
        userService.signUp(user);

        assertTrue(passwordEncoder.matches("plain-password",
                userDao.findById(user.getId()).get().getPassword()));
    }

    @Test
    void testSignUpThenLogin() throws DuplicateInstanceException, IncorrectLoginException {
        userService.signUp(user);

        assertEquals(user.getId(), userService.login(user.getUserName(), "plain-password").getId());
    }

    @Test
    void testSignUpWithDuplicateUserName() throws DuplicateInstanceException {
        userService.signUp(user);
        User duplicate = duplicateUser();

        assertThrows(DuplicateInstanceException.class,
                () -> userService.signUp(duplicate));
    }

    @Test
    void testSignUpWithDuplicateUserNameDoesNotSave() throws DuplicateInstanceException {
        userService.signUp(user);
        long countBeforeDuplicate = userDao.count();
        assertEquals(countBeforeDuplicate, countAfterDuplicateSignUp());
    }

    private User duplicateUser() {
        return new User(user.getUserName(), "other-password", "Robert", "Jones", "robert@example.com");
    }

    private long countAfterDuplicateSignUp() throws DuplicateInstanceException {
        try {
            userService.signUp(duplicateUser());
        } catch (DuplicateInstanceException expected) {
            return userDao.count();
        }
        throw new AssertionError("Expected duplicate user name to be rejected");
    }
}
