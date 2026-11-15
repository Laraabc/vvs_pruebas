package model.services;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.services.PermissionCheckerImpl;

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

}
