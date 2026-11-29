package rest.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.exceptions.DuplicateInstanceException;
import es.udc.paproject.backend.model.exceptions.PermissionException;
import es.udc.paproject.backend.rest.common.CommonControllerAdvice;
import es.udc.paproject.backend.rest.common.ErrorsDto;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
class CommonControllerAdviceIntegrationTest {

    private static final Locale LOCALE = Locale.ENGLISH;
    private static final String USER_ENTITY_KEY = "project.entities.user";
    private static final Long USER_ID = 7L;

    @Autowired
    private CommonControllerAdvice commonControllerAdvice;

    private InstanceNotFoundException createException() {
        return new InstanceNotFoundException(USER_ENTITY_KEY, USER_ID);
    }
    @Test
    void testHandleInstanceNotFoundExceptionReturnsMessage() {
        ErrorsDto result = commonControllerAdvice.handleInstanceNotFoundException(createException(), LOCALE);

        assertEquals("user with identifier '7' not found", result.getGlobalError());
    }

    @Test
    void testHandleInstanceNotFoundExceptionPassesArgumentsInMessageOrder() {
        ErrorsDto result = commonControllerAdvice.handleInstanceNotFoundException(createException(), LOCALE);

        assertFalse(result.getGlobalError().contains(USER_ENTITY_KEY));
    }

    @Test
    void testHandleDuplicateInstanceExceptionUsesEnglishMessage() {
        ErrorsDto result = commonControllerAdvice.handleDuplicateInstanceException(
                new DuplicateInstanceException(USER_ENTITY_KEY, "alice"), Locale.ENGLISH);
        assertEquals("user 'alice' already exists", result.getGlobalError());
    }

    @Test
    void testHandleDuplicateInstanceExceptionUsesSpanishMessage() {
        ErrorsDto result = commonControllerAdvice.handleDuplicateInstanceException(
                new DuplicateInstanceException(USER_ENTITY_KEY, "bob"), Locale.forLanguageTag("es"));
        assertEquals("ya existe usuario 'bob'", result.getGlobalError());
    }

    @Test
    void testHandlePermissionExceptionReturnsTheEnglishMessage() {
        ErrorsDto result = commonControllerAdvice.handlePermissionException(new PermissionException(), Locale.ENGLISH);

        assertEquals("operation not permitted", result.getGlobalError());
    }

    @Test
    void testHandlePermissionExceptionReturnsTheSpanishMessage() {
        ErrorsDto result = commonControllerAdvice.handlePermissionException(new PermissionException(),
                Locale.forLanguageTag("es"));

        assertEquals("operación no permitida", result.getGlobalError());
    }

}
