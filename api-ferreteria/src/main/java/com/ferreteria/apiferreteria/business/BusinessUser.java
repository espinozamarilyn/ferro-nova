package com.ferreteria.apiferreteria.business;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ferreteria.apiferreteria.dto.request.RequestInitialAdmin;
import com.ferreteria.apiferreteria.dto.request.RequestUserChangePassword;
import com.ferreteria.apiferreteria.dto.request.RequestUserLogin;
import com.ferreteria.apiferreteria.dto.request.RequestUserRegister;
import com.ferreteria.apiferreteria.dto.request.RequestUserStatusUpdate;
import com.ferreteria.apiferreteria.dto.request.RequestUserUpdate;

import com.ferreteria.apiferreteria.dto.response.ResponseMessage;
import com.ferreteria.apiferreteria.dto.response.ResponseUserData;
import com.ferreteria.apiferreteria.dto.response.ResponseUserLogin;

import com.ferreteria.apiferreteria.entity.EntityUser;

import com.ferreteria.apiferreteria.repository.RepositoryUser;

import com.ferreteria.apiferreteria.security.JwtService;

import com.ferreteria.apiferreteria.staticdata.EnumRole;

import com.ferreteria.apiferreteria.security.CurrentUserService;

@Service
public class BusinessUser {

    private final RepositoryUser repositoryUser;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;


    private final CurrentUserService currentUserService;
    
    private final BusinessAudit businessAudit;


    public BusinessUser(
            RepositoryUser repositoryUser,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            BusinessAudit businessAudit,
            CurrentUserService currentUserService) {

        this.repositoryUser = repositoryUser;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.businessAudit = businessAudit;
        this.currentUserService = currentUserService;
    }

    // ==========================================
    // REGISTRO DEL PRIMER ADMINISTRADOR
    // ==========================================

    @Transactional
    public synchronized ResponseUserLogin setupInitialAdmin(
            RequestInitialAdmin request) {

        if (repositoryUser.count() > 0) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La configuración inicial ya fue realizada."
            );
        }

        EntityUser user = new EntityUser();

        user.setIdUser(UUID.randomUUID().toString());
        user.setFirstName(request.getFirstName().trim());
        user.setSurName(request.getSurName().trim());
        user.setEmail(
            request.getEmail().trim().toLowerCase(Locale.ROOT)
        );
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(EnumRole.ADMIN);
        user.setStatus(true);

        repositoryUser.save(user);

        businessAudit.register(
            user.getIdUser(),
            "INITIAL_ADMIN_CREATED",
            "USER",
            "Se creó el administrador inicial."
        );

        return generateLoginResponse(user);
    }

    // ==========================================
    // INICIO DE SESION
    // ==========================================

    public ResponseUserLogin login(RequestUserLogin request) {

        String email = request.getEmail()
            .trim()
            .toLowerCase(Locale.ROOT);

        EntityUser user = repositoryUser
            .findByEmailIgnoreCase(email)
            .orElse(null);

        if (user == null
                || !Boolean.TRUE.equals(user.getStatus())
                || !passwordEncoder.matches(
                    request.getPassword(),
                    user.getPassword()
                )) {

            businessAudit.register(
                user != null ? user.getIdUser() : null,
                "LOGIN_FAILED",
                "USER",
                "Intento de inicio de sesión fallido: " + email
            );

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Correo electrónico o contraseña incorrectos."
            );
        }

        businessAudit.register(
            user.getIdUser(),
            "LOGIN_SUCCESS",
            "USER",
            "El usuario inició sesión correctamente."
        );

        return generateLoginResponse(user);
    }

    // ==========================================
    // GENERAR RESPUESTA DE LOGIN
    // ==========================================

    private ResponseUserLogin generateLoginResponse(
            EntityUser user) {

        ResponseUserLogin response = new ResponseUserLogin();

        response.setAccessToken(
            jwtService.generateToken(user)
        );

        response.setTokenType("Bearer");

        response.setExpiresIn(
            jwtService.getExpirationSeconds()
        );

        response.setUser(
            ResponseUserData.from(user)
        );

        response.success();
        response.addMessage("Inicio de sesión exitoso.");

        return response;
    }

    // ==========================================
    // REGISTRAR USUARIO
    // ==========================================

    @Transactional
    public ResponseUserData register(
            RequestUserRegister request) {

        String email = request.getEmail()
            .trim()
            .toLowerCase(Locale.ROOT);

        if (repositoryUser.existsByEmailIgnoreCase(email)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El correo electrónico ya se encuentra registrado."
            );
        }

        EntityUser user = new EntityUser();

        user.setIdUser(UUID.randomUUID().toString());
        user.setFirstName(request.getFirstName().trim());
        user.setSurName(request.getSurName().trim());
        user.setEmail(email);
        user.setPassword(
            passwordEncoder.encode(request.getPassword())
        );
        user.setRole(request.getRole());
        user.setStatus(true);

        repositoryUser.save(user);

        businessAudit.register(
            user.getIdUser(),
            "USER_CREATED",
            "USER",
            "Se registró el usuario " + user.getEmail()
        );

        return ResponseUserData.from(user);
    }

    // ==========================================
    // LISTAR USUARIOS
    // ==========================================

    @Transactional(readOnly = true)
    public List<ResponseUserData> getAll() {

        return repositoryUser
            .findAllByOrderByCreatedAtDesc()
            .stream()
            .map(ResponseUserData::from)
            .toList();
    }

    // ==========================================
    // CONSULTAR USUARIO POR ID
    // ==========================================

    @Transactional(readOnly = true)
    public ResponseUserData getById(String idUser) {

        EntityUser user = findUser(idUser);

        return ResponseUserData.from(user);
    }

    // ==========================================
    // CONSULTAR USUARIO AUTENTICADO
    // ==========================================

    @Transactional(readOnly = true)
    public ResponseUserData getAuthenticatedUser() {

        EntityUser user = findUser(getCurrentUserId());

        return ResponseUserData.from(user);
    }

    // ==========================================
    // ACTUALIZAR USUARIO
    // ==========================================

    @Transactional
    public ResponseUserData update(
            String idUser,
            RequestUserUpdate request) {

        EntityUser user = findUser(idUser);

        String email = request.getEmail()
            .trim()
            .toLowerCase(Locale.ROOT);

        if (repositoryUser.existsByEmailIgnoreCaseAndIdUserNot(
                email, idUser)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El correo electrónico ya pertenece a otro usuario."
            );
        }

        if (user.getRole() == EnumRole.ADMIN
                && request.getRole() != EnumRole.ADMIN
                && repositoryUser.countByRoleAndStatusTrue(
                    EnumRole.ADMIN
                ) <= 1) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede retirar el rol del último administrador activo."
            );
        }

        user.setFirstName(request.getFirstName().trim());
        user.setSurName(request.getSurName().trim());
        user.setEmail(email);
        user.setRole(request.getRole());

        repositoryUser.save(user);

        businessAudit.register(
            idUser,
            "USER_UPDATED",
            "USER",
            "Se actualizaron los datos del usuario " + email
        );

        return ResponseUserData.from(user);
    }

    // ==========================================
    // ACTIVAR / DESACTIVAR USUARIO
    // ==========================================

    @Transactional
    public ResponseMessage changeStatus(
            String idUser,
            RequestUserStatusUpdate request) {

        EntityUser user = findUser(idUser);

        boolean newStatus = request.getStatus();

        if (!newStatus && idUser.equals(getCurrentUserId())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No puedes desactivar tu propia cuenta."
            );
        }

        if (user.getRole() == EnumRole.ADMIN
                && !newStatus
                && Boolean.TRUE.equals(user.getStatus())
                && repositoryUser.countByRoleAndStatusTrue(
                    EnumRole.ADMIN
                ) <= 1) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede desactivar al último administrador activo."
            );
        }

        user.setStatus(newStatus);

        repositoryUser.save(user);

        businessAudit.register(
            idUser,
            newStatus ? "USER_ACTIVATED" : "USER_DEACTIVATED",
            "USER",
            newStatus
                ? "Se activó la cuenta del usuario " + user.getEmail()
                : "Se desactivó la cuenta del usuario " + user.getEmail()
        );

        ResponseMessage response = new ResponseMessage();

        response.success();

        response.addMessage(
            newStatus
                ? "Usuario activado correctamente."
                : "Usuario desactivado correctamente."
        );

        return response;
    }

    // ==========================================
    // CAMBIAR CONTRASEÑA
    // ==========================================

    @Transactional
    public ResponseMessage changePassword(
            RequestUserChangePassword request) {

        String idUser = getCurrentUserId();

        EntityUser user = findUser(idUser);

        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPassword())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La contraseña actual es incorrecta."
            );
        }

        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getPassword())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La nueva contraseña debe ser diferente a la actual."
            );
        }

        user.setPassword(
            passwordEncoder.encode(request.getNewPassword())
        );

        repositoryUser.save(user);

        businessAudit.register(
            idUser,
            "PASSWORD_CHANGED",
            "USER",
            "El usuario cambió su contraseña."
        );

        ResponseMessage response = new ResponseMessage();

        response.success();
        response.addMessage("Contraseña actualizada correctamente.");

        return response;
    }

    // ==========================================
    // BUSCAR USUARIO
    // ==========================================

    private EntityUser findUser(String idUser) {

        return repositoryUser.findById(idUser)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontró el usuario solicitado."
                )
            );
    }

    // ==========================================
    // OBTENER ID DEL USUARIO AUTENTICADO
    // ==========================================

    private String getCurrentUserId() {

        String email = currentUserService.email()
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "No se pudo identificar al usuario autenticado."
                )
            );

        EntityUser user = repositoryUser
            .findByEmailIgnoreCase(email)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "El usuario no tiene un perfil registrado en la ferretería."
                )
            );

        if (!Boolean.TRUE.equals(user.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "La cuenta del usuario se encuentra desactivada."
            );
        }

        return user.getIdUser();
    }
}
