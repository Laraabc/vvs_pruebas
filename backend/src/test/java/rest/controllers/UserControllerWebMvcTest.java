package rest.controllers;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.exceptions.DuplicateInstanceException;
import es.udc.paproject.backend.model.exceptions.IncorrectLoginException;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.services.UserService;
import es.udc.paproject.backend.rest.common.CommonControllerAdvice;
import es.udc.paproject.backend.rest.common.JwtGenerator;
import es.udc.paproject.backend.rest.common.JwtInfo;
import es.udc.paproject.backend.rest.controllers.UserController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertTrue;

@WebMvcTest(controllers = UserController.class)
@ContextConfiguration(classes = Application.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(CommonControllerAdvice.class)
class UserControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtGenerator jwtGenerator;

    @Test
    void signUpDevuelveUsuarioAutenticadoYLocation() throws Exception {
        when(jwtGenerator.generate(any(JwtInfo.class))).thenReturn("service-token");
        doAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(42L);
            user.setRole(User.RoleType.USER);
            return null;
        }).when(userService).signUp(any(User.class));

        mockMvc.perform(post("/users/signUp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userName":"alice","password":"secret","firstName":"Alice",
                                 "lastName":"Example","email":"alice@example.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header -> assertTrue(header.getResponse().getHeader("Location")
                        .endsWith("/users/signUp/42")))
                .andExpect(jsonPath("$.serviceToken").value("service-token"))
                .andExpect(jsonPath("$.user.id").value(42))
                .andExpect(jsonPath("$.user.userName").value("alice"))
                .andExpect(jsonPath("$.user.role").value("USER"));

        verify(userService).signUp(any(User.class));
        verify(jwtGenerator).generate(any(JwtInfo.class));
    }

    @Test
    void signUpRechazaCamposInvalidos() throws Exception {
        mockMvc.perform(post("/users/signUp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userName":"alice","password":"secret","firstName":"Alice",
                                 "lastName":"Example","email":"not-an-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].fieldName").value("email"));

        verify(userService, never()).signUp(any(User.class));
    }

    @Test
    void signUpMapeaNombreDuplicadoARespuestaBadRequest() throws Exception {
        doThrow(new DuplicateInstanceException("project.entities.user", "alice"))
                .when(userService).signUp(any(User.class));

        mockMvc.perform(post("/users/signUp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userName":"alice","password":"secret","firstName":"Alice",
                                 "lastName":"Example","email":"alice@example.com"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.globalError").exists());
    }

    @Test
    void loginDevuelveUsuarioAutenticadoYToken() throws Exception {
        User user = usuario(42L, "alice");
        when(userService.login("alice", "secret")).thenReturn(user);
        when(jwtGenerator.generate(any(JwtInfo.class))).thenReturn("login-token");

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userName":"alice","password":"secret"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.serviceToken").value("login-token"))
                .andExpect(jsonPath("$.user.userName").value("alice"))
                .andExpect(jsonPath("$.user.id").value(42));
    }

    @Test
    void loginMapeaCredencialesIncorrectasA404() throws Exception {
        when(userService.login("alice", "wrong"))
                .thenThrow(new IncorrectLoginException("alice", "wrong"));

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userName":"alice","password":"wrong"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.globalError")
                        .value("incorrect user or password"));
    }

    @Test
    void loginRechazaNombreDeUsuarioAusente() throws Exception {
        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"password":"secret"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].fieldName").value("userName"));

        verify(userService, never()).login(any(), any());
    }

    @Test
    void loginFromServiceTokenDevuelveElTokenRecibido() throws Exception {
        Long userId = 42L;
        when(userService.loginFromId(userId)).thenReturn(usuario(userId, "alice"));

        mockMvc.perform(post("/users/loginFromServiceToken")
                        .requestAttr("userId", userId)
                        .requestAttr("serviceToken", "existing-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.serviceToken").value("existing-token"))
                .andExpect(jsonPath("$.user.userName").value("alice"));
    }

    @Test
    void loginFromServiceTokenMapeaUsuarioInexistenteA404() throws Exception {
        Long userId = 999L;
        when(userService.loginFromId(userId))
                .thenThrow(new InstanceNotFoundException("project.entities.user", userId));

        mockMvc.perform(post("/users/loginFromServiceToken")
                        .requestAttr("userId", userId)
                        .requestAttr("serviceToken", "existing-token"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.globalError").exists());
    }

    @Test
    void updateProfileDevuelvePerfilActualizadoCuandoCoincidenLosIds() throws Exception {
        Long userId = 42L;
        User user = usuario(userId, "alice");
        user.setFirstName("Alicia");
        user.setLastName("Example");
        user.setEmail("alicia@example.com");
        when(userService.updateProfile(userId, "Alicia", "Example", "alicia@example.com"))
                .thenReturn(user);

        mockMvc.perform(put("/users/{id}", userId)
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Alicia","lastName":"Example",
                                 "email":"alicia@example.com"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userName").value("alice"))
                .andExpect(jsonPath("$.firstName").value("Alicia"))
                .andExpect(jsonPath("$.email").value("alicia@example.com"));
    }

    @Test
    void updateProfileProhibeModificarOtroUsuario() throws Exception {
        mockMvc.perform(put("/users/{id}", 43L)
                        .requestAttr("userId", 42L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Alicia","lastName":"Example",
                                 "email":"alicia@example.com"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.globalError").exists());

        verify(userService, never()).updateProfile(any(), any(), any(), any());
    }

    @Test
    void updateProfileRechazaEmailInvalido() throws Exception {
        mockMvc.perform(put("/users/{id}", 42L)
                        .requestAttr("userId", 42L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Alicia","lastName":"Example","email":"invalid-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].fieldName").value("email"));

        verify(userService, never()).updateProfile(any(), any(), any(), any());
    }

    private User usuario(Long id, String userName) {
        User user = new User(userName, "encoded", "Alice", "Example", userName + "@example.com");
        user.setId(id);
        user.setRole(User.RoleType.USER);
        return user;
    }
}
