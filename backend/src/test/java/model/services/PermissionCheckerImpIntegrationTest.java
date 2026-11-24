package model.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.services.PermissionChecker;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class PermissionCheckerImpIntegrationTest {

    private static final Long NON_EXISTENT_ID = Long.valueOf(-1);

    @Autowired
    private UserDao userDao;

    @Autowired
    private PermissionChecker permissionChecker;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("user", "password", "First", "Last", "user@example.com");
        user.setRole(User.RoleType.USER);
        userDao.save(user);
    }

    @Test
    void testCheckUserWhenUserExistsReturnsUser() throws InstanceNotFoundException {
        User result = permissionChecker.checkUser(user.getId());

        assertSame(user, result);
    }

    @Test
    void testCheckUserDelegatesArgument() throws InstanceNotFoundException {
        User result = permissionChecker.checkUser(user.getId());

        assertEquals(user.getId(), result.getId());
    }

    @Test
    void testCheckUserWhenUserDoesNotExist() {
        assertThrows(InstanceNotFoundException.class, () -> permissionChecker.checkUser(NON_EXISTENT_ID));
    }

}
