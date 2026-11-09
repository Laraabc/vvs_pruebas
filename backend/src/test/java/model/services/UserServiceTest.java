package model.services;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.exceptions.IncorrectLoginException;
import es.udc.paproject.backend.model.exceptions.IncorrectPasswordException;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.services.PermissionChecker;
import es.udc.paproject.backend.model.services.UserServiceImpl;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private PermissionChecker permissionChecker;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private UserDao userDao;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    private final Long EXISTING_ID = Long.valueOf(7);
    private final Long NON_EXISTENT_ID = Long.valueOf(-1);

    @BeforeEach
    void setUp() {
        user = new User("alice", "plain-password", "Alice", "Smith", "alice@example.com");
        user.setId(EXISTING_ID);
    }

    @Test
    void testLogin() throws IncorrectLoginException {
        when(userDao.findByUserName("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("plain-password", "encoded-password")).thenReturn(true);
        user.setPassword("encoded-password");

        User result = userService.login("alice", "plain-password");

        assertEquals(user, result);
    }

    @Test
    void testLoginWithNonExistentUser() {
        when(userDao.findByUserName("unknown")).thenReturn(Optional.empty());

        assertThrows(IncorrectLoginException.class, () -> userService.login("unknown", "password"));
    }

    @Test
    void testLoginWithIncorrectPassword() {
        user.setPassword("password");
        when(userDao.findByUserName("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "password")).thenReturn(false);

        assertThrows(IncorrectLoginException.class, () -> userService.login("alice", "wrong-password"));
    }

    @Test
    void testLoginFromId() throws InstanceNotFoundException {
        when(permissionChecker.checkUser(EXISTING_ID)).thenReturn(user);

        User result = userService.loginFromId(EXISTING_ID);

        assertEquals(user.getUserName(), result.getUserName());
    }

    @Test
    void testLoginFromNonExistentId() throws InstanceNotFoundException {
        when(permissionChecker.checkUser(NON_EXISTENT_ID))
                .thenThrow(new InstanceNotFoundException("project.entities.user", NON_EXISTENT_ID));
       
        assertThrows(InstanceNotFoundException.class,
                () -> userService.loginFromId(NON_EXISTENT_ID));
    }

    @Test
    void testUpdateProfile() throws InstanceNotFoundException {
        when(permissionChecker.checkUser(EXISTING_ID)).thenReturn(user);

        User result = userService.updateProfile(EXISTING_ID, "Alicia", "Jones", "alicia@example.com");

        assertEquals(user.getLastName(), result.getLastName());
    }

    @Test
    void testUpdateProfilePersistsFirstName() throws InstanceNotFoundException {
        when(permissionChecker.checkUser(EXISTING_ID)).thenReturn(user);

        User result = userService.updateProfile(EXISTING_ID, "Alicia", "Jones", "alicia@example.com");

        assertEquals(user.getFirstName(), result.getFirstName());
    }

    @Test
    void testUpdateProfilePersistsEmail() throws InstanceNotFoundException {
        when(permissionChecker.checkUser(EXISTING_ID)).thenReturn(user);

        User result = userService.updateProfile(EXISTING_ID, "Alicia", "Jones", "alicia@example.com");

        assertEquals(user.getEmail(), result.getEmail());
    }

    @Test
    void testUpdateProfileWithNonExistentId() throws InstanceNotFoundException {
        when(permissionChecker.checkUser(NON_EXISTENT_ID))
                .thenThrow(new InstanceNotFoundException("project.entities.user", NON_EXISTENT_ID));

        assertThrows(InstanceNotFoundException.class,
                () -> userService.updateProfile(NON_EXISTENT_ID, "Alicia", "Jones", "alicia@example.com"));
    }

    @Test
    void testChangePassword() throws InstanceNotFoundException, IncorrectPasswordException, IncorrectLoginException {
        user.setPassword("old-encoded-password");
        when(permissionChecker.checkUser(EXISTING_ID)).thenReturn(user);
        when(passwordEncoder.matches("old-password", "old-encoded-password")).thenReturn(true);
        when(passwordEncoder.encode("new-password")).thenReturn("new-encoded-password");

        userService.changePassword(EXISTING_ID, "old-password", "new-password");
        assertEquals("new-encoded-password", user.getPassword());
    }

    @Test
    void testChangePasswordWithIncorrectCurrentPassword()
            throws InstanceNotFoundException {
        user.setPassword("old-encoded-password");
        when(permissionChecker.checkUser(EXISTING_ID)).thenReturn(user);
        when(passwordEncoder.matches("wrong-password", "old-encoded-password")).thenReturn(false);

        assertThrows(IncorrectPasswordException.class,
                () -> userService.changePassword(EXISTING_ID, "wrong-password", "new-password"));
    }

    @Test
    void testChangePasswordWithNonExistentId() throws InstanceNotFoundException {
        when(permissionChecker.checkUser(NON_EXISTENT_ID))
                .thenThrow(new InstanceNotFoundException("project.entities.user", NON_EXISTENT_ID));

        assertThrows(InstanceNotFoundException.class,
                () -> userService.changePassword(NON_EXISTENT_ID, "old-password", "new-password"));
    }
}