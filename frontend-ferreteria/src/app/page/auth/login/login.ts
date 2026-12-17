import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { ButtonModule } from 'primeng/button';

import Keycloak from 'keycloak-js';

@Component({
    selector: 'app-login',
    standalone: true,
    imports: [
        ButtonModule
    ],
    templateUrl: './login.html',
    styleUrl: './login.css'
})
export class Login {

    private readonly keycloak = inject(Keycloak);
    private readonly activatedRoute = inject(ActivatedRoute);

    loading = false;
    errorMessage = '';

    async onSubmit(): Promise<void> {

        this.loading = true;
        this.errorMessage = '';

        const returnUrl =
            this.activatedRoute.snapshot.queryParamMap.get('returnUrl');

        const destination =
            returnUrl?.startsWith('/') &&
            !returnUrl.startsWith('//')
                ? returnUrl
                : '/admin';

        try {

            await this.keycloak.login({
                redirectUri: window.location.origin + destination
            });

        } catch (error) {

            console.error('Error al iniciar sesión con Keycloak:', error);

            this.loading = false;
            this.errorMessage =
                'No fue posible conectar con el servicio de autenticación.';

        }
    }
}