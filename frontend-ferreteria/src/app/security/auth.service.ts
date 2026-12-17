import {
    computed,
    effect,
    inject,
    Injectable,
    signal
} from '@angular/core';


import { Observable, tap } from 'rxjs';

import {
    KEYCLOAK_EVENT_SIGNAL,
    KeycloakEventType,
    ReadyArgs,
    typeEventArgs
} from 'keycloak-angular';

import Keycloak from 'keycloak-js';

import {
    UserData,
    UserRole
} from '../api/models/auth.model';

import { UserApiService } from '../api/services/user-api.service';

@Injectable({
    providedIn: 'root'
})
export class AuthService {

    private readonly keycloak = inject(Keycloak);

    private readonly keycloakEvent = inject(KEYCLOAK_EVENT_SIGNAL);

    private readonly userApi = inject(UserApiService);


    private readonly storageUser = 'ferreteria_user';

    private readonly authenticatedSignal = signal(false);

    private readonly authVersion = signal(0);

    private readonly userSignal = signal<UserData | null>(
        this.readUser()
    );

    // ESTADO DE AUTENTICACIÓN
    readonly authenticated = this.authenticatedSignal.asReadonly();

    readonly user = this.userSignal.asReadonly();

    readonly isAdmin = computed(() => {
        this.authVersion();
        return this.hasRole('ADMIN');
    });

    // DATOS DEL USUARIO
    readonly displayName = computed(() => {

        const user = this.userSignal();

        if (user) {
            return `${user.firstName ?? ''} ${user.surName ?? ''}`.trim();
        }

        const claims = this.keycloak.tokenParsed as
            Record<string, unknown> | undefined;

        const firstName = claims?.['given_name'];
        const lastName = claims?.['family_name'];

        if (typeof firstName === 'string' ||
            typeof lastName === 'string') {
            return `${firstName ?? ''} ${lastName ?? ''}`.trim();
        }

        const name = claims?.['name'];

        if (typeof name === 'string' && name.trim()) {
            return name;
        }

        const username = claims?.['preferred_username'];

        if (typeof username === 'string') {
            return username;
        }

        const email = claims?.['email'];

        return typeof email === 'string' ? email : '';
    });

    readonly initials = computed(() => {

        const name = this.displayName().trim();

        if (!name) {
            return '?';
        }

        const parts = name.split(/\s+/);

        return (
            parts.length > 1
                ? parts[0].charAt(0) + parts[parts.length - 1].charAt(0)
                : parts[0].substring(0, 2)
        ).toUpperCase();
    });

    // ESCUCHAR EVENTOS DE KEYCLOAK
    constructor() {

        effect(() => {

            const event = this.keycloakEvent();

            if (event.type === KeycloakEventType.Ready) {

                const isAuthenticated =
                    typeEventArgs<ReadyArgs>(event.args);

                this.authenticatedSignal.set(isAuthenticated);
                this.authVersion.update(value => value + 1);
                this.clearLegacySession();

                if (isAuthenticated) {
                    this.loadCurrentUser().subscribe({
                        error: (error) => {
                            console.error(
                                'Error al cargar el perfil del usuario:',
                                error
                            );
                        }
                    });
                }
            }

            if (event.type === KeycloakEventType.AuthSuccess) {
                this.authenticatedSignal.set(true);
                this.authVersion.update(value => value + 1);
                this.clearLegacySession();
            }

            if (event.type === KeycloakEventType.AuthLogout) {
                this.authenticatedSignal.set(false);
                this.authVersion.update(value => value + 1);
                this.clearLegacySession();
            }
        });
    }

    // LIMPIAR DATOS DE LA SESIÓN ANTERIOR
    private clearLegacySession(): void {
        sessionStorage.removeItem('ferreteria_token');
        sessionStorage.removeItem(this.storageUser);
        this.userSignal.set(null);
    }

    // LEER USUARIO GUARDADO
    private readUser(): UserData | null {

        const data = sessionStorage.getItem(this.storageUser);

        if (!data) {
            return null;
        }

        try {
            return JSON.parse(data) as UserData;
        } catch {
            sessionStorage.removeItem(this.storageUser);
            return null;
        }
    }

    // CONSULTAR USUARIO AUTENTICADO EN LA API
    loadCurrentUser(): Observable<UserData> {

        return this.userApi.getMe().pipe(
            tap(user => {
                sessionStorage.setItem(
                    this.storageUser,
                    JSON.stringify(user)
                );

                this.userSignal.set(user);
            })
        );
    }

    // OBTENER TOKEN DE KEYCLOAK
    get accessToken(): string | null {
        return this.keycloak.token ?? null;
    }

    // VERIFICAR ROLES
    hasRole(role: UserRole): boolean {
        return this.keycloak.authenticated === true &&
            this.keycloak.hasRealmRole(role);
    }

    hasAnyRole(roles: UserRole[]): boolean {
        return roles.some(role => this.hasRole(role));
    }

    // CERRAR SESIÓN
    async logout(): Promise<void> {

        try {
            await this.keycloak.logout({
                redirectUri: window.location.origin + '/login'
            });
        } catch (error) {
            console.error(
                'Error al cerrar sesión en Keycloak:',
                error
            );
        }
    }
}
