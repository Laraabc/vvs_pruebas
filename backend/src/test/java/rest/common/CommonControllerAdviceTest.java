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
import es.udc.paproject.backend.rest.common.CommonControllerAdvice;
import es.udc.paproject.backend.rest.common.ErrorsDto;

@ExtendWith(MockitoExtension.class)
class CommonControllerAdviceTest {

    private static final Locale LOCALE = Locale.ENGLISH;
    private static final String USER_ENTITY_KEY = "project.entities.user";
    private static final String INSTANCE_NOT_FOUND_KEY = "project.exceptions.InstanceNotFoundException";
    private static final Long USER_ID = 7L;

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

}
