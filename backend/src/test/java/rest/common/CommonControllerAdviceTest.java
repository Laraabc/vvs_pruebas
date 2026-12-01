package rest.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

import java.util.Locale;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.exceptions.DuplicateInstanceException;
import es.udc.paproject.backend.model.exceptions.PermissionException;
import es.udc.paproject.backend.rest.common.CommonControllerAdvice;
import es.udc.paproject.backend.rest.common.ErrorsDto;

@ExtendWith(MockitoExtension.class)
class CommonControllerAdviceTest {

    private static final Locale LOCALE = Locale.ENGLISH;
    private static final String USER_ENTITY_KEY = "project.entities.user";
    private static final String INSTANCE_NOT_FOUND_KEY = "project.exceptions.InstanceNotFoundException";
    private static final String DUPLICATE_INSTANCE_KEY = "project.exceptions.DuplicateInstanceException";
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
    void testHandleDuplicateInstanceExceptionReturnsMessage() {
        DuplicateInstanceException exception =
                new DuplicateInstanceException(USER_ENTITY_KEY, "alice");
        when(messageSource.getMessage(USER_ENTITY_KEY, null, USER_ENTITY_KEY, LOCALE)).thenReturn("user");
        when(messageSource.getMessage(DUPLICATE_INSTANCE_KEY, new Object[] {"user", "alice"},
                DUPLICATE_INSTANCE_KEY, LOCALE)).thenReturn("user 'alice' already exists");

        ErrorsDto result = commonControllerAdvice.handleDuplicateInstanceException(exception, LOCALE);

        assertEquals("user 'alice' already exists", result.getGlobalError());
    }

    @Test
    void testHandleDuplicateInstanceExceptionPassesArgumentsInMessageOrder() {
        DuplicateInstanceException exception =
                new DuplicateInstanceException(USER_ENTITY_KEY, "alice");
        when(messageSource.getMessage(USER_ENTITY_KEY, null, USER_ENTITY_KEY, LOCALE)).thenReturn("user");

        commonControllerAdvice.handleDuplicateInstanceException(exception, LOCALE);

        verify(messageSource).getMessage(DUPLICATE_INSTANCE_KEY, new Object[] {"user", "alice"},
                DUPLICATE_INSTANCE_KEY, LOCALE);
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

    @Test
    void testHandleMethodArgumentNotValidExceptionMapeaFieldErrors() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("addPujaParamsDto", "valor", "must not be null");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ErrorsDto result = commonControllerAdvice.handleMethodArgumentNotValidException(ex);

        assertEquals("valor", result.getFieldErrors().get(0).getFieldName());
    }

    @Test
    void testHandleMethodArgumentNotValidExceptionSinErroresDevuelveListaVacia() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.emptyList());

        ErrorsDto result = commonControllerAdvice.handleMethodArgumentNotValidException(ex);

        assertTrue(result.getFieldErrors().isEmpty());
    }

}
