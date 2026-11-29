package rest.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.rest.common.JwtInfo;

class JwtInfoTest {

    private JwtInfo createJwtInfo() {
        return new JwtInfo(1L, "USER");
    }

    @Test
    void testSetUserIdUpdatesUserId() {
        JwtInfo info = createJwtInfo();

        info.setUserId(42L);

        assertEquals(42L, info.getUserId());
    }

    @Test
    void testSetUserIdAcceptsNull() {
        JwtInfo info = createJwtInfo();

        info.setUserId(null);

        assertNull(info.getUserId());
    }

    @Test
    void testSetRoleUpdatesRole() {
        JwtInfo info = createJwtInfo();

        info.setRole("ADMIN");

        assertEquals("ADMIN", info.getRole());
    }

    @Test
    void testSetRoleAcceptsNull() {
        JwtInfo info = createJwtInfo();

        info.setRole(null);

        assertNull(info.getRole());
    }

}
