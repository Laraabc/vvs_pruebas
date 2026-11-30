package model.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.springframework.test.util.ReflectionTestUtils;

import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.services.PermissionCheckerImpl;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.LongRange;

class PermissionCheckerPropertiesTest {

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
