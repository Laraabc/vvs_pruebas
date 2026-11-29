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

import es.udc.paproject.backend.model.exceptions.PermissionException;
import es.udc.paproject.backend.rest.common.CommonControllerAdvice;
import es.udc.paproject.backend.rest.common.ErrorsDto;

@ExtendWith(MockitoExtension.class)
class CommonControllerAdviceTest {

    private static final String PERMISSION_EXCEPTION_CODE = "project.exceptions.PermissionException";
    private static final Locale LOCALE = Locale.ENGLISH;

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private CommonControllerAdvice advice;

    @Test
    void testHandlePermissionExceptionReturnsTheMessage() {
        when(messageSource.getMessage(PERMISSION_EXCEPTION_CODE, null, PERMISSION_EXCEPTION_CODE,
                LOCALE)).thenReturn("operation not permitted");

        ErrorsDto result = advice.handlePermissionException(new PermissionException(), LOCALE);

        assertEquals("operation not permitted", result.getGlobalError());
    }

    @Test
    void testHandlePermissionExceptionUsesThePermissionMessageKey() {
        advice.handlePermissionException(new PermissionException(), LOCALE);

        verify(messageSource).getMessage(PERMISSION_EXCEPTION_CODE, null, PERMISSION_EXCEPTION_CODE,
                LOCALE);
    }
}
