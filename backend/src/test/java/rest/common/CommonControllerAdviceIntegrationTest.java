package rest.common;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.exceptions.PermissionException;
import es.udc.paproject.backend.rest.common.CommonControllerAdvice;
import es.udc.paproject.backend.rest.common.ErrorsDto;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
class CommonControllerAdviceIntegrationTest {

    @Autowired
    private CommonControllerAdvice advice;

    @Test
    void testHandlePermissionExceptionReturnsTheEnglishMessage() {
        ErrorsDto result = advice.handlePermissionException(new PermissionException(), Locale.ENGLISH);

        assertEquals("operation not permitted", result.getGlobalError());
    }

    @Test
    void testHandlePermissionExceptionReturnsTheSpanishMessage() {
        ErrorsDto result = advice.handlePermissionException(new PermissionException(),
                Locale.forLanguageTag("es"));

        assertEquals("operación no permitida", result.getGlobalError());
    }
}
