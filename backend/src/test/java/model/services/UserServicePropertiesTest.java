package model.services;

import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.exceptions.DuplicateInstanceException;
import es.udc.paproject.backend.model.services.UserServiceImpl;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Provide;
import net.jqwik.api.Property;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServicePropertiesTest {

    @Property
    void signUpGuardaUsuarioConRolYContrasenaCodificada(
            @ForAll("nombresUsuario") String userName,
            @ForAll("contrasenas") String password) throws DuplicateInstanceException {
        UserDao userDao = mock(UserDao.class);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
        UserServiceImpl servicio = new UserServiceImpl();
        User user = new User(userName, password, "Nombre", "Apellido", userName + "@example.com");
        ReflectionTestUtils.setField(servicio, "userDao", userDao);
        ReflectionTestUtils.setField(servicio, "passwordEncoder", encoder);
        when(userDao.existsByUserName(userName)).thenReturn(false);

        servicio.signUp(user);

        assertEquals(User.RoleType.USER, user.getRole());
        assertNotEquals(password, user.getPassword());
        assertTrue(encoder.matches(password, user.getPassword()));
        verify(userDao).save(user);
    }

    @Property
    void signUpRechazaNombreDeUsuarioDuplicado(
            @ForAll("nombresUsuario") String userName) {
        UserDao userDao = mock(UserDao.class);
        UserServiceImpl servicio = new UserServiceImpl();
        ReflectionTestUtils.setField(servicio, "userDao", userDao);
        when(userDao.existsByUserName(userName)).thenReturn(true);
        User user = new User(userName, "password", "Nombre", "Apellido", userName + "@example.com");

        DuplicateInstanceException error = assertThrows(
                DuplicateInstanceException.class, () -> servicio.signUp(user));

        assertEquals("project.entities.user", error.getName());
        assertEquals(userName, error.getKey());
        verify(userDao, never()).save(user);
    }

    @Provide
    Arbitrary<String> nombresUsuario() {
        return Arbitraries.strings().withCharRange('a', 'z')
                .numeric().ofMinLength(1).ofMaxLength(40);
    }

    @Provide
    Arbitrary<String> contrasenas() {
        return Arbitraries.strings().withCharRange('a', 'z')
                .numeric().ofMinLength(1).ofMaxLength(40);
    }
}
