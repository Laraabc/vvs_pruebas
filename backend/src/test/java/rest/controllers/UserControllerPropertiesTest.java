package rest.controllers;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import org.springframework.test.util.ReflectionTestUtils;

import es.udc.paproject.backend.model.exceptions.PermissionException;
import es.udc.paproject.backend.model.services.UserService;
import es.udc.paproject.backend.rest.controllers.UserController;
import es.udc.paproject.backend.rest.dtos.ChangePasswordParamsDto;
import es.udc.paproject.backend.rest.dtos.UserDto;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Provide;
import net.jqwik.api.Property;
import net.jqwik.api.Tuple;

class UserControllerPropertiesTest {

    @Property
    void updateProfileLanzaPermissionExceptionWithDifferentIds(
            @ForAll("idPairs") Tuple.Tuple2<Long, Long> ids) {
        UserController userController = createUserController();
        UserDto request = createUserDto();

        assertThrows(PermissionException.class,
                () -> userController.updateProfile(ids.get1(), ids.get2(), request));
    }

    @Property
    void changePasswordLanzaPermissionExceptionWithDifferentIds(
            @ForAll("idPairs") Tuple.Tuple2<Long, Long> ids) {
        UserController userController = createUserController();
        ChangePasswordParamsDto params = createPasswordParams();

        assertThrows(PermissionException.class,
                () -> userController.changePassword(ids.get1(), ids.get2(), params));
    }

    private UserController createUserController() {
        UserController userController = new UserController();
        ReflectionTestUtils.setField(userController, "userService", mock(UserService.class));
        return userController;
    }

    private UserDto createUserDto() {
        UserDto userDto = new UserDto();
        userDto.setFirstName("Alicia");
        userDto.setLastName("Jones");
        userDto.setEmail("alicia@example.com");
        return userDto;
    }

    private ChangePasswordParamsDto createPasswordParams() {
        ChangePasswordParamsDto params = new ChangePasswordParamsDto();
        params.setOldPassword("old-password");
        params.setNewPassword("new-password");
        return params;
    }

    @Provide
    Arbitrary<Tuple.Tuple2<Long, Long>> idPairs() {
        return Arbitraries.longs().tuple2()
                .filter(ids -> !ids.get1().equals(ids.get2()));
    }
}
