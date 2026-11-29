package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.rest.dtos.UserConversor;
import es.udc.paproject.backend.rest.dtos.UserDto;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Provide;
import net.jqwik.api.Property;

class UserConversorPropertiesTest {

    @Property
    void toUserPreservesUserName(@ForAll("names") String userName) {
        UserDto userDto = createUserDto(userName, "password", "Alice", "Smith",
                "alice@example.com");

        User result = UserConversor.toUser(userDto);

        assertEquals(userName, result.getUserName());
    }

    @Property
    void toUserDoesNotCopyRole(@ForAll("names") String role) {
        UserDto userDto = createUserDto("alice", "password", "Alice", "Smith",
                "alice@example.com");
        userDto.setRole(role);

        User result = UserConversor.toUser(userDto);

        assertNull(result.getRole());
    }

    @Property
    void toUserPreservesPassword(@ForAll("names") String password) {
        UserDto userDto = createUserDto("alice", password, "Alice", "Smith",
                "alice@example.com");

        User result = UserConversor.toUser(userDto);

        assertEquals(password, result.getPassword());
    }

    @Property
    void toUserPreservesFirstName(@ForAll("names") String firstName) {
        UserDto userDto = createUserDto("alice", "password", firstName, "Smith",
                "alice@example.com");

        User result = UserConversor.toUser(userDto);

        assertEquals(firstName, result.getFirstName());
    }

    @Property
    void toUserPreservesLastName(@ForAll("names") String lastName) {
        UserDto userDto = createUserDto("alice", "password", "Alice", lastName,
                "alice@example.com");

        User result = UserConversor.toUser(userDto);

        assertEquals(lastName, result.getLastName());
    }

    @Property
    void toUserPreservesEmail(@ForAll("emails") String email) {
        UserDto userDto = createUserDto("alice", "password", "Alice", "Smith", email);

        User result = UserConversor.toUser(userDto);

        assertEquals(email, result.getEmail());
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

    @Provide
    Arbitrary<String> names() {
        return Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(60);
    }

    @Provide
    Arbitrary<String> emails() {
        return Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(60)
                .map(name -> name + "@example.com");
    }
}
