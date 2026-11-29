package rest.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;

import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.exceptions.PermissionException;
import es.udc.paproject.backend.rest.common.CommonControllerAdvice;
import es.udc.paproject.backend.rest.common.ErrorsDto;

@ExtendWith(MockitoExtension.class)
class CommonControllerAdviceTest {

    private static final Locale LOCALE = Locale.ENGLISH;
    private static final String USER_ENTITY_KEY = "project.entities.user";
    private static final String INSTANCE_NOT_FOUND_KEY = "project.exceptions.InstanceNotFoundException";
    private static final Long USER_ID = 7L;
    private static final String PERMISSION_EXCEPTION_CODE = "project.exceptions.PermissionException";

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private CommonControllerAdvice commonControllerAdvice;

    private InstanceNotFoundException createException() {
        return new InstanceNotFoundException(USER_ENTITY_KEY, USER_ID);
    }

    @Test
    void testHandleInstanceNotFoundExceptionReturnsMessage() {
        when(messageSource.getMessage(USER_ENTITY_KEY, null, USER_ENTITY_KEY, LOCALE)).thenReturn("user");
        when(messageSource.getMessage(INSTANCE_NOT_FOUND_KEY, new Object[] {"user", "7"},
                INSTANCE_NOT_FOUND_KEY, LOCALE)).thenReturn("user with identifier '7' not found");

        ErrorsDto result = commonControllerAdvice.handleInstanceNotFoundException(createException(), LOCALE);

        assertEquals("user with identifier '7' not found", result.getGlobalError());
    }

    @Test
    void testHandleInstanceNotFoundExceptionPassesArgumentsInMessageOrder() {
        when(messageSource.getMessage(USER_ENTITY_KEY, null, USER_ENTITY_KEY, LOCALE)).thenReturn("user");

        commonControllerAdvice.handleInstanceNotFoundException(createException(), LOCALE);

        verify(messageSource).getMessage(INSTANCE_NOT_FOUND_KEY, new Object[] {"user", "7"},
                INSTANCE_NOT_FOUND_KEY, LOCALE);
    }

    @Test
    void testHandlePermissionExceptionReturnsTheMessage() {
        when(messageSource.getMessage(PERMISSION_EXCEPTION_CODE, null, PERMISSION_EXCEPTION_CODE,
                LOCALE)).thenReturn("operation not permitted");

        ErrorsDto result = commonControllerAdvice.handlePermissionException(new PermissionException(), LOCALE);

        assertEquals("operation not permitted", result.getGlobalError());
    }

    @Test
    void testHandlePermissionExceptionUsesThePermissionMessageKey() {
        commonControllerAdvice.handlePermissionException(new PermissionException(), LOCALE);

        verify(messageSource).getMessage(PERMISSION_EXCEPTION_CODE, null, PERMISSION_EXCEPTION_CODE,
                LOCALE);
    }
}