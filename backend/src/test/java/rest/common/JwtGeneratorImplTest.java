package rest.common;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import es.udc.paproject.backend.rest.common.JwtGeneratorImpl;
import es.udc.paproject.backend.rest.common.JwtInfo;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

class JwtGeneratorImplTest {

    private static final String SIGN_KEY = "test-sign-key-with-at-least-32-bytes";
    private static final long EXPIRATION_MINUTES = 60;

    private JwtGeneratorImpl jwtGenerator;

    @BeforeEach
    void setUp() {
        jwtGenerator = new JwtGeneratorImpl();
        ReflectionTestUtils.setField(jwtGenerator, "signKey", SIGN_KEY);
        ReflectionTestUtils.setField(jwtGenerator, "expirationMinutes", EXPIRATION_MINUTES);
    }

    private String createToken(Long userId, String role) {
        return Jwts.builder()
                .claim("userId", userId)
                .claim("role", role)
                .signWith(Keys.hmacShaKeyFor(SIGN_KEY.getBytes()))
                .compact();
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
    void testGenerateCreatesTokenWithUserId() {
        String token = jwtGenerator.generate(new JwtInfo(19L, "USER"));
        assertEquals(19L, jwtGenerator.getInfo(token).getUserId());
    }

    @Test
    void testGenerateCreatesTokenWithRole() {
        String token = jwtGenerator.generate(new JwtInfo(19L, "ADMIN"));
        assertEquals("ADMIN", jwtGenerator.getInfo(token).getRole());
    }

}
