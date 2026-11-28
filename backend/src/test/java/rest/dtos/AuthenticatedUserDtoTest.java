package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.rest.dtos.AuthenticatedUserDto;
import es.udc.paproject.backend.rest.dtos.UserDto;

class AuthenticatedUserDtoTest {

    @Test
    void testSetServiceTokenUpdatesServiceToken() {
        AuthenticatedUserDto dto = new AuthenticatedUserDto();

        dto.setServiceToken("token-123");

        assertEquals("token-123", dto.getServiceToken());
    }

    @Test
    void testSetServiceTokenAcceptsNull() {
        AuthenticatedUserDto dto = new AuthenticatedUserDto("token-123", new UserDto());

        dto.setServiceToken(null);

        assertNull(dto.getServiceToken());
    }

    @Test
    void testSetUserDtoUpdatesUserDto() {
        AuthenticatedUserDto dto = new AuthenticatedUserDto();
        UserDto userDto = new UserDto();

        dto.setUserDto(userDto);

        assertSame(userDto, dto.getUserDto());
    }

    @Test
    void testSetUserDtoAcceptsNull() {
        AuthenticatedUserDto dto = new AuthenticatedUserDto("token-123", new UserDto());

        dto.setUserDto(null);

        assertNull(dto.getUserDto());
    }

}
