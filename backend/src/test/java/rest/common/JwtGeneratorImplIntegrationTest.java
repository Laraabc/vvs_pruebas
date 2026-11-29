package rest.common;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.rest.common.JwtGenerator;
import es.udc.paproject.backend.rest.common.JwtInfo;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
class JwtGeneratorImplIntegrationTest {

    @Autowired
    private JwtGenerator jwtGenerator;

    private String createToken(Long userId, String role) {
        return jwtGenerator.generate(new JwtInfo(userId, role));
    }

    @Test
    void testGetInfoReturnsUserId() {
        String token = createToken(7L, "USER");

        assertEquals(7L, jwtGenerator.getInfo(token).getUserId());
    }

    @Test
    void testGetInfoReturnsRole() {
        String token = createToken(7L, "USER");

        assertEquals("USER", jwtGenerator.getInfo(token).getRole());
    }

    @Test
    void testGeneratePersistsUserIdInToken() {
        String token = jwtGenerator.generate(new JwtInfo(19L, "USER"));
        assertEquals(19L, jwtGenerator.getInfo(token).getUserId());
    }

    @Test
    void testGeneratePersistsRoleInToken() {
        String token = jwtGenerator.generate(new JwtInfo(19L, "ADMIN"));
        assertEquals("ADMIN", jwtGenerator.getInfo(token).getRole());
    }

}
