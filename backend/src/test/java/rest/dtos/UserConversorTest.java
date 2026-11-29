package rest.dtos;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.rest.dtos.AuthenticatedUserDto;
import es.udc.paproject.backend.rest.dtos.UserConversor;
import es.udc.paproject.backend.rest.dtos.UserDto;

class UserConversorTest {

    private User createUser(Long id, String userName, String firstName, String lastName,
            String email) {
        User user = new User(userName, "password", firstName, lastName, email);
        user.setId(id);
        user.setRole(User.RoleType.USER);
        return user;
    }

    private UserDto createUserDto(String userName, String password, String firstName,
            String lastName, String email) {
        UserDto userDto = new UserDto();
        userDto.setUserName(userName);
        userDto.setPassword(password);
        userDto.setFirstName(firstName);
        userDto.setLastName(lastName);
        userDto.setEmail(email);
        return userDto;
    }

    @Test
    void testToUserDto() {
        User user = createUser(17L, "alice", "Alice", "Smith", "alice@example.com");

        UserDto result = UserConversor.toUserDto(user);

        assertEquals(17L, result.getId());
    }

    @Test
    void testToUserDtoNullId() {
        User user = createUser(null, "new-user", "New", "User", "new@example.com");

        UserDto result = UserConversor.toUserDto(user);

        assertNull(result.getId());
    }

    @Test
    void testToUserDtoConvertsTheRoleToText() {
        User user = createUser(17L, "alice", "Alice", "Smith", "alice@example.com");

        UserDto result = UserConversor.toUserDto(user);

        assertEquals("USER", result.getRole());
    }

    /*
    @Test
    void testToUserDtoNullRole() {
        User user = new User("alice", "password", "Alice", "Smith", "alice@example.com");

        UserDto result = UserConversor.toUserDto(user);

        assertEquals("USER", result.getRole());
    }
    */

    /*
    @Test
    void testToUserDtoNullRoleEmptyConstructor() {
        User user = new User();

        UserDto result = UserConversor.toUserDto(user);

        assertEquals("USER", result.getRole());
    }
    */

    @Test
    void testToUserCopiesPassword() {
        UserDto userDto = createUserDto("alice", "plain-password", "Alice", "Smith",
                "alice@example.com");

        User result = UserConversor.toUser(userDto);

        assertEquals("plain-password", result.getPassword());
    }

    @Test
    void testToUserCopiesTheProfileFields() {
        UserDto userDto = createUserDto("alice", "plain-password", "Alice", "Smith",
                "alice@example.com");

        User result = UserConversor.toUser(userDto);

        assertEquals("Smith", result.getLastName());
    }

    @Test
    void testToUserWithoutAnId() {
        UserDto userDto = createUserDto("new-user", "password", "New", "User",
                "new@example.com");

        User result = UserConversor.toUser(userDto);

        assertNull(result.getId());
    }

    @Test
    void testToUserDoesNotCopyTheDtoRole() {
        UserDto userDto = createUserDto("alice", "password", "Alice", "Smith",
                "alice@example.com");
        userDto.setRole("USER");

        User result = UserConversor.toUser(userDto);

        assertNull(result.getRole());
    }

    @Test
    void testToAuthenticatedUserDtoCopiesServiceToken() {
        User user = createUser(17L, "alice", "Alice", "Smith", "alice@example.com");

        AuthenticatedUserDto result =
                UserConversor.toAuthenticatedUserDto("token-123", user);

        assertEquals("token-123", result.getServiceToken());
    }

    @Test
    void testToAuthenticatedUserDtoContainsUser() {
        User user = createUser(17L, "alice", "Alice", "Smith", "alice@example.com");

        AuthenticatedUserDto result =
                UserConversor.toAuthenticatedUserDto("token-123", user);

        assertEquals("alice", result.getUserDto().getUserName());
    }

    @Test
    void testToAuthenticatedUserDtoNullServiceToken() {
        User user = createUser(17L, "alice", "Alice", "Smith", "alice@example.com");

        AuthenticatedUserDto result =
                UserConversor.toAuthenticatedUserDto(null, user);

        assertNull(result.getServiceToken());
    }
}
