package model.services;

import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.exceptions.DuplicateInstanceException;
import es.udc.paproject.backend.model.services.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServicePropertiesTest {

    private static final String USER_NAME = "alice";
    private static final String PASSWORD = "plain-password";
    private static final String ENCODED_PASSWORD = "encoded-password";

    @Mock
    private UserDao userDao;
    @Mock
    private BCryptPasswordEncoder passwordEncoder;
    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(USER_NAME, PASSWORD, "Alice", "Smith", "alice@example.com");
    }

    @Test
    void signUpAssignsUserRole() throws DuplicateInstanceException {
        when(userDao.existsByUserName(USER_NAME)).thenReturn(false);
        when(passwordEncoder.encode(PASSWORD)).thenReturn(ENCODED_PASSWORD);
        userService.signUp(user);
        assertEquals(User.RoleType.USER, user.getRole());
    }

    @Test
    void signUpEncodesPassword() throws DuplicateInstanceException {
        when(userDao.existsByUserName(USER_NAME)).thenReturn(false);
        when(passwordEncoder.encode(PASSWORD)).thenReturn(ENCODED_PASSWORD);
        userService.signUp(user);
        assertEquals(ENCODED_PASSWORD, user.getPassword());
    }

    @Test
    void signUpChangesPlainPassword() throws DuplicateInstanceException {
        when(userDao.existsByUserName(USER_NAME)).thenReturn(false);
        when(passwordEncoder.encode(PASSWORD)).thenReturn(ENCODED_PASSWORD);
        userService.signUp(user);
        assertNotEquals(PASSWORD, user.getPassword());
    }

    @Test
    void signUpSavesUser() throws DuplicateInstanceException {
        when(userDao.existsByUserName(USER_NAME)).thenReturn(false);
        when(passwordEncoder.encode(PASSWORD)).thenReturn(ENCODED_PASSWORD);
        userService.signUp(user);
        verify(userDao).save(user);
    }

    @Test
    void signUpRejectsDuplicateUserName() {
        when(userDao.existsByUserName(USER_NAME)).thenReturn(true);
        assertThrows(DuplicateInstanceException.class, () -> userService.signUp(user));
    }

}
