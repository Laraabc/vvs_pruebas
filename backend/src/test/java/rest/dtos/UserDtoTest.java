package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.rest.dtos.UserDto;

class UserDtoTest {

    @Test
    void testSetIdAndGetId() {
        UserDto userDto = new UserDto();
        userDto.setId(17L);

        assertEquals(17L, userDto.getId());
    }

    @Test
    void testSetIdToNullAndGetId() {
        UserDto userDto = new UserDto();
        userDto.setId(null);

        assertNull(userDto.getId());
    }

    @Test
    void testSetUserNameAndGetUserName() {
        UserDto userDto = new UserDto();
        userDto.setUserName("alice");

        assertEquals("alice", userDto.getUserName());
    }

    @Test
    void testConstructorWithNullUserName() {
        UserDto userDto = new UserDto(17L, null, "Alice", "Smith",
                "alice@example.com", "USER");

        assertNull(userDto.getUserName());
    }

    /*
    @Test
    void testSetUserNameToNullAndGetUserName() {
        UserDto userDto = new UserDto();
        userDto.setUserName(null);

        assertNull(userDto.getUserName());
    }
    */

    @Test
    void testSetPasswordAndGetPassword() {
        UserDto userDto = new UserDto();
        userDto.setPassword("password");

        assertEquals("password", userDto.getPassword());
    }

    @Test
    void testSetPasswordToNullAndGetPassword() {
        UserDto userDto = new UserDto();
        userDto.setPassword(null);

        assertNull(userDto.getPassword());
    }

    @Test
    void testSetFirstNameAndGetFirstName() {
        UserDto userDto = new UserDto();
        userDto.setFirstName("Alice");

        assertEquals("Alice", userDto.getFirstName());
    }

    /*
    @Test
    void testSetFirstNameToNullAndGetFirstName() {
        UserDto userDto = new UserDto();
        userDto.setFirstName(null);

        assertNull(userDto.getFirstName());
    }
    */

    @Test
    void testSetLastNameAndGetLastName() {
        UserDto userDto = new UserDto();
        userDto.setLastName("Smith");

        assertEquals("Smith", userDto.getLastName());
    }

    /*
    @Test
    void testSetLastNameToNullAndGetLastName() {
        UserDto userDto = new UserDto();
        userDto.setLastName(null);

        assertNull(userDto.getLastName());
    }
    */

    @Test
    void testSetEmailAndGetEmail() {
        UserDto userDto = new UserDto();
        userDto.setEmail("alice@example.com");

        assertEquals("alice@example.com", userDto.getEmail());
    }

    /*
    @Test
    void testSetEmailToNullAndGetEmail() {
        UserDto userDto = new UserDto();
        userDto.setEmail(null);

        assertNull(userDto.getEmail());
    }
    */


    @Test
    void testSetRoleAndGetRole() {
        UserDto userDto = new UserDto();
        userDto.setRole("USER");

        assertEquals("USER", userDto.getRole());
    }

    @Test
    void testSetRoleToNullAndGetRole() {
        UserDto userDto = new UserDto();
        userDto.setRole(null);

        assertNull(userDto.getRole());
    }
}
