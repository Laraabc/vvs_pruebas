package application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockStatic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import es.udc.paproject.backend.Application;

class ApplicationTest {

    private Application application;

    @BeforeEach
    void setUp() {
        application = new Application();
    }

    @Test
    void mainDelegatesToSpringApplication() {
        String[] args = {"example"};

        try (MockedStatic<SpringApplication> springApplication =
                mockStatic(SpringApplication.class)) {
            Application.main(args);

            springApplication.verify(() -> SpringApplication.run(Application.class, args));
        }
    }

    @Test
    void passwordEncoderIsNotNull() {
        assertNotNull(application.passwordEncoder());
    }

    @Test
    void passwordEncoderMatchesEncodedPassword() {
        BCryptPasswordEncoder encoder = application.passwordEncoder();

        assertTrue(encoder.matches("secret", encoder.encode("secret")));
    }

    @Test
    void messageSourceIsNotNull() {
        assertNotNull(application.messageSource());
    }

    @Test
    void messageSourceHasExpectedBasename() {
        assertTrue(reloadableMessageSource().getBasenameSet().contains("classpath:messages"));
    }

    @Test
    void messageSourceHasUtf8DefaultEncoding() {
        assertEquals("UTF-8", ReflectionTestUtils.getField(reloadableMessageSource(), "defaultEncoding"));
    }

    @Test
    void validatorIsNotNull() {
        assertNotNull(application.validator());
    }

    @Test
    void validatorHasMessageInterpolator() {
        LocalValidatorFactoryBean validator = application.validator();

        assertNotNull(ReflectionTestUtils.getField(validator, "messageInterpolator"));
    }

    private ReloadableResourceBundleMessageSource reloadableMessageSource() {
        return (ReloadableResourceBundleMessageSource) application.messageSource();
    }
}
