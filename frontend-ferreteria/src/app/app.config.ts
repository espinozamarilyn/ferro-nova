
import {
    ApplicationConfig,
    provideBrowserGlobalErrorListeners
} from '@angular/core';

import { provideRouter } from '@angular/router';

import {
    provideHttpClient,
    withInterceptors
} from '@angular/common/http';

import {
    providePrimeNG
} from 'primeng/config';

import Aura from '@primeuix/themes/aura';

import {
    MessageService,
    ConfirmationService
} from 'primeng/api';

import { routes } from './app.routes';

import {
    INCLUDE_BEARER_TOKEN_INTERCEPTOR_CONFIG,
    IncludeBearerTokenCondition,
    createInterceptorCondition,
    includeBearerTokenInterceptor,
    provideKeycloak
} from 'keycloak-angular';

// Configuración del cliente OpenAPI.
import { provideApiConfiguration } from './api-generated/api-configuration';

// URL base del backend.
import { environment } from './environments/environments';

// Solo adjuntar el token a nuestra API.
const apiTokenCondition =
    createInterceptorCondition<IncludeBearerTokenCondition>({
        urlPattern: /^http:\/\/localhost:8080(\/.*)?$/i,
        bearerPrefix: 'Bearer'
    });

export const appConfig: ApplicationConfig = {

    providers: [

        provideBrowserGlobalErrorListeners(),


        // Inicialización de Keycloak.
        provideKeycloak({
            config: {
                url: 'http://localhost:8180',
                realm: 'ferreteria-realm',
                clientId: 'app-ferreteria'
            },
            initOptions: {
                onLoad: 'check-sso',
                checkLoginIframe: false,
                pkceMethod: 'S256'
            }
        }),

        provideRouter(routes),

        // Configuración del cliente OpenAPI.
        provideApiConfiguration(environment.urlBase),

        // HTTP e interceptor oficial de Keycloak.
        provideHttpClient(
            withInterceptors([
                includeBearerTokenInterceptor
            ])
        ),

        {
            provide: INCLUDE_BEARER_TOKEN_INTERCEPTOR_CONFIG,
            useValue: [apiTokenCondition]
        },

        providePrimeNG({
            theme: {
                preset: Aura,
                options: {
                    darkModeSelector: '.my-app-dark'
                }
            }
        }),

        MessageService,

        ConfirmationService

    ]

};
