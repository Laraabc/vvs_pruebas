package rest.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.io.IOException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import es.udc.paproject.backend.rest.common.JwtFilter;
import es.udc.paproject.backend.rest.common.JwtGenerator;
import es.udc.paproject.backend.rest.common.JwtInfo;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
class JwtFilterTest {

    private static final String VALID_TOKEN = "valid-token";
    private static final String INVALID_TOKEN = "invalid-token";

    @Mock
    private JwtGenerator jwtGenerator;

    private JwtFilter jwtFilter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private MockFilterChain filterChain;

    @BeforeEach
    void setUp() {
        jwtFilter = new JwtFilter(jwtGenerator);
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = new MockFilterChain();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void testDoFilterWithoutAuthorizationHeaderContinuesChain() throws ServletException, IOException {
        jwtFilter.doFilter(request, response, filterChain);

        assertSame(request, filterChain.getRequest());
    }

    @Test
    void testDoFilterWithNonBearerAuthorizationHeaderDoesNotSetUserId() throws ServletException, IOException {
        request.addHeader(HttpHeaders.AUTHORIZATION, "Basic dXNlcjpwYXNzd29yZA==");

        jwtFilter.doFilter(request, response, filterChain);

        assertNull(request.getAttribute("userId"));
    }

    @Test
    void testDoFilterWithValidTokenSetsUserId() throws ServletException, IOException {
        when(jwtGenerator.getInfo(VALID_TOKEN)).thenReturn(new JwtInfo(7L, "USER"));
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN);

        jwtFilter.doFilter(request, response, filterChain);

        assertEquals(7L, request.getAttribute("userId"));
    }

    @Test
    void testDoFilterWithInvalidTokenReturnsUnauthorized() throws ServletException, IOException {
        when(jwtGenerator.getInfo(INVALID_TOKEN)).thenThrow(new MalformedJwtException("invalid token"));
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + INVALID_TOKEN);

        jwtFilter.doFilter(request, response, filterChain);

        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
    }

    @Test
    void testDoFilterWithValidTokenSetsServiceToken() throws ServletException, IOException {
        when(jwtGenerator.getInfo(VALID_TOKEN)).thenReturn(new JwtInfo(7L, "USER"));
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN);

        jwtFilter.doFilter(request, response, filterChain);

        assertEquals(VALID_TOKEN, request.getAttribute("serviceToken"));
    }

    @Test
    void testDoFilterWithValidTokenConfiguresRoleInSecurityContext() throws ServletException, IOException {
        when(jwtGenerator.getInfo(VALID_TOKEN)).thenReturn(new JwtInfo(7L, "USER"));
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN);

        jwtFilter.doFilter(request, response, filterChain);

        assertTrue(SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_USER")));
    }

    @Test
    void testDoFilterWithValidTokenContinuesChain() throws ServletException, IOException {
        when(jwtGenerator.getInfo(VALID_TOKEN)).thenReturn(new JwtInfo(7L, "USER"));
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN);

        jwtFilter.doFilter(request, response, filterChain);

        assertSame(request, filterChain.getRequest());
    }

}
