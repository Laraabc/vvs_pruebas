package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.rest.dtos.ChangePasswordParamsDto;

class ChangePasswordParamsDtoTest {

    @Test
    void testSetOldPasswordAndGetOldPassword() {
        ChangePasswordParamsDto params = new ChangePasswordParamsDto();
        params.setOldPassword("old-password");

        assertEquals("old-password", params.getOldPassword());
    }

    @Test
    void testSetOldPasswordToNullAndGetOldPassword() {
        ChangePasswordParamsDto params = new ChangePasswordParamsDto();
        params.setOldPassword(null);

        assertNull(params.getOldPassword());
    }

    @Test
    void testSetNewPasswordAndGetNewPassword() {
        ChangePasswordParamsDto params = new ChangePasswordParamsDto();
        params.setNewPassword("new-password");

        assertEquals("new-password", params.getNewPassword());
    }

    @Test
    void testSetNewPasswordToNullAndGetNewPassword() {
        ChangePasswordParamsDto params = new ChangePasswordParamsDto();
        params.setNewPassword(null);

        assertNull(params.getNewPassword());
    }
}
