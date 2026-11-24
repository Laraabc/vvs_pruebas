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
        user = new User("bob", "plain-password", "Bob", "Smith", "bob@example.com");
    }

    @Test
    void testSignUpPersistsUserName() throws DuplicateInstanceException {
        userService.signUp(user);

        assertEquals("bob", userDao.findById(user.getId()).get().getUserName());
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

        assertEquals("bob@example.com", userDao.findById(user.getId()).get().getEmail());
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

        assertEquals(user.getId(), userService.login("bob", "plain-password").getId());
    }

    @Test
    void testSignUpWithDuplicateUserName() throws DuplicateInstanceException {
        userService.signUp(user);
        User duplicate = new User("bob", "other-password", "Robert", "Jones", "robert@example.com");

        assertThrows(DuplicateInstanceException.class,
                () -> userService.signUp(duplicate));
    }

    @Test
    void testSignUpWithDuplicateUserNameDoesNotSave() throws DuplicateInstanceException {
        userService.signUp(user);
        User duplicate = new User("bob", "other-password", "Robert", "Jones", "robert@example.com");

        assertThrows(DuplicateInstanceException.class,
                () -> userService.signUp(duplicate));

        assertEquals(1, userDao.count());
    }
}
