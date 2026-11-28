package rest.controllers;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;

import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.exceptions.IncorrectPasswordException;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.exceptions.PermissionException;
import es.udc.paproject.backend.model.services.UserService;
import es.udc.paproject.backend.rest.common.ErrorsDto;
import es.udc.paproject.backend.rest.controllers.UserController;
import es.udc.paproject.backend.rest.dtos.AuthenticatedUserDto;
import es.udc.paproject.backend.rest.dtos.ChangePasswordParamsDto;
import es.udc.paproject.backend.rest.dtos.UserDto;

import java.util.Locale;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private static final Long USER_ID = 7L;
    private static final String SERVICE_TOKEN = "service-token";

    @Mock
    private UserService userService;

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private UserController userController;

    private User createUser() {
        User user = new User("alice", "password", "Jones", "Smith", "alice@example.com");
        user.setId(USER_ID);
        user.setRole(User.RoleType.USER);
        return user;
    }

    private UserDto createUserDto(String userName, String firstName, String lastName, String email) {
        UserDto userDto = new UserDto();
        if (userName != null) {
            userDto.setUserName(userName);
            userDto.setPassword("password");
        }
        userDto.setFirstName(firstName);
        userDto.setLastName(lastName);
        userDto.setEmail(email);
        return userDto;
    }

    private ChangePasswordParamsDto createPasswordParams(String oldPassword, String newPassword) {
        ChangePasswordParamsDto params = new ChangePasswordParamsDto();
        params.setOldPassword(oldPassword);
        params.setNewPassword(newPassword);
        return params;
    }

    @Test
    void testLoginFromServiceToken() throws InstanceNotFoundException {
        when(userService.loginFromId(USER_ID)).thenReturn(createUser());

        AuthenticatedUserDto result =
                userController.loginFromServiceToken(USER_ID, SERVICE_TOKEN);

        assertEquals(SERVICE_TOKEN, result.getServiceToken());
    }

    @Test
    void testLoginFromServiceTokenWithNonExistentUser() throws InstanceNotFoundException {
        InstanceNotFoundException exception =
                new InstanceNotFoundException("project.entities.user", USER_ID);
        when(userService.loginFromId(USER_ID)).thenThrow(exception);

        assertThrows(InstanceNotFoundException.class,
                () -> userController.loginFromServiceToken(USER_ID, SERVICE_TOKEN));
    }

    @Test
    void testUpdateProfile() throws InstanceNotFoundException, PermissionException {
        UserDto request = createUserDto("Alice", "Jones", "Smith", "alice@example.com");
        when(userService.updateProfile(USER_ID, "Jones", "Smith", "alice@example.com"))
                .thenReturn(createUser());

        UserDto result = userController.updateProfile(USER_ID, USER_ID, request);

        assertEquals("Smith", result.getLastName());
    }

    @Test
    void testUpdateProfilePersistFirstName() throws InstanceNotFoundException, PermissionException {
        UserDto request = createUserDto("Alice", "Jones", "Smith", "alice@example.com");
        when(userService.updateProfile(USER_ID, "Jones", "Smith", "alice@example.com"))
                .thenReturn(createUser());

        UserDto result = userController.updateProfile(USER_ID, USER_ID, request);

        assertEquals("Jones", result.getFirstName());
    }

    @Test
    void testUpdateProfilePersistEmail() throws InstanceNotFoundException, PermissionException {
        UserDto request = createUserDto("Alice", "Jones", "Smith", "alice@example.com");
        when(userService.updateProfile(USER_ID, "Jones", "Smith", "alice@example.com"))
                .thenReturn(createUser());

        UserDto result = userController.updateProfile(USER_ID, USER_ID, request);

        assertEquals("alice@example.com", result.getEmail());
    }

    @Test
    void testUpdateProfileRejectsAnotherUserId() {
        UserDto request = createUserDto("Alice", "Jones", "Smith", "alice@example.com");

        assertThrows(PermissionException.class,
                () -> userController.updateProfile(USER_ID, 99L, request));
    }

    @Test
    void testUpdateProfileWithNonExistentUser() throws InstanceNotFoundException {
        UserDto request = createUserDto("Alice", "Jones", "Smith", "alice@example.com");
        InstanceNotFoundException exception =
                new InstanceNotFoundException("project.entities.user", USER_ID);
        when(userService.updateProfile(USER_ID, "Jones", "Smith", "alice@example.com"))
                .thenThrow(exception);

        assertThrows(InstanceNotFoundException.class,
                () -> userController.updateProfile(USER_ID, USER_ID, request));
    }

    @Test
    void testChangePassword() throws InstanceNotFoundException,
            PermissionException, IncorrectPasswordException {
        ChangePasswordParamsDto params = createPasswordParams("old-password", "new-password");

        userController.changePassword(USER_ID, USER_ID, params);

        verify(userService).changePassword(USER_ID, "old-password", "new-password");
    }

    @Test
    void testChangePasswordRejectsAnotherUserId() {
        ChangePasswordParamsDto params = createPasswordParams("old-password", "new-password");

        assertThrows(PermissionException.class,
                () -> userController.changePassword(USER_ID, 99L, params));

        verifyNoInteractions(userService);
    }

    @Test
    void testChangePasswordWithIncorrectPassword() throws InstanceNotFoundException, IncorrectPasswordException {
        ChangePasswordParamsDto params = createPasswordParams("wrong", "new-password");
        IncorrectPasswordException exception = new IncorrectPasswordException();
        doThrow(exception).when(userService)
                .changePassword(USER_ID, "wrong", "new-password");

        assertThrows(IncorrectPasswordException.class,
                () -> userController.changePassword(USER_ID, USER_ID, params));
    }

    @Test
    void testHandleIncorrectPasswordException() {
        Locale locale = Locale.ENGLISH;
        String localizedMessage = "The password is incorrect";
        when(messageSource.getMessage("project.exceptions.IncorrectPasswordException",
                null, "project.exceptions.IncorrectPasswordException", locale))
                .thenReturn(localizedMessage);

        ErrorsDto result = userController.handleIncorrectPasswordException(
                new IncorrectPasswordException(), locale);

        assertEquals(localizedMessage, result.getGlobalError());
    }
}
