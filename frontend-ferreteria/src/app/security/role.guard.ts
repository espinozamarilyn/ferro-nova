
import { inject } from '@angular/core';

import {
    CanActivateFn,
    Router
} from '@angular/router';

import Keycloak from 'keycloak-js';

export const roleGuard: CanActivateFn = (route) => {

    const router = inject(Router);
    const keycloak = inject(Keycloak);

    const allowedRoles =
        route.data['roles'] as string[] ?? [];

    if (!keycloak.authenticated) {
        return router.createUrlTree(['/login']);
    }

    const hasPermission = allowedRoles.some(role =>
        keycloak.hasRealmRole(role)
    );

    if (hasPermission) {
        return true;
    }

    return router.createUrlTree(['/admin']);
};
