package rest.dtos;

import es.udc.paproject.backend.rest.dtos.LoginParamsDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoginParamsDtoTest {

    @Test
    void setUserNameAndGetUserName() {
        LoginParamsDto dto = new LoginParamsDto();
        dto.setUserName(" alice ");
        assertEquals("alice", dto.getUserName());
    }

    @Test
    void setDifferentUserNameAndGetUserName() {
        LoginParamsDto dto = new LoginParamsDto();
        dto.setUserName("bob");
        assertEquals("bob", dto.getUserName());
    }

    @Test
    void setPasswordAndGetPassword() {
        LoginParamsDto dto = new LoginParamsDto();
        dto.setPassword("secret");
        assertEquals("secret", dto.getPassword());
    }

    @Test
    void setDifferentPasswordAndGetPassword() {
        LoginParamsDto dto = new LoginParamsDto();
        dto.setPassword("another-secret");
        assertEquals("another-secret", dto.getPassword());
    }
}
