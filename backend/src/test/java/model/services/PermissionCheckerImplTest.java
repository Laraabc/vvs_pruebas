package model.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.services.PermissionCheckerImpl;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.LongRange;

@ExtendWith(MockitoExtension.class)
class PermissionCheckerImplTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private PermissionCheckerImpl permissionChecker;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
    }

    @Test
    void testCheckUserWhenUserExistsReturnsUser() throws InstanceNotFoundException {
        when(userDao.findById(1L)).thenReturn(Optional.of(user));

        User result = permissionChecker.checkUser(1L);

        assertSame(user, result);
    }

    @Test
    void testCheckUserDelegatesArgument() throws InstanceNotFoundException {
        when(userDao.findById(1L)).thenReturn(Optional.of(user));

        permissionChecker.checkUser(1L);

        verify(userDao).findById(1L);
    }

    @Test
    void testCheckUserWhenUserDoesNotExist() {
        when(userDao.findById(999L)).thenReturn(Optional.empty());

        assertThrows(InstanceNotFoundException.class, () -> permissionChecker.checkUser(999L));
    }

    private InstanceNotFoundException captureInstanceNotFound(PermissionCheckerImpl checker, Long userId) {
        try {
            checker.checkUser(userId);
            return null;
        } catch (InstanceNotFoundException e) {
            return e;
        }
    }

    @Property(tries = 100)
    void propertyCheckUserWithNonExistentIdUsesIdAsKey(@ForAll @LongRange(min = 1) long userId) {
        UserDao propertyUserDao = mock(UserDao.class);
        when(propertyUserDao.findById(userId)).thenReturn(Optional.empty());
        PermissionCheckerImpl checker = new PermissionCheckerImpl();
        ReflectionTestUtils.setField(checker, "userDao", propertyUserDao);

        InstanceNotFoundException exception = captureInstanceNotFound(checker, userId);

        assertEquals(Long.valueOf(userId), exception.getKey());
    }

}
