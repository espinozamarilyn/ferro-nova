package com.ferreteria.apiferreteria.business;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.ferreteria.apiferreteria.dto.request.*;
import com.ferreteria.apiferreteria.dto.response.*;
import com.ferreteria.apiferreteria.entity.EntityUser;
import com.ferreteria.apiferreteria.repository.RepositoryUser;
import com.ferreteria.apiferreteria.security.CurrentUserService;
import com.ferreteria.apiferreteria.security.JwtService;
import com.ferreteria.apiferreteria.staticdata.EnumRole;

@ExtendWith(MockitoExtension.class)
class BusinessUserTest {

    @Mock
    private RepositoryUser repositoryUser;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private BusinessAudit businessAudit;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private BusinessUser businessUser;

    private EntityUser user;

    @BeforeEach
    void setUp() {
        user = createUser();
    }

    private EntityUser createUser() {
        EntityUser entity = new EntityUser();
        entity.setIdUser("USER-01");
        entity.setFirstName("Juan");
        entity.setSurName("Perez");
        entity.setEmail("juan@ferreteria.com");
        entity.setPassword("encoded-password");
        entity.setRole(EnumRole.ADMIN);
        entity.setStatus(true);
        return entity;
    }

    private void authenticateAsUser() {
        when(currentUserService.email())
            .thenReturn(Optional.of("juan@ferreteria.com"));
        when(repositoryUser.findByEmailIgnoreCase("juan@ferreteria.com"))
            .thenReturn(Optional.of(user));
    }

    private RequestInitialAdmin initialAdminRequest() {
        RequestInitialAdmin request = new RequestInitialAdmin();
        request.setFirstName(" Juan ");
        request.setSurName(" Perez ");
        request.setEmail(" JUAN@FERRETERIA.COM ");
        request.setPassword("password123");
        return request;
    }

    private RequestUserRegister registerRequest() {
        RequestUserRegister request = new RequestUserRegister();
        request.setFirstName(" Ana ");
        request.setSurName(" Lopez ");
        request.setEmail(" ANA@FERRETERIA.COM ");
        request.setPassword("password123");
        request.setRole(EnumRole.VENDEDOR);
        return request;
    }

    private RequestUserLogin loginRequest() {
        RequestUserLogin request = new RequestUserLogin();
        request.setEmail(" JUAN@FERRETERIA.COM ");
        request.setPassword("password123");
        return request;
    }

    private RequestUserUpdate updateRequest() {
        RequestUserUpdate request = new RequestUserUpdate();
        request.setFirstName(" Pedro ");
        request.setSurName(" Garcia ");
        request.setEmail(" PEDRO@FERRETERIA.COM ");
        request.setRole(EnumRole.VENDEDOR);
        return request;
    }

    private RequestUserStatusUpdate statusRequest(boolean status) {
        RequestUserStatusUpdate request = new RequestUserStatusUpdate();
        request.setStatus(status);
        return request;
    }

    private RequestUserChangePassword passwordRequest(
            String currentPassword, String newPassword) {
        RequestUserChangePassword request =
            new RequestUserChangePassword();
        request.setCurrentPassword(currentPassword);
        request.setNewPassword(newPassword);
        return request;
    }

    // ==========================================
    // CONFIGURACIÓN DEL ADMINISTRADOR INICIAL
    // ==========================================

    @Test
    void setupInitialAdminShouldCreateAdministrator() {
        when(repositoryUser.count()).thenReturn(0L);
        when(passwordEncoder.encode("password123"))
            .thenReturn("encoded-password");
        when(jwtService.generateToken(any(EntityUser.class)))
            .thenReturn("jwt-token");
        when(jwtService.getExpirationSeconds()).thenReturn(3600L);

        ResponseUserLogin response =
            businessUser.setupInitialAdmin(initialAdminRequest());

        assertNotNull(response.getUser());
        assertEquals("Juan", response.getUser().getFirstName());
        assertEquals("Perez", response.getUser().getSurName());
        assertEquals("juan@ferreteria.com", response.getUser().getEmail());
        assertEquals(EnumRole.ADMIN, response.getUser().getRole());
        assertEquals("jwt-token", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(3600L, response.getExpiresIn());

        verify(repositoryUser).save(any(EntityUser.class));
        verify(businessAudit).register(
            anyString(), eq("INITIAL_ADMIN_CREATED"),
            eq("USER"), anyString()
        );
    }

    @Test
    void setupInitialAdminShouldRejectWhenUsersAlreadyExist() {
        when(repositoryUser.count()).thenReturn(1L);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.setupInitialAdmin(initialAdminRequest())
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repositoryUser, never()).save(any());
    }

    // ==========================================
    // INICIO DE SESIÓN
    // ==========================================

    @Test
    void loginShouldReturnTokenWhenCredentialsAreValid() {
        when(repositoryUser.findByEmailIgnoreCase("juan@ferreteria.com"))
            .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encoded-password"))
            .thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("jwt-token");
        when(jwtService.getExpirationSeconds()).thenReturn(3600L);

        ResponseUserLogin response = businessUser.login(loginRequest());

        assertEquals("jwt-token", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(3600L, response.getExpiresIn());
        assertEquals("juan@ferreteria.com", response.getUser().getEmail());

        verify(businessAudit).register(
            eq("USER-01"), eq("LOGIN_SUCCESS"), eq("USER"), anyString()
        );
    }

    @Test
    void loginShouldRejectUnknownEmail() {
        when(repositoryUser.findByEmailIgnoreCase("juan@ferreteria.com"))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.login(loginRequest())
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verify(businessAudit).register(
            isNull(), eq("LOGIN_FAILED"), eq("USER"), anyString()
        );
    }

    @Test
    void loginShouldRejectInactiveUser() {
        user.setStatus(false);
        when(repositoryUser.findByEmailIgnoreCase("juan@ferreteria.com"))
            .thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.login(loginRequest())
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void loginShouldRejectIncorrectPassword() {
        when(repositoryUser.findByEmailIgnoreCase("juan@ferreteria.com"))
            .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encoded-password"))
            .thenReturn(false);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.login(loginRequest())
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verify(businessAudit).register(
            eq("USER-01"), eq("LOGIN_FAILED"), eq("USER"), anyString()
        );
    }

    // ==========================================
    // REGISTRO DE USUARIOS
    // ==========================================

    @Test
    void registerShouldCreateUserSuccessfully() {
        when(repositoryUser.existsByEmailIgnoreCase("ana@ferreteria.com"))
            .thenReturn(false);
        when(passwordEncoder.encode("password123"))
            .thenReturn("encoded-password");

        ResponseUserData response =
            businessUser.register(registerRequest());

        assertNotNull(response.getIdUser());
        assertEquals("Ana", response.getFirstName());
        assertEquals("Lopez", response.getSurName());
        assertEquals("ana@ferreteria.com", response.getEmail());
        assertEquals(EnumRole.VENDEDOR, response.getRole());
        assertTrue(response.getStatus());

        verify(repositoryUser).save(any(EntityUser.class));
        verify(businessAudit).register(
            anyString(), eq("USER_CREATED"), eq("USER"), anyString()
        );
    }

    @Test
    void registerShouldRejectDuplicateEmail() {
        when(repositoryUser.existsByEmailIgnoreCase("ana@ferreteria.com"))
            .thenReturn(true);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.register(registerRequest())
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repositoryUser, never()).save(any());
    }

    // ==========================================
    // CONSULTA DE USUARIOS
    // ==========================================

    @Test
    void getAllShouldReturnUsers() {
        when(repositoryUser.findAllByOrderByCreatedAtDesc())
            .thenReturn(List.of(user));

        List<ResponseUserData> response = businessUser.getAll();

        assertEquals(1, response.size());
        assertEquals("USER-01", response.get(0).getIdUser());
        assertEquals("juan@ferreteria.com", response.get(0).getEmail());
    }

    @Test
    void getAllShouldReturnEmptyListWhenThereAreNoUsers() {
        when(repositoryUser.findAllByOrderByCreatedAtDesc())
            .thenReturn(List.of());

        List<ResponseUserData> response = businessUser.getAll();

        assertTrue(response.isEmpty());
    }

    @Test
    void getByIdShouldReturnUser() {
        when(repositoryUser.findById("USER-01"))
            .thenReturn(Optional.of(user));

        ResponseUserData response = businessUser.getById("USER-01");

        assertEquals("USER-01", response.getIdUser());
        assertEquals("Juan", response.getFirstName());
    }

    @Test
    void getByIdShouldRejectUnknownUser() {
        when(repositoryUser.findById("UNKNOWN"))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.getById("UNKNOWN")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void getAuthenticatedUserShouldReturnCurrentUser() {
        authenticateAsUser();
        when(repositoryUser.findById("USER-01"))
            .thenReturn(Optional.of(user));

        ResponseUserData response = businessUser.getAuthenticatedUser();

        assertEquals("USER-01", response.getIdUser());
        assertEquals("juan@ferreteria.com", response.getEmail());
    }

    // ==========================================
    // ACTUALIZACIÓN DE USUARIOS
    // ==========================================

    @Test
    void updateShouldModifyUserSuccessfully() {
        when(repositoryUser.findById("USER-01"))
            .thenReturn(Optional.of(user));
        when(repositoryUser.existsByEmailIgnoreCaseAndIdUserNot(
            "pedro@ferreteria.com", "USER-01"
        )).thenReturn(false);
        when(repositoryUser.countByRoleAndStatusTrue(EnumRole.ADMIN))
            .thenReturn(2L);

        ResponseUserData response =
            businessUser.update("USER-01", updateRequest());

        assertEquals("Pedro", response.getFirstName());
        assertEquals("Garcia", response.getSurName());
        assertEquals("pedro@ferreteria.com", response.getEmail());
        assertEquals(EnumRole.VENDEDOR, response.getRole());

        verify(repositoryUser).save(user);
        verify(businessAudit).register(
            eq("USER-01"), eq("USER_UPDATED"), eq("USER"), anyString()
        );
    }

    @Test
    void updateShouldRejectDuplicateEmail() {
        when(repositoryUser.findById("USER-01"))
            .thenReturn(Optional.of(user));
        when(repositoryUser.existsByEmailIgnoreCaseAndIdUserNot(
            "pedro@ferreteria.com", "USER-01"
        )).thenReturn(true);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.update("USER-01", updateRequest())
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repositoryUser, never()).save(any());
    }

    @Test
    void updateShouldProtectLastActiveAdministrator() {
        when(repositoryUser.findById("USER-01"))
            .thenReturn(Optional.of(user));
        when(repositoryUser.existsByEmailIgnoreCaseAndIdUserNot(
            "pedro@ferreteria.com", "USER-01"
        )).thenReturn(false);
        when(repositoryUser.countByRoleAndStatusTrue(EnumRole.ADMIN))
            .thenReturn(1L);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.update("USER-01", updateRequest())
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repositoryUser, never()).save(any());
    }

    // ==========================================
    // ACTIVAR Y DESACTIVAR USUARIOS
    // ==========================================

    @Test
    void changeStatusShouldDeactivateOtherUser() {
        EntityUser otherUser = createUser();
        otherUser.setIdUser("USER-02");
        otherUser.setEmail("otro@ferreteria.com");
        otherUser.setRole(EnumRole.VENDEDOR);

        when(repositoryUser.findById("USER-02"))
            .thenReturn(Optional.of(otherUser));
        authenticateAsUser();

        ResponseMessage response = businessUser.changeStatus(
            "USER-02", statusRequest(false)
        );

        assertEquals("success", response.getType());
        assertFalse(otherUser.getStatus());

        verify(repositoryUser).save(otherUser);
        verify(businessAudit).register(
            eq("USER-02"), eq("USER_DEACTIVATED"), eq("USER"), anyString()
        );
    }

    @Test
    void changeStatusShouldActivateUser() {
        user.setStatus(false);
        when(repositoryUser.findById("USER-01"))
            .thenReturn(Optional.of(user));

        ResponseMessage response = businessUser.changeStatus(
            "USER-01", statusRequest(true)
        );

        assertEquals("success", response.getType());
        assertTrue(user.getStatus());

        verify(repositoryUser).save(user);
        verify(businessAudit).register(
            eq("USER-01"), eq("USER_ACTIVATED"), eq("USER"), anyString()
        );
    }

    @Test
    void changeStatusShouldRejectSelfDeactivation() {
        when(repositoryUser.findById("USER-01"))
            .thenReturn(Optional.of(user));
        authenticateAsUser();

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.changeStatus(
                "USER-01", statusRequest(false)
            )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(repositoryUser, never()).save(any());
    }

    @Test
    void changeStatusShouldProtectLastActiveAdministrator() {
        when(repositoryUser.findById("USER-02"))
            .thenReturn(Optional.of(user));
        when(repositoryUser.countByRoleAndStatusTrue(EnumRole.ADMIN))
            .thenReturn(1L);
        when(currentUserService.email())
            .thenReturn(Optional.of("otro@ferreteria.com"));
        when(repositoryUser.findByEmailIgnoreCase("otro@ferreteria.com"))
            .thenReturn(Optional.of(createOtherUser()));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.changeStatus(
                "USER-02", statusRequest(false)
            )
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repositoryUser, never()).save(any());
    }

    private EntityUser createOtherUser() {
        EntityUser other = createUser();
        other.setIdUser("USER-03");
        other.setEmail("otro@ferreteria.com");
        other.setRole(EnumRole.VENDEDOR);
        return other;
    }

    // ==========================================
    // CAMBIO DE CONTRASEÑA
    // ==========================================

    @Test
    void changePasswordShouldUpdatePassword() {
        authenticateAsUser();
        when(repositoryUser.findById("USER-01"))
            .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("current123", "encoded-password"))
            .thenReturn(true);
        when(passwordEncoder.matches("newpass123", "encoded-password"))
            .thenReturn(false);
        when(passwordEncoder.encode("newpass123"))
            .thenReturn("new-encoded-password");

        ResponseMessage response = businessUser.changePassword(
            passwordRequest("current123", "newpass123")
        );

        assertEquals("success", response.getType());
        assertEquals("new-encoded-password", user.getPassword());

        verify(repositoryUser).save(user);
        verify(businessAudit).register(
            eq("USER-01"), eq("PASSWORD_CHANGED"), eq("USER"), anyString()
        );
    }

    @Test
    void changePasswordShouldRejectIncorrectCurrentPassword() {
        authenticateAsUser();
        when(repositoryUser.findById("USER-01"))
            .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong123", "encoded-password"))
            .thenReturn(false);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.changePassword(
                passwordRequest("wrong123", "newpass123")
            )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(repositoryUser, never()).save(any());
    }

    @Test
    void changePasswordShouldRejectSamePassword() {
        authenticateAsUser();
        when(repositoryUser.findById("USER-01"))
            .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("current123", "encoded-password"))
            .thenReturn(true);
        when(passwordEncoder.matches("newpass123", "encoded-password"))
            .thenReturn(true);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.changePassword(
                passwordRequest("current123", "newpass123")
            )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(repositoryUser, never()).save(any());
    }

    // ==========================================
    // VALIDACIÓN DEL USUARIO AUTENTICADO
    // ==========================================

    @Test
    void getAuthenticatedUserShouldRejectMissingAuthentication() {
        when(currentUserService.email()).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.getAuthenticatedUser()
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }

    @Test
    void getAuthenticatedUserShouldRejectUnregisteredProfile() {
        when(currentUserService.email())
            .thenReturn(Optional.of("desconocido@ferreteria.com"));
        when(repositoryUser.findByEmailIgnoreCase(
            "desconocido@ferreteria.com"
        )).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.getAuthenticatedUser()
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void getAuthenticatedUserShouldRejectInactiveAccount() {
        user.setStatus(false);
        authenticateAsUser();

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.getAuthenticatedUser()
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void changePasswordShouldRejectMissingAuthentication() {
        when(currentUserService.email()).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.changePassword(
                passwordRequest("current123", "newpass123")
            )
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }

    @Test
    void changePasswordShouldRejectUnregisteredProfile() {
        when(currentUserService.email())
            .thenReturn(Optional.of("desconocido@ferreteria.com"));
        when(repositoryUser.findByEmailIgnoreCase(
            "desconocido@ferreteria.com"
        )).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.changePassword(
                passwordRequest("current123", "newpass123")
            )
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void changePasswordShouldRejectInactiveAccount() {
        user.setStatus(false);
        authenticateAsUser();

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessUser.changePassword(
                passwordRequest("current123", "newpass123")
            )
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }
}
