package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.rest.dtos.AuthenticatedUserDto;
import es.udc.paproject.backend.rest.dtos.UserConversor;
import es.udc.paproject.backend.rest.dtos.UserDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class UserConversorIntegrationTest {

    @Autowired
    private UserDao userDao;

    @PersistenceContext
    private EntityManager entityManager;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("user", "password", "Alice", "Smith", "user@example.com");
        user.setRole(User.RoleType.USER);
        userDao.save(user);
    }

    // Helper methods to reload the user and user DTO from the database
    private User reloadUser() {
        entityManager.flush();
        entityManager.clear();
        return userDao.findById(user.getId()).orElseThrow();
    }

    private UserDto reloadUserDto() {
        User persistedUser = reloadUser();
        UserDto userDto = UserConversor.toUserDto(persistedUser);
        userDto.setPassword(persistedUser.getPassword());
        return userDto;
    }

    @Test
    void testToUserDtoCopiesTheIdOfThePersistedUser() {
        assertEquals(user.getId(), UserConversor.toUserDto(reloadUser()).getId());
    }

    @Test
    void testToUserDtoConvertsTheRoleOfThePersistedUserToText() {
        assertEquals("USER", UserConversor.toUserDto(reloadUser()).getRole());
    }

    @Test
    void testToUserCopiesThePasswordOfThePersistedUser() {
        assertEquals("password", UserConversor.toUser(reloadUserDto()).getPassword());
    }

    @Test
    void testToUserCopiesTheLastNameOfThePersistedUser() {
        assertEquals("Smith", UserConversor.toUser(reloadUserDto()).getLastName());
    }

    @Test
    void testToAuthenticatedUserDtoContainsThePersistedUser() {
        AuthenticatedUserDto result =
                UserConversor.toAuthenticatedUserDto("service-token", reloadUser());

        assertEquals("user", result.getUserDto().getUserName());
    }

    @Test
    void testToAuthenticatedUserDtoCopiesTheServiceTokenIncludingNull() {
        AuthenticatedUserDto result =
                UserConversor.toAuthenticatedUserDto(null, reloadUser());

        assertNull(result.getServiceToken());
    }
}
